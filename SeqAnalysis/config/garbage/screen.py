# script/screen.py
import subprocess
import logging
from pathlib import Path

def run_screen(r1: Path, r2: Path, output_dir: Path, config: dict):
    """执行FastQ Screen污染检测"""
    output_dir.mkdir(parents=True, exist_ok=True)
    
    cmd = [
        "fastq_screen",
        "--conf", config['config_path'],
        "--outdir", str(output_dir),
        "--aligner", config.get('aligner', 'bowtie2'),
        "--subset", str(config.get('subset', 100000)),
        "--threads", str(config.get('threads', 4)),
        str(r1), str(r2)
    ]
    
    try:
        logging.info(f"启动FastQ Screen: {' '.join(cmd)}")
        result = subprocess.run(
            cmd,
            check=True,
            stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT,
            text=True
        )
        logging.debug(f"FastQ Screen输出:\n{result.stdout}")
    except subprocess.CalledProcessError as e:
        error_msg = f"FastQ Screen失败: {e.stdout if e.stdout else e.stderr}"
        logging.error(error_msg)
        raise RuntimeError(error_msg)