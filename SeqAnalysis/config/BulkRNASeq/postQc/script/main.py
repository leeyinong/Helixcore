#!/usr/bin/env python3
import argparse
import shutil
import signal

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
from typing import Dict, Tuple

# 添加模块路径
script_dir = Path(__file__).parent
sys.path.insert(0, str(script_dir))

def configure_logging(output_dir: Path):
    """配置日志系统"""
    timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
    log_file = output_dir / f"postqc_pipeline_{timestamp}.log"

    logging.basicConfig(
        level=logging.INFO,
        format="[%(asctime)s] %(levelname)s - %(message)s",
        handlers=[
            logging.FileHandler(log_file),
            logging.StreamHandler()
        ]
    )
    logging.info(f"日志文件路径: {log_file}")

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
    config_path = config_dir / "postQc.yaml"
    try:
        with open(config_path) as f:
            config = yaml.safe_load(f)

        # 统一物种配置的键为小写
        if 'postQc' in config and 'species' in config['postQc']:
            species_config = config['postQc']['species']
            config['postQc']['species'] = {
                k.lower(): v for k, v in species_config.items()
            }
        return config
    except Exception as e:
        logging.error(f"配置加载失败: {str(e)}")
        sys.exit(1)


def find_star_results_dir(qc_output_dir: Path) -> Path:
    """智能定位STAR结果父目录"""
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


def run_quality_control(
    sample_id: str,
    species: str,
    bam_file: Path,
    star_log: Path,
    unmap: Path,
    counts: Path,
    output_dir: Path,
    paired: bool,
    config: Dict
) -> bool:
    """执行R质量控制脚本"""
    try:
        species_lower = species.lower()
        species_config = config['postQc']['species'].get(species_lower)
        if not species_config:
            raise ValueError(f"未找到物种 {species} 的配置")

        args = [
            "Rscript",
            str(Path(__file__).parent / "postQc.R"),
            "--sp.name", sample_id,
            "--bam.file", str(bam_file),
            "--bam.log", str(star_log),
            "--file.unmap", str(unmap),
            "--count.file", str(counts),
            "--out.dir", str(output_dir),
            "--paired", "TRUE" if paired else "FALSE",
            "--species", species,
            # "--bed.rRNA", species_config['rRNA_bed'],
            "--bed.anno", species_config['annotation_bed']
        ]

        logging.info("执行R命令:\n" + " ".join(f'"{arg}"' if " " in arg else arg for arg in args))

        result = subprocess.run(
            args,
            check=False,
            stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT,
            text=True,
            start_new_session=True
        )

        # 记录执行日志
        # with open(output_dir / "qc_runtime.log", "w") as f:
        #     f.write("====== STDOUT ======\n")
        #     f.write(result.stdout)
        #     f.write("\n====== STDERR ======\n")
        #     f.write(result.stderr)
        #
        if result.returncode != 0:
            logging.error(f"[{sample_id}] ❌ R脚本失败 | 状态码: {result.returncode}")
            logging.debug(f"详细输出:\n{result.stdout}")
            return False
        logging.info(f"[{sample_id}] ✅ R脚本执行成功")
        return True
    except subprocess.CalledProcessError as e:
        logging.error(f"R脚本执行失败: {e.stderr}")
        os.killpg(os.getpgid(e.process.pid), signal.SIGTERM)
        logging.error(f"超时强制终止进程组: {e.cmd}")
        return False
    except Exception as e:
        logging.error(f"未知错误: {str(e)}")
        return False


