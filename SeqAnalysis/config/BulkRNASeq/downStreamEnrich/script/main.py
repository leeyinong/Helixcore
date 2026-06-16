#!/usr/bin/env python3
import argparse
import pandas as pd
import subprocess
import logging
import sys
import shutil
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


def copy_directory(src, dst):
    """
    递归复制目录内容（包括子目录）到目标目录
    :param src: 源目录（Path对象或字符串）
    :param dst: 目标目录（Path对象或字符串）
    """
    # 转换为字符串（如果传入的是Path）
    src = str(src) if isinstance(src, Path) else src
    dst = str(dst) if isinstance(dst, Path) else dst

    # 确保目标目录存在
    if not os.path.exists(dst):
        os.makedirs(dst)

    # 遍历源目录
    for item in os.listdir(src):
        src_path = os.path.join(src, item)
        dst_path = os.path.join(dst, item)

        if os.path.isdir(src_path):
            # 如果是目录，递归复制
            copy_directory(src_path, dst_path)
        else:
            # 复制文件并保留元数据
            shutil.copy2(src_path, dst_path)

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
    """
    样本数据验证
    返回: (是否修改了DownGroup, 修改后的样本DataFrame)
    """
    groups = samples['DownGroup'].unique()
    single_sample_groups = []  # 用于记录样本数不足的分组
    modified = False  # 标记是否修改了DownGroup

    # 1. 分组数量检查
    if len(groups) < 2:
        raise ValueError("至少需要两个分组进行比较")

    # 2. 检查每个分组的样本数
    for group in groups:
        group_samples = samples[samples['DownGroup'] == group]
        if len(group_samples) < 2:
            single_sample_groups.append(group)

    # 3. 如果存在单样本分组，修改所有样本的DownGroup
    if single_sample_groups:
        logging.warning(f"以下分组样本数不足: {', '.join(single_sample_groups)}，将所有样本DownGroup修改为唯一标识")

        # 拼接SampleGroup_DownGroup_SampleID作为新的DownGroup
        samples['DownGroup'] = (samples['SampleGroup'] + '_' +
                                samples['DownGroup'] + '_' +
                                samples['SampleID'].astype(str))
        modified = True
        logging.info(f"已修改DownGroup，现在每个样本都有唯一的分组标识")

    return modified, samples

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


def load_config(config_dir: Path) -> Dict:
    """加载配置文件"""
    config_path = config_dir / "downStream.yaml"
    try:
        with open(config_path) as f:
            return yaml.safe_load(f)
    except Exception as e:
        logging.error(f"配置加载失败: {str(e)}")
        sys.exit(1)


def find_deseq2_results_dir(qc_output_dir: Path) -> Path:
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

        # 检查该运行目录的analysis_results/DESeq2_Results是否存在
        deseq2_dir = run_dir / "analysis_results" / "DESeq2_Results"
        if deseq2_dir.exists() and deseq2_dir.is_dir():
            # 获取DESeq2目录的修改时间
            mtime = deseq2_dir.stat().st_mtime
            candidate_dirs.append((mtime, run_dir))

    if not candidate_dirs:
        raise FileNotFoundError(f"在项目目录 {project_root} 中未找到包含DESeq2_Results的运行目录")

    # 按修改时间排序取最新
    latest_run_dir = sorted(candidate_dirs, key=lambda x: x[0], reverse=True)[0][1]
    logging.info(f"定位到最新DESeq2_Results运行目录: {latest_run_dir}")
    return latest_run_dir

"""调用R脚本"""
def run_enrich_analysis(samples: pd.DataFrame, counts_path: Path, output_dir: Path,
                        deseq2_path: Path, config: dict, r_script: Path):
    """执行Enrich分析"""

    enrich_config = config.get('enrich', {})
    padj_cutoff = enrich_config.get('padj_cutoff', 0.05)
    lfc_cutoff = enrich_config.get('lfc_cutoff', 1)
    pvalueCutoff = enrich_config.get('pvalueCutoff', 0.05)
    qvalueCutoff = enrich_config.get('pvalueCutoff', 0.05)
    # 准备元数据文件
    samples['SampleID'] = samples['SampleID'].astype(str)
    output_dir.mkdir(parents=True, exist_ok=True)
    meta_path = output_dir / "analysis_metadata.csv"
    samples[['SampleID', 'SampleName', 'DownGroup']].to_csv(meta_path, index=False)

    # 构建R命令
    # r_script = script_dir / "enrich_analysis.R"
    species = samples['SampleGenus'].iloc[0]
    cmd = [
        "Rscript", str(r_script),
        "--counts", str(counts_path.resolve()),
        "--metadata", str(meta_path.resolve()),
        "--output", str(output_dir.resolve()),
        "--deseq2_path", str(deseq2_path.resolve()),
        "--species", species,
        "--padj_cutoff", str(padj_cutoff),
        "--lfc_cutoff", str(lfc_cutoff)
    ]
    logging.info(f"执行R命令: {str(cmd)}")
    # 执行分析
    try:
        result = subprocess.run(cmd, check=True, capture_output=True, text=True)
        logging.info(f"enrich输出:\n{result.stdout}")
        return True
    except subprocess.CalledProcessError as e:
        logging.error(f"enrich分析失败: {e.stderr}")
        return False
