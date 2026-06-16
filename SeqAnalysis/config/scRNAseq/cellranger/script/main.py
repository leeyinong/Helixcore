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
from typing import Dict, Tuple, Optional, List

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
            encoding='utf-8-sig'
        )
        logging.info(f"全量样本表已更新：{master_path}")
    except Exception as e:
        logging.error(f"全量表更新失败：{str(e)}")
        raise



def load_config(config_dir: Path) -> Dict:
    """加载配置文件"""
    config_path = config_dir / "cellranger.yaml"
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



def map_species_to_short(species: str) -> str:
    """将样本表中的物种映射为R脚本中的简称"""
    species_mapping = {
        'mus musculus': 'mum',
        'homo sapiens': 'homo',
        'mouse': 'mum',
        'human': 'homo',
        'mm': 'mum',
        'hs': 'homo',
        'mum': 'mum',
        'homo': 'homo'
    }

    species_lower = species.lower().strip()
    if species_lower in species_mapping:
        return species_mapping[species_lower]
    else:
        # 尝试模糊匹配
        if 'mus' in species_lower or 'mouse' in species_lower or 'mm' in species_lower:
            return 'mum'
        elif 'homo' in species_lower or 'human' in species_lower or 'hs' in species_lower:
            return 'homo'
        else:
            logging.warning(f"无法识别的物种: {species}，使用默认值 'mum'")
            return 'mum'

def run_cellranger_r_script_single_sample(
    sample_id: str,
    species: str,
    r1_path: Path,
    r2_path: Optional[Path],
    output_dir: Path,
    config: Dict
) -> bool:
    """执行R质量控制脚本"""
    try:
        # 从配置中获取参数
        cellranger_config = config.get('cellranger', {})
        references_config = config.get('references', {})
        analysis_config = config.get('analysis', {})
        # 获取分析类型，默认为'gene'
        analysis_type = analysis_config.get('type', 'gene')
        # 获取物种简称
        species_short = map_species_to_short(species)
        # 准备R脚本参数 - 单样本模式
        args = [
            "Rscript",
            str(Path(__file__).parent / "Run_cellranger_pipe.R"),
            "--mode", "single",  # 单样本模式
            "--sample_id", sample_id,
            "--r1", str(r1_path),
            "--out_dir", str(output_dir),
            "--type", analysis_type,
            "--species", species_short
        ]

        # 如果有R2文件，添加R2参数
        if r2_path and r2_path.exists():
            args.extend(["--r2", str(r2_path)])

        # 添加其他配置参数
        args.extend(["--localcores", str(cellranger_config.get('localcores', 60))])

        # 添加参考基因组路径
        if analysis_type.lower() == 'gene':
            if species_short == 'mum':
                ref_path = references_config.get('gene_mum')
            else:  # homo
                ref_path = references_config.get('gene_homo')
        else:  # TCR 或 BCR
            if species_short == 'mum':
                ref_path = references_config.get('vdj_mum')
            else:  # homo
                ref_path = references_config.get('vdj_homo')

        if ref_path:
            args.extend(["--reference", ref_path])

        # 添加cellranger软件路径
        args.extend(["--cellranger_path", cellranger_config.get('software_path')])

        # 添加其他cellranger参数
        for param_name, param_value in cellranger_config.items():
            if param_name not in ['software_path', 'localcores'] and param_value is not None:
                args.extend([f"--{param_name}", str(param_value)])

        logging.info(f"[{sample_id}] 执行R脚本命令 (单样本模式):")
        logging.info(f"[{sample_id}]   {' '.join(args)}")

        # 执行R脚本
        result = subprocess.run(
            args,
            check=False,
            stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT,
            text=True,
            start_new_session=True
        )

        # 如果有R2文件，添加R2参数
        if r2_path and r2_path.exists():
            args.extend(["--r2", str(r2_path)])

        # 添加其他配置参数
        args.extend(["--localcores", str(cellranger_config.get('localcores', 60))])

        # 添加参考基因组路径
        if analysis_type.lower() == 'gene':
            if species_short == 'mum':
                ref_path = references_config.get('gene_mum')
            else:  # homo
                ref_path = references_config.get('gene_homo')
        else:  # TCR 或 BCR
            if species_short == 'mum':
                ref_path = references_config.get('vdj_mum')
            else:  # homo
                ref_path = references_config.get('vdj_homo')

        if ref_path:
            args.extend(["--reference", ref_path])

        # 添加cellranger软件路径
        args.extend(["--cellranger_path", cellranger_config.get('software_path')])

        # 添加其他cellranger参数
        for param_name, param_value in cellranger_config.items():
            if param_name not in ['software_path', 'localcores'] and param_value is not None:
                args.extend([f"--{param_name}", str(param_value)])

        logging.info(f"[{sample_id}] 执行R脚本命令 (单样本模式):")
        logging.info(f"[{sample_id}]   {' '.join(args)}")

        # 执行R脚本
        result = subprocess.run(
            args,
            check=False,
            stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT,
            text=True,
            start_new_session=True
        )

        # 记录执行日志
        log_path = output_dir.parent / f"{sample_id}_cellranger_runtime.log"
        with open(log_path, "w") as f:
            f.write(result.stdout)

        if result.returncode != 0:
            logging.error(f"[{sample_id}] ❌ R脚本执行失败 | 状态码: {result.returncode}")
            if result.stdout:
                error_preview = result.stdout[:1000] if len(result.stdout) > 1000 else result.stdout
                logging.debug(f"[{sample_id}] 错误输出预览:\n{error_preview}")
            return False

        logging.info(f"[{sample_id}] ✅ R脚本执行成功")
        return True

    except subprocess.CalledProcessError as e:
        logging.error(f"[{sample_id}] R脚本执行失败: {e.stderr}")
        try:
            os.killpg(os.getpgid(e.process.pid), signal.SIGTERM)
            logging.error(f"[{sample_id}] 强制终止进程组: {e.cmd}")
        except:
            pass
        return False
    except Exception as e:
        logging.error(f"[{sample_id}] 未知错误: {str(e)}")
        return False


