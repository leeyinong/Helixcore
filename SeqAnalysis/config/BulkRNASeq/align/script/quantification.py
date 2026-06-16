import pandas as pd
import subprocess
from pathlib import Path
from typing import List
import logging
import numpy as np

def get_annotation_info(species: str, config: dict) -> Path:
    """获取物种对应的注释文件（独立于STAR配置）"""
    species_clean = species.strip().lower()
    genomes = config['genomes']

    # 优先精确匹配
    if species_clean in [k.lower() for k in genomes]:
        matched_key = [k for k in genomes if k.lower() == species_clean][0]
        annotation = Path(genomes[matched_key]['annotation'])
    # 模糊匹配
    elif "human" in species_clean:
        annotation = Path(genomes['Human']['annotation'])
    elif "mus" in species_clean:
        annotation = Path(genomes['mus']['annotation'])
    # 默认配置
    else:
        logging.warning(f"使用默认注释文件: {species}")
        annotation = Path(genomes['default']['annotation'])

    if not annotation.exists():
        raise FileNotFoundError(f"注释文件不存在: {annotation}")
    return annotation


def run_featurecounts(
        bam: Path,
        output_dir: Path,
        species: str,
        seq_type: str,
        config: dict
) -> Path:
    """运行featureCounts定量"""
    annotation = get_annotation_info(species, config)
    output_dir.mkdir(parents=True, exist_ok=True)
    counts_file = output_dir / "counts.txt"

    cmd = [
        "featureCounts",
        "-T", str(config['threads']),
        "-a", str(annotation),
        "-o", str(counts_file),
        "-t", config['feature_type'],
        "-g", config['gene_id'],
        # "-f"
        "--extraAttributes", ",".join(config['extraAttributes'])
        # str(bam)
    ]

    # 根据测序类型添加参数
    if seq_type.upper() == 'PAIRED':
        cmd.extend([
            "-s", str(config['strandedness']),  # 链特异性参数
            "-p",  # 片段计数模式
            "--countReadPairs"  # 统计read pairs而非reads
        ])

    cmd.append(str(bam))

    try:
        logging.info(f"运行featureCounts: {' '.join(cmd)}")
        result = subprocess.run(
            cmd,
            check=True,
            stderr=subprocess.PIPE,
            universal_newlines=True
        )
        return counts_file
    except subprocess.CalledProcessError as e:
        error_msg = f"""
            featureCounts失败!
            命令: {' '.join(cmd)}
            错误: {e.stderr if e.stderr else '无错误信息'}
            """
        logging.error(error_msg)
        raise RuntimeError(error_msg)


