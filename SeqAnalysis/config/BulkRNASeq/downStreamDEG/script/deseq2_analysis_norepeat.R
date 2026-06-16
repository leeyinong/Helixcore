# deseq2_analysis_norepeat.R
#!/usr/bin/env Rscript
suppressPackageStartupMessages({
  library(optparse)
  library(DESeq2)
  library(tidyverse)
  library(ggrepel)
  library(pheatmap)
  library(ggplot2)
  library(NOISeq)
  library(biomaRt)
})

option_list <- list(
  make_option(c("-c", "--counts"), type="character", help="Counts矩阵文件路径"),
  make_option(c("-m", "--metadata"), type="character", help="样本元数据文件路径"),
  make_option(c("-o", "--output"), type="character", default="results",
             help="输出目录路径"),
  make_option(c("-g", "--gene_types"), type="character", default="protein_coding",
             help="逗号分隔的基因类型列表"),
  make_option(c("-s", "--species"), type="character", default="mus",
             help="物种缩写（human/mus）"),
  make_option(c("-p", "--padj_cutoff"), type="double", default=0.05,
             help="显著性阈值"),
  make_option(c("-l", "--lfc_cutoff"), type="double", default=1,
             help="差异倍数阈值(log2)"),
  make_option(c("-r", "--prob_cutoff"), type="double", default=0.9,
             help="显著性概率阈值（NOISeq使用概率）")
)

opt <- parse_args(OptionParser(option_list=option_list))