def process_sample(row: pd.Series, output_dir: Path, config: Dict) -> Tuple[str, bool]:
    """处理单个样本"""
    sample_id = str(row['SampleID'])
    sample_output_dir = output_dir / sample_id
    start_time = datetime.now()

    logging.info(f"[{sample_id}] ▶▶ 开始处理样本 | {start_time.strftime('%H:%M:%S')}")

    try:
        # 创建样本输出目录
        sample_output_dir.mkdir(parents=True, exist_ok=True)
        logging.info(f"[{sample_id}] 样本输出目录: {sample_output_dir}")

        # 获取样本信息
        seq_type = row['sequencingType'].upper()
        platform = row['sequencingPlatform']
        species = row['SampleGenus']

        # 检查输入文件
        r1_path = Path(row['R1LocationPath'])
        r2_path = Path(row['R2LocationPath']) if pd.notna(row['R2LocationPath']) and str(
            row['R2LocationPath']).strip() != '' else None

        if not r1_path.exists():
            raise FileNotFoundError(f"R1文件不存在: {r1_path}")

        if seq_type == "PAIRED" and (r2_path is None or not r2_path.exists()):
            raise FileNotFoundError(f"双端测序但R2文件不存在: {r2_path}")

        logging.info(f"[{sample_id}] 样本信息: 物种={species}, 测序类型={seq_type}, 平台={platform}")
        logging.info(f"[{sample_id}] 输入文件: R1={r1_path}, R2={r2_path}")

        # 执行R脚本 - 单样本模式
        success = run_cellranger_r_script_single_sample(
            sample_id=sample_id,
            r1_path=r1_path,
            r2_path=r2_path,
            output_dir=sample_output_dir,
            species=species,
            config=config
        )

        return (sample_id, success)

    except Exception as e:
        logging.error(f"[{sample_id}] 处理失败: {str(e)}", exc_info=True)
        return (sample_id, False)
    finally:
        duration = (datetime.now() - start_time).total_seconds()
        logging.info(f"[{sample_id}] ◀◀ 样本处理完成 | 耗时 {duration:.2f}秒")


