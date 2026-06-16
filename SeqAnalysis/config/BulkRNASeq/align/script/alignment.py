from pathlib import Path
import subprocess
import logging
import os
from typing import Tuple, Optional


def get_genome_info(species: str, config: dict) -> Tuple[Path, Path]:
    """获取物种基因组配置"""
    species = species.strip().lower()
    genomes = config['genomes']

    # 模糊匹配
    matched = [k for k in genomes if k.lower() == species]
    if not matched:
        logging.warning(f"使用默认基因组配置: {species}")
        matched = ['default']

    genome = genomes[matched[0]]
    index = Path(genome['index'])
    gtf = Path(genome['gtf'])

    if not index.exists():
        raise FileNotFoundError(f"基因组索引不存在: {index}")
    if not gtf.exists():
        raise FileNotFoundError(f"注释文件不存在: {gtf}")

    return index, gtf


def run_star_alignment(
        r1: Path,
        r2: Optional[Path],
        output_dir: Path,
        species: str,
        config: dict
) -> Path:
    """运行STAR比对"""
    output_dir.mkdir(parents=True, exist_ok=True)

    # 获取基因组信息
    genome_index, annotation_gtf = get_genome_info(species, config)

    input_files = [str(r1)]
    if r2:
        input_files.append(str(r2))

    cmd = [
        "STAR",
        "--genomeDir", str(genome_index),
        "--readFilesIn", *input_files,
        "--readFilesCommand", "zcat",
        "--runThreadN", str(config['threads']),
        "--outFileNamePrefix", str(output_dir / "") + os.sep,
        "--outSAMtype", "BAM", "SortedByCoordinate",
        "--quantMode", "GeneCounts",
        # "--sjdbGTFfile", str(annotation_gtf),
        "--outSAMunmapped", "Within",
        "--outReadsUnmapped", "Fastx",
        "--outBAMcompression", str(config['bam_compression']),
        "--outTmpDir", str(output_dir / "STAR_tmp")
    ]

    cmd = [c for c in cmd if c]

    logging.info(f"运行STAR命令: {' '.join(cmd)}")

    try:
        result = subprocess.run(
            cmd,
            check=True,
            capture_output=True,
            text=True
        )
        return output_dir / "Aligned.sortedByCoord.out.bam"

    except subprocess.CalledProcessError as e:
        error_detail = f"""
    STAR运行失败!
    命令: {e.cmd}
    退出码: {e.returncode}
    标准输出: {e.stdout}
    标准错误: {e.stderr}
            """
        logging.error(error_detail)
        raise RuntimeError(f"STAR比对过程失败，退出码 {e.returncode}。详细信息请查看日志。") from e

    except FileNotFoundError:
        logging.error(f"STAR可执行文件未找到。请确保STAR已安装并在PATH环境变量中。")
        raise RuntimeError("STAR软件未找到，请检查安装和配置。")
    # try:
    #     logging.info(f"运行STAR: {' '.join(cmd)}")
    #     subprocess.run([c for c in cmd if c], check=True)
    #     return output_dir / "Aligned.sortedByCoord.out.bam"
    # except subprocess.CalledProcessError as e:
    #     raise RuntimeError(f"STAR运行失败: {e.stderr.decode()}")
