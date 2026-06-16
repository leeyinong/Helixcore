import subprocess
from pathlib import Path
from typing import Tuple, Optional
import logging


def run_trimmomatic(
        r1: Path,
        r2: Optional[Path],
        output_dir: Path,
        seq_type: str,
        platform: str,
        config: dict
) -> Tuple[Path, Optional[Path]]:
    """运行Trimmomatic过滤"""
    output_dir.mkdir(parents=True, exist_ok=True)

    # 获取平台参数
    #platform_cfg = config['platforms'].get(platform, config['platforms']['default'])
    #adapters = platform_cfg['adapters']
    platform_cfg = config['platforms'].get(platform)
    # 只有当平台配置存在且包含适配器时才使用
    if platform_cfg and 'adapters' in platform_cfg:
        adapters = platform_cfg['adapters']
    else:
        adapters = None

    # 定义输出文件
    base_name = r1.stem.split('_')[0]
    trimmed_r1 = output_dir / f"{base_name}_trimmed_R1.fq.gz"
    trimmed_r2 = output_dir / f"{base_name}_trimmed_R2.fq.gz" if seq_type == 'PAIRED' else None

    # 初始化基础命令
    cmd = ["trimmomatic", "PE" if seq_type == "PAIRED" else "SE", "-threads", str(config['threads'])]

    # 添加输入/输出文件参数
    if seq_type == "PAIRED":
        cmd += [
            str(r1), str(r2),
            str(trimmed_r1),
            str(output_dir / "unpaired_R1.fq.gz"),
            str(trimmed_r2),
            str(output_dir / "unpaired_R2.fq.gz")
        ]
    else:
        cmd += [
            str(r1),
            str(trimmed_r1)
        ]

    filter_params = []
    # 仅在适配器明确指定且文件存在时添加ILLUMINACLIP参数
    if adapters and Path(adapters).exists():
        filter_params.append(f"ILLUMINACLIP:{adapters}:{config['clip_params']}")
    # 添加其他固定参数
    filter_params += [
        f"LEADING:{config['quality']['leading']}",
        f"TRAILING:{config['quality']['trailing']}",
        f"SLIDINGWINDOW:{config['quality']['window_size']}:{config['quality']['window_quality']}",
        f"MINLEN:{config['min_length']}"
    ]

    cmd += filter_params

    try:
        logging.info(f"运行Trimmomatic: {' '.join(cmd)}")
        # 安全捕获日志
        with open(output_dir / "trimmomatic.log", "w") as log_file:
            subprocess.run(
                cmd,
                stderr=log_file,  # 直接捕获标准错误流
                check=True
            )
        return (trimmed_r1, trimmed_r2)
    except subprocess.CalledProcessError as e:
        # 更健壮的错误信息处理
        error_msg = f"Trimmomatic失败: {e.stderr.decode() if e.stderr else 'Unknown error'}"
        logging.error(error_msg)
        raise RuntimeError(error_msg)
    except Exception as e:
        logging.error(f"未知错误: {str(e)}")
        raise
