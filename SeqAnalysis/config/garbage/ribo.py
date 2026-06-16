# script/ribo.py
import subprocess
import logging
from pathlib import Path

def run_ribodetector(r1: Path, r2: Path, output_dir: Path, config: dict):
    """执行核糖体RNA检测"""
    output_dir.mkdir(parents=True, exist_ok=True)
    
    cmd = [
        "ribodetector_cpu",
        "-i", str(r1),
        "-i", str(r2),
        "-t", str(config.get('threads', 8)),
        "-l", str(config.get('min_length', 30)),
        "--chunk_size", str(config.get('chunk_size', 1000000)),
        "-o", str(output_dir / "non_ribo_R1.fq.gz"),
        "-o", str(output_dir / "non_ribo_R2.fq.gz")
    ]
    
    try:
        logging.info(f"启动RiboDetector: {' '.join(cmd)}")
        result = subprocess.run(
            cmd,
            check=True,
            stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT,
            text=True
        )
        logging.debug(f"RiboDetector输出:\n{result.stdout}")
        
        # 生成统计报告
        stats_cmd = [
            "ribodetector_cpu",
            "stats",
            "-i", str(r1),
            "-i", str(r2),
            "-s", str(output_dir / "ribo_stats.tsv")
        ]
        subprocess.run(stats_cmd, check=True)
        
    except subprocess.CalledProcessError as e:
        error_msg = f"RiboDetector失败: {e.stdout if e.stdout else e.stderr}"
        logging.error(error_msg)
        raise RuntimeError(error_msg)