def collect_and_copy_cellranger_reports(output_dir: Path, download_dir: Path) -> bool:
    """收集和复制cellranger生成的HTML报告到download目录"""
    try:
        # 确保download目录存在
        download_dir.mkdir(parents=True, exist_ok=True)

        # 在download目录下创建reports子目录用于存放报告
        reports_dir = download_dir / "cellranger_reports"
        reports_dir.mkdir(parents=True, exist_ok=True)

        # 查找所有cellranger输出目录
        processed_samples = []
        failed_samples = []

        for sample_dir in output_dir.iterdir():
            if not sample_dir.is_dir():
                continue

            sample_id = sample_dir.name
            logging.info(f"[{sample_id}] 查找cellranger报告...")

            # 查找cellranger的outs目录
            outs_dir = sample_dir / "outs"
            if not outs_dir.exists():
                logging.warning(f"[{sample_id}] 未找到outs目录")
                failed_samples.append(sample_id)
                continue

            # 查找web_summary.html
            web_summary_path = outs_dir / "web_summary.html"
            if not web_summary_path.exists():
                # 尝试查找其他可能的报告文件
                possible_reports = list(outs_dir.glob("*.html"))
                if not possible_reports:
                    logging.warning(f"[{sample_id}] 未找到HTML报告文件")
                    failed_samples.append(sample_id)
                    continue
                web_summary_path = possible_reports[0]

            # 复制报告到download目录
            dest_dir = reports_dir / sample_id
            dest_dir.mkdir(parents=True, exist_ok=True)

            # 复制web_summary.html
            dest_summary = dest_dir / "web_summary.html"
            shutil.copy2(web_summary_path, dest_summary)

            # 如果存在summary文件夹，也复制（包含JS/CSS资源）
            summary_dir = outs_dir / "summary"
            if summary_dir.exists() and summary_dir.is_dir():
                dest_summary_dir = dest_dir / "summary"
                if dest_summary_dir.exists():
                    shutil.rmtree(dest_summary_dir)
                shutil.copytree(summary_dir, dest_summary_dir)

            # 复制cloupe.cloupe文件（如果存在）
            cloupe_path = outs_dir / "cloupe.cloupe"
            if cloupe_path.exists():
                dest_cloupe = dest_dir / "cloupe.cloupe"
                shutil.copy2(cloupe_path, dest_cloupe)
                logging.info(f"[{sample_id}] 已复制cloupe文件")

            # 复制summary.csv文件（如果存在）
            summary_csv_path = outs_dir / "summary.csv"
            if summary_csv_path.exists():
                dest_summary_csv = dest_dir / "summary.csv"
                shutil.copy2(summary_csv_path, dest_summary_csv)
                logging.info(f"[{sample_id}] 已复制summary.csv文件")

            processed_samples.append(sample_id)
            logging.info(f"[{sample_id}] ✅ 已复制cellranger报告到 {dest_summary}")

        # 生成汇总报告
        generate_summary_report(processed_samples, failed_samples, output_dir, reports_dir)

        logging.info(f"报告收集完成:")
        logging.info(f"  - 成功处理: {len(processed_samples)} 个样本")
        logging.info(f"  - 处理失败: {len(failed_samples)} 个样本")
        if failed_samples:
            logging.warning(f"失败的样本: {failed_samples}")

        return True

    except Exception as e:
        logging.error(f"报告收集失败: {str(e)}", exc_info=True)
        return False