def merge_counts(output_dir: Path, download_dir: Path, config: dict) -> Path:
    """合并所有样本的计数文件，保留gene_name和gene_type等属性
    :type config: object
    """
    count_files = list(output_dir.glob("*/featurecounts/counts.txt"))
    merged_df = None
    attributes = config['featurecounts'].get('attributes', [])

    if not count_files:
        logging.warning("未找到任何计数文件，请检查输出目录结构")
        return download_dir / "gene_counts_matrix.csv"

    logging.info(f"找到 {len(count_files)} 个计数文件，开始合并...")

    for cf in count_files:
        sample_id = cf.parent.parent.name
        logging.info(f"处理样本 {sample_id} 的计数文件: {cf}")

        try:
            # 读取文件，处理注释行
            df = pd.read_csv(cf, sep='\t', comment='#', index_col=0)

            # 提取属性列和计数列
            counts_col = df.columns[-1]
            attr_cols = [col for col in df.columns if col in attributes]
            sample_df = df[attr_cols + [counts_col]].copy()
            sample_df.rename(columns={counts_col: sample_id}, inplace=True)

            if merged_df is None:
                # 初始化合并矩阵（保留属性列）
                merged_df = sample_df
                logging.info(f"初始化合并矩阵，属性列: {attr_cols}")
            else:
                # 检查基因ID是否一致
                if not merged_df.index.equals(sample_df.index):
                    raise ValueError(f"样本 {sample_id} 的基因ID与已有矩阵不匹配")

                # 仅添加样本列（假设属性列相同）
                merged_df[sample_id] = sample_df[sample_id]

        except Exception as e:
            logging.error(f"处理样本 {sample_id} 失败: {str(e)}")
            continue

    # 保存结果
    output_file = download_dir / "gene_counts_matrix.csv"
    if merged_df is not None:
        # 确保属性列在前
        column_order = attributes + sorted([col for col in merged_df.columns if col not in attributes])
        merged_df[column_order].to_csv(output_file)
        logging.info(f"成功合并 {len(merged_df.columns) - len(attributes)} 个样本，保存至: {output_file}")
        # =====================================
        # 替换列名为SampleName
        # =====================================
        renamed_df = merged_df.copy()

        try:
            # 读取样本信息表
            sample_info_file = download_dir / "samples_full.csv"
            if sample_info_file.exists():
                # 读取样本信息表
                sample_info_df = pd.read_csv(sample_info_file, sep=',')

                # 创建SampleID到SampleName的映射字典
                id_to_name = sample_info_df.set_index('SampleID')['SampleName'].astype(str).to_dict()
                id_to_name = {str(k): v for k, v in id_to_name.items()}

                # 分离属性列和样本列
                attribute_cols = [col for col in merged_df.columns if col in attributes]
                sample_cols = [col for col in merged_df.columns if col not in attributes]

                # 替换样本列名
                renamed_cols = []
                for col in sample_cols:
                    # 如果列名在映射字典中则替换，否则保留原列名
                    renamed_cols.append(id_to_name.get(col, col))

                # 更新列名
                new_columns = attribute_cols + renamed_cols
                renamed_df.columns = new_columns

                # 保存重命名后的文件
                renamed_file = download_dir / "gene_counts_matrix(SampleName).csv"
                renamed_df.to_csv(renamed_file)
                logging.info(f"已创建重命名样本的计数矩阵: {renamed_file}")
            else:
                logging.warning(f"未找到样本信息文件: {sample_info_file}，跳过列名替换")
        except Exception as e:
            logging.error(f"重命名样本列时出错: {str(e)}", exc_info=True)
    else:
        logging.warning("合并后的数据矩阵为空，创建空文件")
        output_file.touch()

    # =====================================
    # FPKM和TPM计算部分
    # =====================================
    # if renamed_df is not None and 'gene_type' in renamed_df.columns:
    #     # 筛选protein_coding基因
    #     renamed_df_pc = renamed_df[renamed_df['gene_type'] == 'protein_coding'].copy()
    #     logging.info(f"筛选出 {len(renamed_df_pc)} 个protein_coding基因")
    # else:
    #     renamed_df_pc = renamed_df
    #     if 'gene_type' not in renamed_df.columns:
    #         logging.warning("未找到'gene_type'列，将使用全基因集计算FPKM/TPM")
    #     else:
    #         logging.warning("未找到protein_coding基因，将使用全基因集计算FPKM/TPM")
    #
    # if renamed_df_pc is None or renamed_df_pc.empty:
    #     logging.warning("合并后的数据矩阵为空，跳过FPKM/TPM计算")
    #     return output_file

    processed_df = renamed_df.copy()

    if processed_df is None or processed_df.empty:
        logging.warning("合并后的数据矩阵为空，跳过FPKM/TPM计算")
        return output_file

    try:
        # 1. 准备基因长度和样本矩阵
        if 'Length' not in processed_df.columns:
            raise KeyError("合并矩阵中缺失基因长度列'Length'，无法计算FPKM/TPM")

        # 分离属性列和样本计数列
        attributes = config['featurecounts'].get('attributes', [])
        sample_columns = [col for col in processed_df.columns
                          if col not in attributes and col != 'Length']

        gene_lengths = processed_df['Length'].values
        count_matrix = processed_df[sample_columns].values.astype(float)

        # 处理长度<=0的基因（避免除零错误）
        if np.any(gene_lengths <= 0):
            zero_mask = gene_lengths <= 0
            logging.warning(f"发现 {np.sum(zero_mask)} 个基因长度<=0，已替换为1")
            gene_lengths = np.where(zero_mask, 1, gene_lengths)

        # 2. 计算FPKM矩阵 (公式: FPKM = (counts × 10^9) / (gene_length × total_counts))
        total_counts = np.sum(count_matrix, axis=0)
        # 添加极小值避免除零错误
        total_counts_safe = np.where(total_counts == 0, 1e-10, total_counts)

        fpkm = (count_matrix * 1e9) / (gene_lengths[:, np.newaxis] * total_counts_safe)
        fpkm_df = processed_df.copy()
        fpkm_df[sample_columns] = fpkm

        # 3. 计算TPM矩阵 (公式: TPM = (counts / gene_length) * (10^6 / sum(counts / gene_length)))
        rpk = count_matrix / (gene_lengths[:, np.newaxis] / 1000)  # Reads per kilobase
        scaling_factors = np.sum(rpk, axis=0) / 1e6
        # 处理全零样本
        scaling_factors_safe = np.where(scaling_factors == 0, 1e-10, scaling_factors)
        tpm = rpk / scaling_factors_safe

        tpm_df = processed_df.copy()
        tpm_df[sample_columns] = tpm

        # 4. 保存结果文件
        fpkm_file = download_dir / "gene_fpkm_matrix_proteincoding.csv"
        tpm_file = download_dir / "gene_tpm_matrix_proteincoding.csv"

        fpkm_df.to_csv(fpkm_file)
        tpm_df.to_csv(tpm_file)

        logging.info(f"FPKM矩阵已保存至: {fpkm_file}")
        logging.info(f"TPM矩阵已保存至: {tpm_file}")

        # 验证TPM计算（每个样本的TPM总和应为1e6）
        sample_sums = np.sum(tpm, axis=0)
        for i, col in enumerate(sample_columns):
            if not np.isclose(sample_sums[i], 1e6, rtol=1e-3):
                logging.warning(f"样本 {col} 的TPM总和异常: {sample_sums[i]:.2f} (预期值1000000±0.1%)")

    except Exception as e:
        logging.error(f"计算FPKM/TPM时出错: {str(e)}", exc_info=True)

    return output_file

