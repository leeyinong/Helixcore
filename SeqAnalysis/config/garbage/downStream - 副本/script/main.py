#!/usr/bin/env python3
import argparse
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
from report_generator import ReportGenerator, copy_deseq_results

# 添加模块路径
script_dir = Path(__file__).parent
sys.path.insert(0, str(script_dir))



def configure_logging(output_dir: Path):
    """配置日志系统"""
    timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
    log_file = output_dir / f"downStream_{timestamp}.log"

    logging.basicConfig(
        level=logging.INFO,
        format="[%(asctime)s] %(levelname)s - %(message)s",
        handlers=[
            logging.FileHandler(log_file),
            logging.StreamHandler()
        ]
    )
    logging.info(f"日志文件路径: {log_file}")


def validate_samples(samples):
    """样本数据验证  验证分组有效性"""
    groups = samples['DownGroup'].unique()
    if len(groups) < 2:
        raise ValueError("至少需要两个分组进行比较")
    if samples.groupby('DownGroup').size().min() < 2:
        raise ValueError("每个分组至少需要2个样本")

def load_samples(sample_sheet: Path) -> pd.DataFrame:
    """加载样本表"""
    required_columns = [
        'SampleID', 'R1LocationPath', 'R2LocationPath',
        'SampleName', 'SampleGroup', 'SampleGenus',
        'DownGroup', 'sequencingPlatform', 'sequencingType',
        'LastOpTimestamp'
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
    config_path = config_dir / "downStream.yaml"
    try:
        with open(config_path) as f:
            return yaml.safe_load(f)
    except Exception as e:
        logging.error(f"配置加载失败: {str(e)}")
        sys.exit(1)


def find_star_results_dir(qc_output_dir: Path) -> Path:
    """智能定位counts矩阵结果父目录"""
    # 示例路径结构:
    # QC输出目录 -> /project_root/run_dir/analysis_results
    # 目标STAR目录 -> /project_root/run_dir/analysis_results/starAlignment
    # 推导同级运行目录
    current_run_dir = qc_output_dir.parent  # 当前QC运行的目录（如20250508DAT005P20）
    project_root = current_run_dir.parent  # 项目根目录（如20250331DAP001N00020）

    candidate_dirs = []
    for run_dir in project_root.iterdir():
        # 跳过非目录和当前运行目录
        if run_dir == current_run_dir or not run_dir.is_dir():
            continue

        # 检查该运行目录的analysis_results是否存在
        analysis_results = run_dir / "analysis_results"
        if not analysis_results.exists():
            continue

        # 遍历样本子目录检查starAlignment
        has_star = False
        for sample_entry in analysis_results.iterdir():
            if sample_entry.is_dir() and (sample_entry / "starAlignment").exists():
                has_star = True
                break

        # 记录符合条件的目录
        if has_star:
            mtime = (analysis_results / sample_entry / "starAlignment").stat().st_mtime
            candidate_dirs.append((mtime, run_dir))

    if not candidate_dirs:
        raise FileNotFoundError(f"在项目目录 {project_root} 中未找到包含starAlignment的运行目录")

    # 按修改时间排序取最新
    latest_run_dir = sorted(candidate_dirs, key=lambda x: x[0], reverse=True)[0][1]
    logging.info(f"定位到最新STAR运行目录: {latest_run_dir}")
    return latest_run_dir

"""调用R脚本"""
def run_deseq2_analysis(samples: pd.DataFrame, counts_path: Path, output_dir: Path,
                        gene_types: list, config: dict):
    """执行DESeq2分析"""

    deseq_config = config.get('deseq2', {})
    padj_cutoff = deseq_config.get('padj_cutoff', 0.05)
    lfc_cutoff = deseq_config.get('lfc_cutoff', 1)
    # 准备元数据文件
    samples['SampleID'] = samples['SampleID'].astype(str)
    output_dir.mkdir(parents=True, exist_ok=True)
    meta_path = output_dir / "analysis_metadata.csv"
    samples[['SampleID', 'DownGroup']].to_csv(meta_path, index=False)

    # 构建R命令
    r_script = script_dir / "deseq2_analysis.R"
    cmd = [
        "Rscript", str(r_script),
        "--counts", str(counts_path.resolve()),
        "--metadata", str(meta_path.resolve()),
        "--output", str(output_dir.resolve()),
        "--gene_types", ",".join(gene_types),
        "--species", config.get('species', 'mus'),
        "--padj_cutoff", str(padj_cutoff),
        "--lfc_cutoff", str(lfc_cutoff)
    ]
    logging.info(f"执行R命令: {str(cmd)}")
    # 执行分析
    try:
        result = subprocess.run(cmd, check=True, capture_output=True, text=True)
        logging.info(f"DESeq2输出:\n{result.stdout}")
        return True
    except subprocess.CalledProcessError as e:
        logging.error(f"DESeq2分析失败: {e.stderr}")
        return False
"""处理counts数据"""


def generate_report(sample_sheet: Path, success: bool, start_time: datetime, output_dir: Path):
    """生成执行报告"""
    report_path = output_dir.parent / f"{sample_sheet.stem}.json"

    # 读取样本表获取所有样本ID
    try:
        samples = pd.read_excel(sample_sheet, engine='openpyxl')
        sample_ids = samples['SampleID'].astype(str).tolist()
    except Exception as e:
        logging.error(f"读取样本表失败: {str(e)}")
        sample_ids = []

    # 构建结果状态
    formatted_results = {
        sample_id: "completed" if success else "failed"
        for sample_id in sample_ids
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
    parser.add_argument('--threads', type=int, default=max(1, int(os.cpu_count() * 0.8)), help="并行线程数")
    args = parser.parse_args()

    # 初始化环境
    args.output_dir.mkdir(parents=True, exist_ok=True)
    configure_logging(args.output_dir)
    download_dir = args.output_dir.parent / "download"
    download_dir.mkdir(exist_ok=True)

    # 加载配置和样本
    config = load_config(args.config_dir)
    samples = load_samples(args.sample_sheet)
    validate_samples(samples)
    results = {}
    count_files = []

    star_root = find_star_results_dir(args.output_dir)
    counts_path = star_root / "download" / "gene_counts_matrix.csv"
    gene_types = config['deseq2'].get('gene_types', ['protein_coding'])

    logging.info(f"""
    ================== 分析启动 ==================
    子分析编号   : {args.sub_analysis}
    样本数       : {len(samples)}
    输出目录     : {args.output_dir}
    配置目录     : {args.config_dir}
    线程数       : {args.threads}
    =============================================
    """)

    # 执行DESeq2分析
    deseq_success = run_deseq2_analysis(
        samples=samples,
        counts_path=counts_path,
        output_dir=args.output_dir / "DESeq2_Results",
        gene_types=gene_types,
        config=config
    )

    if deseq_success:
        try:
            deseq_src = args.output_dir / "DESeq2_Results"
            deseq_download = copy_deseq_results(deseq_src, download_dir)

            # 实例化报告生成器并生成报告
            report_generator = ReportGenerator(
                deseq_dir=deseq_download,
                output_dir=download_dir
            )
            report_generator.generate_report()
        except Exception as e:
            logging.error(f"结果处理失败: {str(e)}")
            sys.exit(1)

    # ========== 报告生成 ==========
    # generate_report(args.sample_sheet, results, start_time, args.output_dir)
    generate_report(args.sample_sheet, deseq_success, start_time, args.output_dir)

if __name__ == "__main__":
    main()