"""处理counts数据"""



def generate_enrich_report(output_dir: Path, download_dir: Path, rmd_path: Path):
    """执行Rmd报告生成"""
    try:
        #rmd_path = Path(__file__).parent / "report.Rmd"

        # 转换Windows路径为R兼容格式
        # def convert_path(p: Path) -> str:
        #     return str(p).replace("\\", "/")

        args = [
            "Rscript",
            "-e",
            f"""rmarkdown::render(
                '{rmd_path}',
                params = list(
                    output_dir = '{output_dir}',
                    download_dir = '{download_dir}'
                ),
                output_dir = '{download_dir}',
                output_file = '1_Enrich-Report.html'
            )"""
        ]

        logging.info("执行报告生成命令:\n" + " ".join(args))

        result = subprocess.run(
            args,
            check=True,
            stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT,
            text=True,
            start_new_session=True
        )

        # 记录执行日志
        log_path = download_dir / "report_generation.log"
        with open(log_path, "w") as f:
            f.write(result.stdout)

        return True
    except subprocess.CalledProcessError as e:
        logging.error(f"报告生成失败: {e.stdout}")
        return False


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
    parser = argparse.ArgumentParser(description="RNA-Seq--enrich分析流程")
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

    # 验证样本
    try:
        modified, samples = validate_samples(samples)
        has_single_sample_groups = modified
    except ValueError as e:
        logging.error(f"样本验证失败: {str(e)}")
        sys.exit(1)

    # 根据是否有单样本分组选择不同的分析路径
    if has_single_sample_groups:
        logging.warning("存在单样本分组，执行替代分析")
        # 调用替代的 R 脚本和 Rmd 模板
        r_script = script_dir / "enrich_analysis_norepeat.R"
        rmd_path = Path(__file__).parent / "report_norepeat.Rmd"
    else:
        # 使用正常的 enrich 脚本
        r_script = script_dir / "enrich_analysis.R"
        rmd_path = Path(__file__).parent / "report.Rmd"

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


    deseq2_root = find_deseq2_results_dir(args.output_dir)
    counts_path = deseq2_root / "analysis_results" / "DESeq2_Results" / "normalized_rle_counts.csv"
    deseq2_path = deseq2_root / "analysis_results" / "DESeq2_Results"

    download_count_path = download_dir / "2_normalized_rle_counts.csv"
    try:
        if counts_path.exists():
            shutil.copy2(str(counts_path), str(download_count_path))
            logging.info(f"成功复制normalized_rle_counts表到下载目录: {download_count_path}")
        else:
            logging.error(f"normalized_rle_counts表不存在，无法复制: {counts_path}")
    except Exception as e:
        logging.error(f"normalized_rle_counts表复制失败: {str(e)}")
        sys.exit(1)

    logging.info(f"""
    ================== 分析启动 ==================
    子分析编号   : {args.sub_analysis}
    样本数       : {len(samples)}
    输出目录     : {args.output_dir}
    配置目录     : {args.config_dir}
    线程数       : {args.threads}
    =============================================
    """)

    # 执行enrich分析
    deseq_success = run_enrich_analysis(
        samples=samples,
        counts_path=counts_path,
        output_dir=args.output_dir / "enrich_Results",
        config=config,
        deseq2_path=deseq2_path,
        r_script=r_script
    )

    if deseq_success:
        try:
            # 实例化报告生成器并生成报告
            report_success = generate_enrich_report(
                output_dir=args.output_dir,
                download_dir=download_dir,
                rmd_path=rmd_path
            )
            if report_success:
                logging.info(f"报告已生成至: {download_dir}/Enrich-Report.html")
            else:
                logging.error("报告生成失败，请检查日志")
        except Exception as e:
            logging.error(f"结果处理失败: {str(e)}")
            sys.exit(1)

        # ====== 新增：复制结果文件到下载目录 ======
        src_dir = args.output_dir / "enrich_Results"
        dst_dir = download_dir

        logging.info(f"开始复制DESeq2结果: {src_dir} -> {dst_dir}")

        try:
            if src_dir.exists():
                copy_directory(src_dir, dst_dir)
                logging.info(f"成功复制目录内容到下载目录")
            else:
                logging.error(f"enrich_Results结果目录不存在: {src_dir}")
                deseq_success = False  # 标记为失败
        except Exception as e:
            logging.error(f"复制enrich_Results结果失败: {str(e)}", exc_info=True)
            deseq_success = False
        # ====== 复制结束 ======

    # ========== 报告生成 ==========
    generate_report(args.sample_sheet, deseq_success, start_time, args.output_dir)

if __name__ == "__main__":
    main()