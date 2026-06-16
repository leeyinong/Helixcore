import subprocess
from pathlib import Path
import logging
from typing import Optional


def run_kraken(
        r1: Path,
        r2: Optional[Path],
        output_dir: Path,
        config: dict
) -> None:
    """
    执行Kraken2物种分类分析

    参数:
        r1: R1文件路径
        r2: R2文件路径（双端时提供）
        output_dir: 结果输出目录
        config: 配置字典
    """
    try:
        output_dir.mkdir(parents=True, exist_ok=True)
        sample_id = output_dir.parent.name

        # 验证数据库路径
        db_path = Path(config['db_path'])
        if not db_path.exists():
            raise FileNotFoundError(f"Kraken2数据库不存在: {db_path}")

        # 构建输出文件路径
        report_file = output_dir / f"{sample_id}_report.txt"
        kraken_output = output_dir / f"{sample_id}_output.txt"

        # 构建基础命令
        cmd = [
            "kraken2",
            "--db", str(db_path),
            "--threads", str(config.get('threads', 8)),
            "--report", str(report_file),
            "--output", str(kraken_output),
            "--gzip-compressed"
        ]

        # 处理单端/双端模式
        if r2 and r2.exists():
            cmd.extend(["--paired", str(r1), str(r2)])
            logging.info(f"双端模式分析: {r1.name} & {r2.name}")
        else:
            cmd.append(str(r1))
            logging.info(f"单端模式分析: {r1.name}")

        # 运行Kraken2
        subprocess.run(cmd, check=True)

        # 生成Krona输入文件
        krona_converter = Path(config.get('krona_converter', 'kreport2krona.py'))
        krona_input = output_dir / "krona_input.txt"
        subprocess.run([
            str(krona_converter),
            "-r", str(report_file),
            "-o", str(krona_input)
        ], check=True)

        # Bracken丰度分析
        bracken_output = output_dir / f"{sample_id}_bracken.txt"
        subprocess.run([
            "bracken",
            "-d", str(db_path),
            "-i", str(report_file),
            "-o", str(bracken_output),
            "-r", str(config.get('read_length', 150)),
            "-t", str(config.get('threshold', 10))
        ], check=True)

    except subprocess.CalledProcessError as e:
        error_msg = f"Kraken2分析失败: {e.stderr if e.stderr else e.stdout}"
        logging.error(error_msg)
        raise RuntimeError(error_msg)
    except Exception as e:
        logging.error(f"未知错误: {str(e)}")
        raise