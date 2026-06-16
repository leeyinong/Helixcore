import subprocess
import logging
from pathlib import Path
from typing import Optional


def run_fastqc(
        r1: Path,
        r2: Optional[Path],
        output_dir: Path,
        config: dict
) -> None:
    """
    执行FastQC分析，适配单端和双端测序数据

    参数:
        r1: R1文件路径
        r2: R2文件路径（双端时提供）
        output_dir: 结果输出目录
        config: 配置字典
    """
    try:
        output_dir.mkdir(parents=True, exist_ok=True)

        # 构建命令
        cmd = [
            "fastqc",
            "-o", str(output_dir),
            "-t", str(config.get('threads', 4)),
            str(r1)
        ]

        # 添加R2文件（双端模式）
        if r2 is not None and r2.exists():
            cmd.append(str(r2))
            logging.info(f"双端模式分析: {r1.name} & {r2.name}")
        else:
            logging.info(f"单端模式分析: {r1.name}")

        # 运行命令
        result = subprocess.run(
            cmd,
            check=True,
            stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT,
            text=True
        )

        # 记录调试信息
        if result.stdout:
            logging.debug(f"FastQC输出:\n{result.stdout}")

    except subprocess.CalledProcessError as e:
        error_msg = f"FastQC分析失败: {e.stdout}"
        logging.error(error_msg)
        raise RuntimeError(error_msg)
    except Exception as e:
        logging.error(f"未知错误: {str(e)}")
        raise