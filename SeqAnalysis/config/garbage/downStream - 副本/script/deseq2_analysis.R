# deseq2_analysis.R
#!/usr/bin/env Rscript
suppressPackageStartupMessages({
  library(optparse)
  library(DESeq2)
  library(tidyverse)
  library(ggrepel)
  library(pheatmap)
  library(ggplot2)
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
             help="差异倍数阈值(log2)")
)

opt <- parse_args(OptionParser(option_list=option_list))

# 核心分析函数
analyze_priority_groups <- function(count_data, meta_data, output_dir, gene_types, padj_cutoff, lfc_cutoff ) {
  # 提取优先级信息
  meta_clean <- meta_data %>%
    mutate(
      priority = str_sub(DownGroup, 1, 1),
      group = str_sub(DownGroup, 2, -1)
    ) %>%
    select(SampleID, priority, group)

  # 验证分组信息
  if (n_distinct(meta_clean$group) < 2) stop("至少需要两个分组进行比较")

  # 验证优先级唯一性
  priority_check <- meta_clean %>%
    distinct(group, priority) %>%
    count(priority) %>%
    filter(n > 1)

  if (nrow(priority_check) > 0) {
    stop(paste("优先级冲突:", paste(priority_check$priority, collapse=", ")))
  }

  # 按优先级排序分组
  sorted_groups <- meta_clean %>%
    distinct(group, priority) %>%
    arrange(priority) %>%
    pull(group)

  # 生成所有两两比较
  comparisons <- combn(sorted_groups, 2, simplify = FALSE)

  # 基因类型筛选
  filtered_counts <- count_data %>%
    filter(gene_type %in% strsplit(gene_types, ",")[[1]])

  # 构建DESeq2对象
  dds <- DESeqDataSetFromMatrix(
    countData = filtered_counts[, meta_clean$SampleID],
    colData = meta_clean,
    design = ~ group
  )

  # 运行差异分析
  dds <- DESeq(dds)

  # 遍历比较
  walk(comparisons, function(pair) {
    contrast_name <- paste(pair[2], "vs", pair[1])
    contrast_dir <- file.path(output_dir, contrast_name)
    dir.create(contrast_dir, showWarnings = FALSE, recursive = TRUE)

    # 获取分析结果
    res <- results(dds,
                  contrast = c("group", pair[2], pair[1]),
                  alpha = padj_cutoff,
                  lfcThreshold = lfc_cutoff) %>%
      as.data.frame() %>%
      rownames_to_column("Geneid") %>%
      left_join(
        count_data %>% rownames_to_column("Geneid") %>% select(Geneid, gene_name, gene_type),
        by = "Geneid"
      )%>%
      rename(
        "Gene Symbol" = gene_name
      )

    # 保存结果文件
    write_csv(res, file.path(contrast_dir, "full_results.csv"))
    sig_genes <- res %>% filter(padj < padj_cutoff & abs(log2FoldChange) > lfc_cutoff)
    write_csv(sig_genes, file.path(contrast_dir, "significant_genes.csv"))


    # 生成火山图
    volcano_plot <- ggplot(res, aes(x = log2FoldChange, y = -log10(padj))) +
      geom_point(aes(color = ifelse(padj < padj_cutoff & abs(log2FoldChange) > lfc_cutoff, "sig", "ns")),
                 alpha = 0.6, size = 1.5) +
      geom_text_repel(
        data = subset(res, padj < padj_cutoff & abs(log2FoldChange) > lfc_cutoff),
        aes(label = gene_name),
        size = 3,
        max.overlaps = 20
      ) +
      geom_hline(yintercept = -log10(padj_cutoff), linetype = "dashed", color = "grey50") +
      geom_vline(xintercept = c(-lfc_cutoff, lfc_cutoff), linetype = "dashed", color = "grey50") +
      scale_color_manual(values = c(ns = "grey60", sig = "red")) +
      labs(title = contrast_name) +
      theme_bw()
    ggsave(file.path(contrast_dir, "volcano.pdf"), volcano_plot, width = 8, height = 6)
    ggsave(file.path(contrast_dir, "volcano.png"), volcano_plot, width=8, height=6, dpi=300, bg="white")

    # 生成热图
    if (nrow(sig_genes) > 1) {
      normalized_counts <- counts(dds, normalized = TRUE) %>%
        as.data.frame() %>%
        rownames_to_column("Geneid")
      write_csv(normalized_counts, file.path(contrast_dir, "normalized_counts.csv"))

      heatmap_data <- normalized_counts %>%
        filter(Geneid %in% head(sig_genes$Geneid, 50)) %>%
        column_to_rownames("Geneid") %>%
        t() %>%
        scale()
      n_genes <- min(50, nrow(sig_genes))
      plot_height <- 2 + 0.3 * n_genes
      plot_width <- 10
      pdf(file.path(contrast_dir, "heatmap.pdf"), width = 10)
      pheatmap(heatmap_data,
               main = paste("Top 50 DEGs -", contrast_name),
               show_rownames = TRUE)
      dev.off()
      png(file.path(contrast_dir, "heatmap.png"),
          width    = plot_width,    # 动态宽度
          height   = plot_height,   # 根据基因数量计算
          units    = "in",          # 英寸单位
          res      = 300,           # 高分辨率
          bg       = "white")       # 白色背景
      pheatmap(heatmap_data,
               main = paste("Top 50 DEGs -", contrast_name),
               show_rownames = TRUE)
      dev.off()
    }
#     ma_plot <- ggplot(res, aes(baseMean, log2FoldChange)) +
#       geom_point(aes(color=padj < ppadj_cutoff), alpha=0.6) +
#       scale_x_log10() +
#       geom_hline(yintercept=0, color="red") +
#       labs(title="MA Plot") +
#       theme_bw()
#     ggsave(file.path(contrast_dir, "MA_plot.pdf"), ma_plot, width=8)
#     ggsave(file.path(contrast_dir, "MA_plot.png"), ma_plot,
#            width=8, height=6, dpi=300)
#
#     vsd <- vst(dds, blind=FALSE)
#     pca_data <- plotPCA(vsd, intgroup="group", returnData=TRUE)
#     pca_plot <- ggplot(pca_data, aes(PC1, PC2, color=group)) +
#       geom_point(size=3) +
#       geom_text_repel(aes(label=name)) +
#       theme_bw()
#     ggsave(file.path(contrast_dir, "pca_plot.pdf"), pca_plot, width=8)
#     ggsave(file.path(contrast_dir, "pca_plot.png"), pca_plot,
#            width=8, height=6, dpi=300)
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

  # 执行分析
  analyze_priority_groups(
    count_data = count_data,
    meta_data = meta_data,
    output_dir = opt$output,
    gene_types = strsplit(opt$gene_types, ",")[[1]],
    padj_cutoff = opt$padj_cutoff,
    lfc_cutoff = opt$lfc_cutoff
  )

  message(paste("分析结果保存至:", opt$output))
}, error = function(e) {
  message(paste("分析失败:", e$message))
  quit(status = 1)
})