def generate_summary_report(processed_samples: List[str], failed_samples: List[str],
                            output_dir: Path, reports_dir: Path):
    """生成汇总报告页面"""
    try:
        # 生成简单的HTML汇总页面
        html_content = f"""
        <!DOCTYPE html>
        <html lang="zh-CN">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Cell Ranger 分析报告汇总</title>
            <style>
                body {{ font-family: Arial, sans-serif; margin: 40px; line-height: 1.6; }}
                .container {{ max-width: 1200px; margin: 0 auto; }}
                h1 {{ color: #333; border-bottom: 2px solid #4CAF50; padding-bottom: 10px; }}
                .summary {{ background: #f9f9f9; padding: 20px; border-radius: 5px; margin: 20px 0; }}
                .success {{ color: #4CAF50; }}
                .warning {{ color: #ff9800; }}
                .sample-list {{ display: grid; grid-template-columns: repeat(auto-fill, minmax(300px, 1fr)); gap: 20px; margin: 20px 0; }}
                .sample-card {{ 
                    background: white; 
                    border: 1px solid #ddd; 
                    border-radius: 5px; 
                    padding: 15px; 
                    box-shadow: 0 2px 5px rgba(0,0,0,0.1);
                }}
                .sample-card.success {{ border-left: 4px solid #4CAF50; }}
                .sample-card.failed {{ border-left: 4px solid #f44336; }}
                .sample-id {{ font-weight: bold; font-size: 1.1em; margin-bottom: 10px; }}
                .links {{ margin-top: 10px; }}
                a {{ color: #2196F3; text-decoration: none; }}
                a:hover {{ text-decoration: underline; }}
            </style>
        </head>
        <body>
            <div class="container">
                <h1>Cell Ranger 分析报告汇总</h1>

                <div class="summary">
                    <h2>📊 分析概览</h2>
                    <p><strong>分析时间:</strong> {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}</p>
                    <p><strong>输出目录:</strong> {output_dir}</p>
                    <p><strong>报告目录:</strong> {reports_dir}</p>
                    <p><span class="success"><strong>成功处理:</strong> {len(processed_samples)} 个样本</span></p>
                    <p><span class="warning"><strong>处理失败:</strong> {len(failed_samples)} 个样本</span></p>
                </div>

                <h2>📁 样本报告</h2>
                <div class="sample-list">
        """

        # 添加成功的样本
        for sample_id in processed_samples:
            report_path = f"{sample_id}/web_summary.html"
            html_content += f"""
                    <div class="sample-card success">
                        <div class="sample-id">✅ {sample_id}</div>
                        <div class="links">
                            <a href="{report_path}" target="_blank">查看Cell Ranger报告</a><br>
                        </div>
                    </div>
            """

        # 添加失败的样本
        for sample_id in failed_samples:
            html_content += f"""
                    <div class="sample-card failed">
                        <div class="sample-id">❌ {sample_id}</div>
                        <div class="links">
                            <span>处理失败，无可用报告</span>
                        </div>
                    </div>
            """

        html_content += """
                </div>

                <div class="summary">
                    <h2>📋 使用说明</h2>
                    <p>1. 点击上方链接可查看每个样本的详细Cell Ranger报告</p>
                    <p>2. 每个样本目录包含以下文件：</p>
                    <ul>
                        <li><code>web_summary.html</code> - Cell Ranger HTML报告</li>
                        <li><code>summary/</code> - 报告依赖的资源文件</li>
                        <li><code>cloupe.cloupe</code> - Loupe Cell Browser文件（如存在）</li>
                        <li><code>summary.csv</code> - 汇总统计表格（如存在）</li>
                    </ul>
                </div>
            </div>
        </body>
        </html>
        """

        # 保存汇总报告
        summary_path = reports_dir / "index.html"
        with open(summary_path, 'w', encoding='utf-8') as f:
            f.write(html_content)

        logging.info(f"汇总报告已生成: {summary_path}")

    except Exception as e:
        logging.error(f"生成汇总报告失败: {str(e)}")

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
    parser = argparse.ArgumentParser(description="scRNA-Seq--cellRanger分析流程")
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

        # ========== 收集和复制cellranger报告 ==========
        report_success = collect_and_copy_cellranger_reports(args.output_dir, download_dir)

        if report_success:
            reports_dir = download_dir / "cellranger_reports"
            logging.info(f"✅ 报告收集完成，请访问: {reports_dir}/index.html")
        else:
            logging.error("❌ 报告收集失败，请检查日志")

        # ========== 生成执行结果报告 ==========
        generate_report(args.sample_sheet, results, start_time, args.output_dir)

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