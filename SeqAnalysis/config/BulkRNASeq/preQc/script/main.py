#!/usr/bin/env python3
import argparse
import shutil
import subprocess
import pandas as pd
import logging
import sys
import os
import yaml
import json
from pathlib import Path
from datetime import datetime
from concurrent.futures import ProcessPoolExecutor, as_completed
from typing import Dict, Tuple, Optional

# 添加当前脚本所在目录到Python路径
script_dir = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, script_dir)

from fastqc import run_fastqc
# from kraken import run_kraken
# from krona import generate_krona_report


def configure_logging(output_dir: Path):
    """配置带时间戳的日志系统"""
    timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
    log_file = output_dir / f"preqc_pipeline_{timestamp}.log"

    logging.basicConfig(
        level=logging.INFO,
        format='[%(asctime)s] %(levelname)s - %(message)s',
        handlers=[
            logging.FileHandler(log_file),
            logging.StreamHandler()
        ]
    )
    logging.info(f"日志文件路径: {log_file}")


def update_master_csv(current_samples: pd.DataFrame, output_dir: Path):

    master_path = output_dir / "samples_full.csv"

    try:
        # 添加操作时间戳
        current_samples['LastOpTimestamp'] = datetime.now().strftime("%Y-%m-%d %H:%M:%S")

        # 读取已有全量表
        if master_path.exists():
            master_df = pd.read_csv(master_path)
            combined = pd.concat([master_df, current_samples])
        else:
            combined = current_samples

        # 去重处理（保留最新记录）
        combined = combined.sort_values('LastOpTimestamp', ascending=False)
        combined = combined.drop_duplicates(subset=['SampleID'], keep='first')

        # 保存全量表
        combined.to_csv(
            master_path,
            index=False,
            encoding='utf-8-sig'  # 解决中文乱码
        )
        logging.info(f"全量样本表已更新：{master_path}")
    except Exception as e:
        logging.error(f"全量表更新失败：{str(e)}")
        raise


def copy_fastqc_html_reports(output_dir: Path, download_dir: Path):
    copied_files = 0

    # 遍历所有样本目录
    for sample_dir in output_dir.iterdir():
        if not sample_dir.is_dir():
            continue

        # 获取样本ID
        sample_id = sample_dir.name
        fastqc_dir = sample_dir / "fastqc"

        if not fastqc_dir.exists():
            logging.warning(f"样本 {sample_id} 缺少fastqc目录")
            continue

        target_dir = download_dir / sample_id
        target_dir.mkdir(parents=True, exist_ok=True)

        try:
            for html_file in fastqc_dir.glob("*.html"):
                shutil.copy2(
                    src=html_file,
                    dst=target_dir / html_file.name
                )
                copied_files += 1
        except Exception as e:
            logging.error(f"复制 {sample_id} 文件失败: {str(e)}")
            raise

    logging.info(f"成功复制 {copied_files} 个HTML文件到 {download_dir}")


def load_samples(excel_path: Path) -> pd.DataFrame:
    """加载并验证样本表"""
    required_columns = [
        'SampleID', 'R1LocationPath', 'R2LocationPath',
        'SampleName', 'SampleGroup', 'SampleGenus',
        'DownGroup', 'sequencingPlatform', 'sequencingType',
        'LastOpTimestamp'
    ]
    try:
        df = pd.read_excel(excel_path, engine='openpyxl')
        missing_cols = [col for col in required_columns if col not in df.columns]
        if missing_cols:
            raise ValueError(f"缺少必要列: {missing_cols}")
        return df
    except Exception as e:
        logging.error(f"样本表加载失败: {str(e)}")
        sys.exit(1)


def load_config(config_dir: Path) -> Dict:
    """加载配置文件"""
    config_path = config_dir / "preqc_config.yaml"
    try:
        with open(config_path) as f:
            return yaml.safe_load(f)
    except Exception as e:
        logging.error(f"配置加载失败: {str(e)}")
        sys.exit(1)


def validate_sequencing_files(sample_id: str, seq_type: str, r1: Path, r2: Optional[Path]):
    """验证测序数据完整性"""
    seq_type = seq_type.strip().upper()
    if seq_type not in ['PAIRED', 'SINGLE']:
        raise ValueError(f"[{sample_id}] 无效测序类型: {seq_type}")

    if not r1.exists():
        raise FileNotFoundError(f"[{sample_id}] R1文件缺失: {r1}")

    if seq_type == 'PAIRED':
        if not r2 or not r2.exists():
            raise FileNotFoundError(f"[{sample_id}] 需要有效的R2文件: {r2}")
    elif r2 and r2.exists():
        logging.warning(f"[{sample_id}] 忽略SINGLE样本的R2文件: {r2}")


def process_sample_wrapper(row: pd.Series, output_dir: Path, config: Dict) -> Tuple[str, bool]:
    """并行任务包装函数"""
    sample_id = str(row['SampleID'])
    sample_name = row['SampleName']
    try:
        # 初始化独立日志
        logger = logging.getLogger()
        logger.handlers = []
        logger.addHandler(logging.StreamHandler())
        logger.addHandler(logging.FileHandler(output_dir / "preqc_pipeline.log"))

        # 创建样本目录
        sample_dir = output_dir / sample_id
        sample_dir.mkdir(parents=True, exist_ok=True)

        logging.info(f"[{sample_id}|{sample_name}] 开始处理样本")

        # 获取测序参数
        seq_type = str(row['sequencingType']).upper()
        r1_path = Path(row['R1LocationPath'])
        r2_path = Path(row['R2LocationPath']) if pd.notna(row['R2LocationPath']) else None

        # 数据验证
        validate_sequencing_files(sample_id, seq_type, r1_path, r2_path)

        # 执行分析流程
        run_fastqc(
            r1=r1_path,
            r2=r2_path if seq_type == 'PAIRED' else None,
            output_dir=sample_dir / "fastqc",
            config=config.get('fastqc', {})
        )

        # run_kraken(
        #     r1=r1_path,
        #     r2=r2_path if seq_type == 'PAIRED' else None,
        #     output_dir=sample_dir / "kraken",
        #     config=config.get('kraken', {})
        # )

        logging.info(f"[{sample_id}|{sample_name}] 处理成功")
        return (sample_id, True)
    except Exception as e:
        logging.error(f"[{sample_id}|{sample_name}] 处理失败: {str(e)}")
        return (sample_id, False)