def process_sample(row: pd.Series, output_dir: Path, config: Dict) -> Tuple[str, bool]:
    """处理单个样本的质量控制"""
    sample_id = str(row['SampleID'])
    start_time = datetime.now()
    logging.info(f"[{sample_id}] ▶▶ 开始处理样本 | {start_time.strftime('%H:%M:%S')}")
    try:
        logging.info(f"[{sample_id}] 启动处理流程")

        # 定位STAR结果目录
        star_root = find_star_results_dir(output_dir)
        sample_star_dir = star_root / "analysis_results" / sample_id / "starAlignment"
        sample_counts_dir = star_root / "analysis_results" / sample_id / "featurecounts"

        # 构建关键文件路径
        required_files = {
            "BAM文件": sample_star_dir / "Aligned.sortedByCoord.out.bam",
            "STAR日志": sample_star_dir / "Log.final.out",
            "file.unmap": sample_star_dir / "Unmapped.out.mate1",
            "count.file": sample_counts_dir / "counts.txt"
        }

        # 验证文件完整性
        for desc, path in required_files.items():
            if not path.exists():
                raise FileNotFoundError(f"{desc}不存在: {path}")
            if path.stat().st_size == 0:
                raise ValueError(f"{desc}为空文件: {path}")

        # 创建QC输出目录
        # qc_output = output_dir / sample_id
        qc_output = output_dir
        qc_output.mkdir(parents=True, exist_ok=True)

        # 执行质量控制
        success = run_quality_control(
            sample_id=sample_id,
            species=row['SampleGenus'],
            bam_file=required_files["BAM文件"],
            star_log=required_files["STAR日志"],
            unmap=required_files["file.unmap"],
            counts=required_files["count.file"],
            output_dir=qc_output,
            paired=row['sequencingType'].upper() == "PAIRED",
            config=config
        )

        return (sample_id, success)
    except Exception as e:
        logging.error(f"[{sample_id}] 处理失败: {str(e)}", exc_info=True)
        return (sample_id, False)
    finally:
        # ++++ 新增耗时日志 ++++
        duration = (datetime.now() - start_time).total_seconds()
        logging.info(f"[{sample_id}] ◀◀ 样本处理耗时 {duration:.2f}秒")


def generate_qc_report(output_dir: Path, download_dir: Path):
    """执行Rmd报告生成"""
    try:
        rmd_path = Path(__file__).parent / "report.Rmd"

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
                output_file = 'Post-QC-Report.html'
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

def generate_report(sample_sheet: Path, results: Dict, start_time: datetime, output_dir: Path):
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
    parser = argparse.ArgumentParser(description="RNA-Seq--postQc分析流程")
    parser.add_argument('--sub-analysis', required=True, help="子分析编号")
    parser.add_argument('--sample-sheet', type=Path, required=True, help="样本表路径")
    parser.add_argument('--config-dir', type=Path, required=True, help="配置目录")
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
    results = {}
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
    样本数       : {len(samples)}
    输出目录     : {args.output_dir}
    配置目录     : {args.config_dir}
    线程数       : {args.threads}
    =============================================
    """)

    # 并行处理
    try:
        with ProcessPoolExecutor(max_workers=args.threads) as executor:
            # ========== 任务提交 ==========
            futures = {}
            for _, row in samples.iterrows():
                future = executor.submit(
                    process_sample,
                    row=row,
                    output_dir=args.output_dir,
                    config=config
                )
                sample_id = row['SampleID']
                futures[future] = sample_id
                logging.info(f"已提交样本 {sample_id}")

            # ========== 结果收集 ==========
            results = {}
            for future in as_completed(futures):
                sample_id = futures[future]
                try:
                    sid, success = future.result()
                    status = "成功" if success else "失败"
                    results[sid] = (success, None)
                    logging.info(f"样本 {sid} 处理{status}")
                except Exception as e:
                    logging.error(f"样本 {sample_id} 处理异常: {str(e)}")
                    results[sample_id] = (False, None)

        report_success = generate_qc_report(args.output_dir, download_dir)

        if report_success:
            logging.info(f"报告已生成至: {download_dir}/Post-QC-Report.html")
        else:
            logging.error("报告生成失败，请检查日志")

        # ========== 报告生成 ==========
        generate_report(args.sample_sheet, results, start_time, args.output_dir)

        # 生成MultiQC报告
        # subprocess.run([
        #     "multiqc",
        #     str(args.output_dir),
        #     "-m", "rseqc",
        #     "-o", str(download_dir),
        #     "-n", "postQc_Report.html",
        #     "--force",
        #     "--dirs-depth", "2",
        #     "--no-data-dir"
        # ], check=True)

        logging.info(f"分析完成，总耗时: {(datetime.now() - start_time).total_seconds() / 60:.1f}分钟")

    except Exception as e:
        logging.error(f"主流程异常: {str(e)}", exc_info=True)
        sys.exit(1)

    # ========== 资源清理 ==========
    finally:
        logging.debug("清理资源...")
        for handler in logging.getLogger().handlers:
            handler.close()

if __name__ == "__main__":
    main()