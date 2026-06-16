#!/usr/bin/env python3
import argparse
import pandas as pd
import logging
import sys
import os
import yaml
import subprocess
from pathlib import Path

# 添加当前脚本所在目录到Python路径
script_dir = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, script_dir)

from fastqc import run_fastqc
from screen import run_screen
from ribo import run_ribodetector
from kraken import run_kraken
from krona import generate_krona_report


def configure_logging(output_dir: Path):
    """配置日志系统"""
    log_file = output_dir / "preqc_pipeline.log"
    logging.basicConfig(
        level=logging.INFO,
        format='[%(asctime)s] %(levelname)s - %(message)s',
        handlers=[
            logging.FileHandler(log_file),
            logging.StreamHandler()
        ]
    )


def load_samples(excel_path: Path) -> pd.DataFrame:
    """加载样本表"""
    try:
        df = pd.read_excel(excel_path, engine='openpyxl')
        required_cols = ['SampleID', 'R1LocationPath', 'R2LocationPath',
                         'SampleName', 'SampleGroup', 'SampleGenus', 'Status']
        missing = [col for col in required_cols if col not in df.columns]
        if missing:
            raise ValueError(f"缺少必要列: {missing}")
        return df
    except Exception as e:
        logging.error(f"样本表加载失败: {str(e)}")
        sys.exit(1)


def load_config(config_dir: Path) -> dict:
    """加载YAML配置文件"""
    config_path = config_dir / "preqc_config.yaml"
    try:
        with open(config_path) as f:
            return yaml.safe_load(f)
    except FileNotFoundError:
        logging.error(f"配置文件不存在: {config_path}")
        sys.exit(1)
    except yaml.YAMLError as e:
        logging.error(f"YAML解析错误: {str(e)}")
        sys.exit(1)
    except Exception as e:
        logging.error(f"配置加载失败: {str(e)}")
        sys.exit(1)


def process_sample(row, output_dir: Path, config: dict):
    """处理单个样本"""
    sample_name = row['SampleName']
    try:
        sample_dir = output_dir / str(sample_name)
        sample_dir.mkdir(parents=True, exist_ok=True)

        logging.info(f"======== 开始处理样本 {sample_name} ========")

        # 验证输入文件存在
        r1 = Path(row['R1LocationPath'])
        r2 = Path(row['R2LocationPath'])
        if not r1.exists() or not r2.exists():
            raise FileNotFoundError(f"输入文件不存在: {r1} 或 {r2}")

        # FastQC质控
        run_fastqc(
            r1=r1,
            r2=r2,
            output_dir=sample_dir / "fastqc",
            config=config.get('fastqc', {})
        )

        # FastQ Screen污染检测
        # run_screen(
        #     r1=r1,
        #     r2=r2,
        #     output_dir=sample_dir / "screen",
        #     config=config.get('screen', {})
        # )

        # 核糖体RNA检测
        # run_ribodetector(
        #     r1=r1,
        #     r2=r2,
        #     output_dir=sample_dir / "ribo",
        #     config=config.get('ribo', {})
        # )

        # Kraken物种分类
        run_kraken(
            r1=r1,
            r2=r2,
            output_dir=sample_dir / "kraken",
            config=config.get('kraken', {})
        )

        logging.info(f"样本 {sample_name} 处理完成\n")

    except Exception as e:
        logging.error(f"样本 {sample_name} 处理失败: {str(e)}")
        raise