def generate_execution_report(sample_sheet: Path, results: Dict, start_time: datetime):
    """生成带时间戳的执行报告"""
    report_path = sample_sheet.with_name(f"{sample_sheet.stem}.json")
    try:
        report_data = {
            "metadata": {
                "start_time": start_time.isoformat(),
                "end_time": datetime.now().isoformat(),
                "duration_seconds": (datetime.now() - start_time).total_seconds()
            },
            "results": results
        }

        with report_path.open('w') as f:
            json.dump(report_data, f, indent=2, ensure_ascii=False)
        logging.info(f"执行报告已生成: {report_path}")
    except Exception as e:
        logging.error(f"报告生成失败: {str(e)}")


def main():
    # 记录启动时间
    start_time = datetime.now()

    # 命令行参数解析
    parser = argparse.ArgumentParser(description="并行preQC质控流程")
    parser.add_argument('--sub-analysis', required=True, help="子分析编号")
    parser.add_argument('--sample-sheet', type=Path, required=True,
                        help="样本表绝对路径")
    parser.add_argument('--config-dir', type=Path, required=True,
                        help="配置目录")
    parser.add_argument('--output-dir', type=Path, required=True,
                        help="结果输出目录")
    parser.add_argument('--threads', type=int,
                        default=max(1, int(os.cpu_count() * 0.6)),
                        help="并行线程数 (默认: 80% CPU核心)")
    args = parser.parse_args()

    # 初始化环境
    args.output_dir.mkdir(parents=True, exist_ok=True)
    configure_logging(args.output_dir)
    download_dir = args.output_dir.parent / "download"
    download_dir.mkdir(parents=True, exist_ok=True)

    # 输入验证
    if not args.sample_sheet.exists():
        logging.error(f"样本表不存在: {args.sample_sheet}")
        sys.exit(1)
    if not args.config_dir.is_dir():
        logging.error(f"无效配置目录: {args.config_dir}")
        sys.exit(1)

    # 加载数据
    config = load_config(args.config_dir)
    samples = load_samples(args.sample_sheet)
    execution_results = {}
    logging.info(f"""
    ============== 生成本次样本全量表 ===============
    子分析编号   : {args.sub_analysis}
    样本表路径   : {args.sample_sheet}

    ==============================================
    """)

    try:
        update_master_csv(samples, args.output_dir)
        master_path = args.output_dir / "samples_full.csv"
        download_path = download_dir / "samples_full.csv"

        if master_path.exists():
            shutil.copy2(str(master_path), str(download_path))
            logging.info(f"成功复制全量表到下载目录: {download_path}")
        else:
            logging.error(f"全量表不存在，无法复制: {master_path}")
    except Exception as e:
        logging.error(f"全量表维护失败: {str(e)}")
        sys.exit(1)


    logging.info(f"""
    ================== 分析启动 ==================
    子分析编号   : {args.sub_analysis}
    样本表路径   : {args.sample_sheet}
    配置目录     : {args.config_dir}
    输出目录     : {args.output_dir}
    下载目录     : {download_dir}
    并行线程数   : {args.threads}
    ==============================================
    """)

    # 并行处理流程
    try:
        with ProcessPoolExecutor(max_workers=args.threads) as executor:
            futures = {
                executor.submit(process_sample_wrapper, row, args.output_dir, config): row['SampleID']
                for _, row in samples.iterrows()
            }

            success_count = 0
            for future in as_completed(futures):
                sample_id = futures[future]
                try:
                    _, success = future.result()
                    execution_results[sample_id] = "completed" if success else "failed"
                    success_count += success
                except Exception as e:
                    execution_results[sample_id] = "failed"
                    logging.error(f"[{sample_id}] 任务异常: {str(e)}")

            # 打印统计信息
            total = len(samples)
            logging.info(f"""
            ================ 执行统计 ================
            总样本数    : {total}
            成功样本数  : {success_count}
            失败样本数  : {total - success_count}
            成功率       : {success_count / total:.2%}
            ==========================================
            """)

        # 生成报告
        generate_execution_report(args.sample_sheet, execution_results, start_time)

        logging.info("开始复制FastQC原始报告文件")
        try:
            copy_fastqc_html_reports(args.output_dir, download_dir)
        except Exception as e:
            logging.error(f"文件复制失败: {str(e)}")
            sys.exit(1)

        logging.info("开始生成MultiQC整合报告")

        # 生成MultiQC报告
        subprocess.run([
            "multiqc",
            str(args.output_dir),
            "-m", "fastqc",
            "-o", str(download_dir),
            "--filename", "FastQC_Report.html",
            "--force",
            "--no-data-dir"
        ], check=True)

        # 生成Krona报告
        # generate_krona_report(
        #     output_dir=args.output_dir,
        #     download_dir=download_dir,
        #     config=config.get('krona', {})
        # )

    except subprocess.CalledProcessError as e:
        logging.error(f"报告生成失败: {e.stderr.decode()}")
        sys.exit(1)
    except Exception as e:
        logging.error(f"流程异常终止: {str(e)}")
        sys.exit(1)


if __name__ == "__main__":
    main()