# 核心分析函数
analyze_priority_groups <- function(count_data,
                                    meta_data,
                                    output_dir,
                                    gene_types,
                                    prob_cutoff,
                                    lfc_cutoff ) {
  # 添加Replicate信息
  meta_clean <- meta_data %>%
    group_by(DownGroup) %>%
    mutate(Replicate = row_number()) %>%
    ungroup() %>%
    dplyr::select(SampleID, group = DownGroup, Replicate)

  # 验证分组信息
  if (n_distinct(meta_clean$group) < 2) stop("至少需要两个分组进行比较")

  # 获取所有分组并排序
  groups <- sort(unique(meta_clean$group))

  # 生成所有两两比较
  comparisons <- combn(groups, 2, simplify = FALSE)

    # 从count_data中提取基因ID和基因名称的对应关系
    gene_name_mapping <- count_data %>%
      rownames_to_column("GeneID") %>%
      dplyr::select(GeneID, gene_name)

  # 基因类型筛选
  filtered_counts <- count_data %>%
    filter(gene_type %in% strsplit(gene_types, ",")[[1]])

  cat("使用模拟GC含量数据继续分析...\n")
  set.seed(12345)  # 设置随机种子保证结果可重复
  # 根据基因长度生成有生物学意义的模拟GC含量
  count_data$gc_content <- 0.4 + 0.1 * scale(log(count_data$Length))[,1] + rnorm(nrow(count_data), 0, 0.05)

  # 将GC含量限制在合理范围内(0.3-0.6)
  count_data$gc_content <- pmax(0.3, pmin(0.6, count_data$gc_content))

  cat(sprintf("模拟GC含量统计: 均值=%.3f, 范围=[%.3f, %.3f]\n",
              mean(count_data$gc_content),
              min(count_data$gc_content),
              max(count_data$gc_content)))
  # 准备NOISeq输入数据
  count_matrix <- as.matrix(count_data[, meta_clean$SampleID])
  rownames(count_matrix) <- rownames(count_data)

  count_matrix_filtered1 <- count_matrix[rowSums(count_matrix) > 0, ]
  norm_mat <- tmm(count_matrix_filtered1)
  norm_df <- as.data.frame(norm_mat)
  norm_df$Geneid <- rownames(norm_mat)
  norm_df <- norm_df[, c("Geneid", setdiff(colnames(norm_df), "Geneid"))]
  write_csv(norm_df, file.path(output_dir, "normalized_rle_counts.csv"))

  # 创建因子数据框（NOISeq要求的格式）
  myfactors <- data.frame(
    Condition = meta_clean$group,          # 这里只有一列
    row.names = meta_clean$SampleID         # 把 SampleID 设为行名
  )

  # 创建NOISeq数据对象
  cat("创建NOISeq数据对象...\n")
  mydata <- readData(
    data = count_matrix,
    factors = myfactors
  )

  length_vector <- pull(count_data, Length)
  gc_vector <- pull(count_data, gc_content)
  biotype_vector <- pull(count_data, gene_type)

  names(length_vector) <- rownames(count_data)
  names(gc_vector) <- rownames(count_data)
  names(biotype_vector) <- rownames(count_data)

  # 使用addData添加生物学注释信息
  cat("添加生物学注释信息...\n")
  mydata <- addData(mydata,
                    length = length_vector,
                    gc = gc_vector,
                    biotype = biotype_vector)

  # 数据质控和探索性分析
  cat("进行数据质控分析...\n")
  dir.create(output_dir, showWarnings = FALSE, recursive = TRUE)  # 1. 样本间相关性分析
  mycd <- dat(mydata, type = "cd", norm = FALSE)
  png(file.path(output_dir, "sample_condition_differences.png"), width=8, height=6, units="in", res=300)
  explo.plot(mycd)
  dev.off()


  # 2. 表达水平分析
  mybiodetection <- dat(mydata, type = "biodetection", norm = FALSE)
  png(file.path(output_dir, "biodetection_plot.png"), width=10, height=6, units="in", res=300)
  explo.plot(mybiodetection)
  dev.off()

  # 4. PCA分析
  mypca <- dat(mydata, type = "PCA")
  png(file.path(output_dir, "pca_plot.png"), width=8, height=6, units="in", res=300)
  explo.plot(mypca)
  dev.off()

  # 过滤低表达基因
  myfilt <- filtered.data(
    dataset = count_matrix,                # 原始计数矩阵
    factor   = myfactors$Condition,   # 分组信息
    norm     = FALSE,                  # 这里使用原始计数
    method   = 1,                      # CPM 方法
    cpm      = 1,                      # 每个样本最低 1 CPM
    cv.cutoff = 100,                  # 变异系数阈值（可选）
    p.adj    = "fdr"                   # 多重检验校正（可选）
  )

  mydata_filtered <- readData(data = myfilt, factors = myfactors)

  # 遍历比较
  walk(comparisons, function(pair) {
    contrast_name <- paste(pair[2], "vs", pair[1])
    contrast_dir <- file.path(output_dir, contrast_name)
    dir.create(contrast_dir, showWarnings = FALSE, recursive = TRUE)

    cat("分析对比:", contrast_name, "\n")

    # 运行NOISeq差异分析
    # NOISeq专门为无重复或重复少的数据设计
    noiseq_results <- noiseq(
      input = mydata_filtered,
      factor = "Condition",
      conditions = c(pair[1], pair[2]),  # 指定比较条件
      replicates  = "no",
      k = 0.5,                   # 低计数校正参数，用于平滑方差
      norm = "tmm",
      pnr = 0.2,                 # 添加的噪声比例，默认0.2
      nss = 5,                   # 每组的模拟样本数，默认5
      v = 0.02,                  # 噪声方差，默认0.02
      lc = 1                     # 低计数基因的校正参数
    )

    ## 1. 提取 DEGs
    deg_df <- as.data.frame(degenes(noiseq_results, q = 0.8, M = NULL)) %>%
      rownames_to_column("GeneID") %>%
      mutate(logFC = M, pProb = prob) %>%
      left_join(gene_name_mapping, by = "GeneID") %>%
      dplyr::rename(Geneid = GeneID)

    sig_deg <- deg_df %>% filter(pProb >= prob_cutoff, abs(logFC) >= lfc_cutoff)

    # 保存完整结果
    write_csv(deg_df, file.path(contrast_dir, "full_results.csv"))

    write_csv(sig_deg, file.path(contrast_dir, "significant_genes.csv"))

    # 生成NOISeq特有的MA图
    png(file.path(contrast_dir, "noiseq_ma_plot.png"), width=8, height=6, units="in", res=300)
    DE.plot(noiseq_results, q = prob_cutoff, graphic = "MD", pch.sel = 19, col.sel = "red")
    dev.off()

    pdf(file.path(contrast_dir, "noiseq_ma_plot.pdf"), width=8, height=6)
    DE.plot(noiseq_results, q = prob_cutoff, graphic = "MD", pch.sel = 19, col.sel = "red")
    dev.off()

  })
}

# 主流程
tryCatch({
  # 读取数据
  count_data <- read_csv(opt$counts) %>%
    column_to_rownames("Geneid")
  meta_data <- read_csv(opt$metadata) %>%
    mutate(
      DownGroup = as.character(DownGroup),
      SampleID = as.character(SampleID)
    )

  # 样本验证
  if(!all(meta_data$SampleID %in% colnames(count_data))) {
    missing <- setdiff(meta_data$SampleID, colnames(count_data))
    stop(paste("缺失样本:", paste(missing, collapse=", ")))
  }

  # 执行NOISeq分析
  analyze_priority_groups(
    count_data = count_data,
    meta_data = meta_data,
    output_dir = opt$output,
    gene_types = strsplit(opt$gene_types, ",")[[1]],
    prob_cutoff = opt$prob_cutoff,
    lfc_cutoff = opt$lfc_cutoff
  )

  message(paste("NOISeq分析完成！结果保存至:", opt$output))
  message(paste("使用概率阈值:", opt$prob_cutoff))
  message(paste("使用log2FC阈值:", opt$lfc_cutoff))

}, error = function(e) {
  message(paste("分析失败:", e$message))
  quit(status = 1)
})