def main():
    parser = argparse.ArgumentParser(description='preQC质控流程')
    parser.add_argument('--sub-analysis', required=True, help='子分析编号')
    parser.add_argument('--sample-sheet', type=Path, required=True,
                        help='样本表绝对路径')
    parser.add_argument('--statusParam', dest='status_param', required=True,
                        help='状态参数，格式为XXX_XX_X，用于步骤控制')
    parser.add_argument('--config-dir', type=Path, required=True,
                        help='配置文件目录')
    parser.add_argument('--output-dir', type=Path, required=True,
                        help='结果输出目录')
    args = parser.parse_args()

    args.output_dir.mkdir(parents=True, exist_ok=True)
    configure_logging(args.output_dir)

    if not args.sample_sheet.exists():
        logging.error(f"样本表不存在: {args.sample_sheet}")
        sys.exit(1)
    if not args.config_dir.is_dir():
        logging.error(f"配置目录无效: {args.config_dir}")
        sys.exit(1)

    config = load_config(args.config_dir)

    # 解析status_param
    status_parts = args.status_param.split('_')
    if len(status_parts) != 3:
        logging.error(f"statusParam格式错误: {args.status_param}，应为XXX_XX_X形式")
        sys.exit(1)
    current_step_str = status_parts[1]
    try:
        current_step = int(current_step_str)
    except ValueError:
        logging.error(f"statusParam的步骤部分必须为两位数字: {current_step_str}")
        sys.exit(1)

    logging.info(f"""
    ================== 分析启动 ==================
    子分析编号   : {args.sub_analysis}
    样本表路径   : {args.sample_sheet}
    状态参数     : {args.status_param}
    配置目录     : {args.config_dir}
    输出目录     : {args.output_dir}
    ==============================================
    """)

    samples = load_samples(args.sample_sheet)

    try:
        for index, row in samples.iterrows():
            sample_name = row['SampleName']
            sample_status = row['Status']

            # 解析样本的Status
            try:
                status_parts = sample_status.split('_')
                if len(status_parts) != 3:
                    raise ValueError(f"状态格式错误: {sample_status}")
                sample_step_str = status_parts[1]
                sample_step = int(sample_step_str)
                sample_status_flag = status_parts[2]
            except Exception as e:
                logging.error(f"样本 {sample_name} 的Status解析失败: {str(e)}")
                continue

            # 判断是否需要处理
            process_needed = False
            if sample_step < current_step:
                process_needed = True
            elif sample_step == current_step:
                if sample_status_flag == '0':
                    process_needed = True
                else:
                    logging.info(f"样本 {sample_name} 已成功完成步骤 {current_step}，跳过")
                    process_needed = False
            else:
                logging.warning(f"样本 {sample_name} 的当前步骤 {sample_step} 超过目标步骤 {current_step}，跳过")
                process_needed = False

            if not process_needed:
                continue

            try:
                process_sample(row, args.output_dir, config)
                # 更新状态并保存
                samples.at[index, 'Status'] = args.status_param
                samples.to_excel(args.sample_sheet, index=False, engine='openpyxl')
                logging.info(f"样本 {sample_name} 状态已更新为 {args.status_param}")
            except Exception as e:
                logging.error(f"样本 {sample_name} 处理失败，状态未更新: {str(e)}")

        # 生成报告
        download_dir = args.output_dir.parent / "download"
        download_dir.mkdir(parents=True, exist_ok=True)

        logging.info("开始生成汇总报告...")
        try:
            subprocess.run([
                "multiqc",
                str(args.output_dir),
                "-m", "fastqc",
                "-o", str(args.output_dir),
                "--filename", "FastQc_report.html",
                "--interactive"
            ], check=True)
            src_report = args.output_dir / "FastQc_report.html"
            dest_report = download_dir / "FastQc_report.html"
            if src_report.exists():
                import shutil
                shutil.copy2(src_report, dest_report)
                logging.info(f"报告已生成：{dest_report}")
            else:
                raise FileNotFoundError(f"未找到报告文件: {src_report}")
        except subprocess.CalledProcessError as e:
            logging.error(f"报告生成失败，退出码 {e.returncode}")
            sys.exit(1)
        except FileNotFoundError:
            logging.error("未找到multiqc命令，请先安装: pip install multiqc")
            sys.exit(1)

        # 生成Krona报告
        generate_krona_report(
            output_dir=args.output_dir,
            download_dir=download_dir,
            config=config.get('krona', {})
        )

    except Exception as e:
        logging.error(f"流程异常终止: {str(e)}")
        sys.exit(1)


if __name__ == "__main__":
    main()