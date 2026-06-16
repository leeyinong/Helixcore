#!/usr/bin/env python3
import argparse
import shutil

import pandas as pd
import subprocess
import logging
import sys
import os
import yaml
import json
from pathlib import Path
from datetime import datetime
from concurrent.futures import ProcessPoolExecutor, as_completed
from typing import Dict, Tuple, Optional

# 添加模块路径
script_dir = Path(__file__).parent
sys.path.insert(0, str(script_dir))

from trimming import run_trimmomatic
from alignment import run_star_alignment
from quantification import run_featurecounts, merge_counts


def configure_logging(output_dir: Path):
    """配置日志系统"""
    timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
    log_file = output_dir / f"align_{timestamp}.log"

    logging.basicConfig(
        level=logging.INFO,
        format="[%(asctime)s] %(levelname)s - %(message)s",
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


def load_samples(sample_sheet: Path) -> pd.DataFrame:
    """加载样本表"""
    required_columns = [
        'SampleID', 'R1LocationPath', 'R2LocationPath', 'SampleGenus',
        'SampleName', 'sequencingPlatform', 'sequencingType'
    ]
    try:
        df = pd.read_excel(sample_sheet, engine='openpyxl')
        missing = [c for c in required_columns if c not in df.columns]
        if missing:
            raise ValueError(f"缺少必要列: {missing}")
        return df
    except Exception as e:
        logging.error(f"样本表加载失败: {str(e)}")
        sys.exit(1)


def load_config(config_dir: Path) -> Dict:
    """加载配置文件"""
    config_path = config_dir / "align.yaml"
    try:
        with open(config_path) as f:
            return yaml.safe_load(f)
    except Exception as e:
        logging.error(f"配置加载失败: {str(e)}")
        sys.exit(1)


def process_sample(row: pd.Series, output_dir: Path, config: Dict) -> Tuple[str, bool, Optional[Path]]:
    """处理单个样本"""
    sample_id = str(row['SampleID'])
    sample_dir = output_dir / sample_id
    count_file = None

    try:
        # 创建样本目录
        sample_dir.mkdir(parents=True, exist_ok=True)
        logging.info(f"[{sample_id}] 开始处理样本")

        # 参数提取
        seq_type = row['sequencingType'].upper()
        platform = row['sequencingPlatform']
        species = row['SampleGenus']
        r1 = Path(row['R1LocationPath'])
        r2 = Path(row['R2LocationPath']) if pd.notna(row['R2LocationPath']) else None

        # Step 1: 数据过滤
        trimmed_dir = sample_dir / "trimmomatic"
        trimmed_r1, trimmed_r2 = run_trimmomatic(
            r1=r1,
            r2=r2,
            output_dir=trimmed_dir,
            seq_type=seq_type,
            platform=platform,
            config=config['trimmomatic']
        )

        # Step 2: 序列比对
        star_dir = sample_dir / "starAlignment"
        bam_file = run_star_alignment(
            r1=trimmed_r1,
            r2=trimmed_r2 if seq_type == 'PAIRED' else None,
            output_dir=star_dir,
            species=species,
            config=config['star']
        )

        if not bam_file.exists():
            raise RuntimeError(f"比对结果未生成: {bam_file}")

        # Step 3: 定量分析
        counts_dir = sample_dir / "featurecounts"
        count_file = run_featurecounts(
            bam=bam_file,
            output_dir=counts_dir,
            species=row['SampleGenus'],
            seq_type=row['sequencingType'],
            config=config['featurecounts']
        )

        return (sample_id, True, count_file)
    except Exception as e:
        logging.error(f"[{sample_id}] 处理失败: {str(e)}", exc_info=True)
        return (sample_id, False, None)


def generate_report(sample_sheet: Path, results: Dict, start_time: datetime, output_dir: Path):
    """生成执行报告"""
    report_path = output_dir.parent / f"{sample_sheet.stem}.json"

    formatted_results = {
        sample_id: "completed" if success else "failed"
        for sample_id, (success, _) in results.items()
    }

    try:
        report_data = {
            "metadata": {
                "start_time": start_time.isoformat(),
                "end_time": datetime.now().isoformat(),
                "duration_seconds": round((datetime.now() - start_time).total_seconds(), 2)
            },
            "results": formatted_results
        }

        with report_path.open('w', encoding='utf-8') as f:
            json.dump(report_data, f, indent=2)
        logging.info(f"执行报告已生成: {report_path}")
    except Exception as e:
        logging.error(f"报告生成失败: {str(e)}")
        raise


def main():
    start_time = datetime.now()

    # 参数解析
    parser = argparse.ArgumentParser(description="RNA-Seq--align分析流程")
    parser.add_argument('--sub-analysis', required=True, help="子分析编号")
    parser.add_argument('--sample-sheet', type=Path, required=True, help="样本表路径")
    parser.add_argument('--config-dir', type=Path, default=Path(__file__).parent.parent / 'config',
                        help="配置目录")
    parser.add_argument('--output-dir', type=Path, required=True, help="输出目录")
    parser.add_argument('--threads', type=int, default=os.cpu_count(), help="并行线程数")
    args = parser.parse_args()

    # 初始化环境
    args.output_dir.mkdir(parents=True, exist_ok=True)
    configure_logging(args.output_dir)
    download_dir = args.output_dir.parent / "download"
    download_dir.mkdir(exist_ok=True)

    # 加载配置和样本
    config = load_config(args.config_dir)
    samples = load_samples(args.sample_sheet)
    results = {}
    count_files = []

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


    # 加载配置后获取并行样本数配置
    config = load_config(args.config_dir)
    parallel_samples = config.get('parallel_samples', 1)  # 默认为1，如果配置未设置

    logging.info(f"""
    ================== 分析启动 ==================
    子分析编号   : {args.sub_analysis}
    样本数       : {len(samples)}
    输出目录     : {args.output_dir}
    配置目录     : {args.config_dir}
    线程数       : {args.threads}
    并行样本数   : {parallel_samples}
    =============================================
    """)

    # 并行处理
    try:
        with ProcessPoolExecutor(max_workers=parallel_samples) as executor:
            futures = {}
            for _, row in samples.iterrows():
                future = executor.submit(
                    process_sample,
                    row=row,
                    output_dir=args.output_dir,
                    config=config
                )
                futures[future] = row['SampleID']

            for future in as_completed(futures):
                sample_id = futures[future]
                try:
                    sid, success, counts = future.result()
                    results[sid] = (success, counts)
                    if success and counts:
                        count_files.append(counts)
                except Exception as e:
                    logging.error(f"[{sample_id}] 处理异常: {str(e)}")
                    results[sid] = (False, None)

        # 合并计数结果
        merge_counts(
            output_dir=args.output_dir,
            download_dir=download_dir,
            config=config
        )

        # 生成报告
        generate_report(args.sample_sheet, results, start_time, args.output_dir)

        # 生成MultiQC报告
        subprocess.run([
            "multiqc",
            str(args.output_dir),
            "-o", str(download_dir),
            "-n", "RNAseq_Align_Report.html",
            "--force",
            "--dirs-depth", "2",
            "--no-data-dir"
        ], check=True)

        logging.info(f"分析完成，耗时: {(datetime.now() - start_time).total_seconds() / 60:.1f}分钟")

    except subprocess.CalledProcessError as e:
        logging.error(f"子进程执行失败: {e.stderr.decode()}")
        sys.exit(1)
    except Exception as e:
        logging.error(f"流程异常终止: {str(e)}")
        sys.exit(1)


if __name__ == "__main__":
    main()