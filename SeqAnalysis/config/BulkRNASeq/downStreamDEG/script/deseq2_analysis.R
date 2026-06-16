# deseq2_analysis.R
#!/usr/bin/env Rscript
suppressPackageStartupMessages({
  library(optparse)
  library(DESeq2)
  library(tidyverse)
  library(ggrepel)
  library(pheatmap)
  library(ggplot2)
  library(dplyr)
  library(heatmaply)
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
                                    padj_cutoff,
                                    lfc_cutoff ) {
  # 添加Replicate信息
  meta_clean <- meta_data %>%
    group_by(DownGroup) %>%
    mutate(Replicate = row_number()) %>%
    ungroup() %>%
    select(SampleID, group = DownGroup, Replicate)

  # 验证分组信息
  if (n_distinct(meta_clean$group) < 2) stop("至少需要两个分组进行比较")

  # 获取所有分组并排序
  groups <- sort(unique(meta_clean$group))

  # 生成所有两两比较
  comparisons <- combn(groups, 2, simplify = FALSE)

  # 基因类型筛选
  filtered_counts <- count_data %>%
    filter(gene_type %in% strsplit(gene_types, ",")[[1]])

  all_groups <- unique(meta_clean$group)
  control_group <- all_groups[1]
  treat_groups <- sort(all_groups[-1])

  colData <- data.frame(
    row.names = meta_clean$SampleID,
    condition = factor(
      meta_clean$group,
      levels = c(control_group, treat_groups)  # 动态设置水平顺序
    ),
    Replicate = meta_clean$Replicate
  )

  countData <- filtered_counts[, meta_clean$SampleID]

  # 构建DESeq2对象
  dds <- DESeqDataSetFromMatrix(
    countData = filtered_counts[, meta_clean$SampleID],
    colData = colData,
    design = ~ condition
  )

  levels(dds$condition)

  keep <- rowSums(counts(dds)) >= 10
  dds <- dds[keep,]
  # 运行差异分析
  dds <- DESeq(dds)


  name_mapping <- setNames(
    paste0(meta_data$SampleName, "(", meta_data$DownGroup, ")"),
    meta_data$SampleID
  )
  normalized_counts <- counts(dds, normalized = TRUE) %>%
    as.data.frame() %>%
    rownames_to_column("Geneid") %>%
    left_join(
      count_data %>% rownames_to_column("Geneid") %>% select(Geneid, gene_name, gene_type),
      by = "Geneid"
    ) %>%
    # 处理缺失的gene_name（用Geneid补全）
    mutate(gene_name = ifelse(is.na(gene_name), Geneid, gene_name)) %>%
    # 创建唯一标识（处理重复的gene_name）
    mutate(gene_name = make.unique(gene_name))%>%
    select(Geneid, gene_name, gene_type, everything())
  #         mutate(display_name = make.unique(paste0(gene_name, "_", Geneid)))

  #重命名样本列名，格式为SampleName(DownGroup)
  normalized_counts <- normalized_counts %>%
  rename_with(
    .fn = ~ ifelse(.x %in% names(name_mapping), name_mapping[.x], .x),
    .cols = everything()
  )
  #将样本按分组展示
    fixed_cols <- c("Geneid", "gene_name", "gene_type")
    all_cols <- names(normalized_counts)
    sample_cols <- setdiff(all_cols, fixed_cols)
    downgroups <- str_extract(sample_cols, "(?<=\\()[^)]*(?=\\)[^)]*$)")
    temp_df <- data.frame(
      col_name = sample_cols,
      downgroup = downgroups,
      index = seq_along(sample_cols)
    )
    temp_df_sorted <- temp_df[order(temp_df$downgroup, temp_df$index), ]
    sorted_sample_cols <- temp_df_sorted$col_name
    normalized_counts_sorted <- normalized_counts %>%
      select(all_of(fixed_cols), all_of(sorted_sample_cols))

  write_csv(normalized_counts_sorted, file.path(output_dir, "normalized_rle_counts.csv"))


    pdf(file.path(output_dir, "Dispersion.pdf"), width=8, height=6)
    plotDispEsts(dds, main="Dispersion plot")
    dev.off()

    png(file.path(output_dir, "Dispersion.png"), width=8, height=6, units="in", res=300)
    plotDispEsts(dds, main="Dispersion plot")
    dev.off()

  vsd <- vst(dds, blind = FALSE)
  pca <- plotPCA(vsd, intgroup = c("condition", "Replicate"), returnData = TRUE)
  pca$Replicate <- as.factor(pca$Replicate)
  pca_plot <- ggplot(pca,aes(PC1,PC2,colour=Replicate,shape=condition)) +
    geom_point(size=3) +
    theme_bw() +
    theme(legend.key = element_blank()) +
    xlab(paste("PC1:",round(attr(pca,"percentVar")[1]*100),"%")) +
    ylab(paste("PC2:",round(attr(pca,"percentVar")[2]*100),"%"))

  ggsave(file.path(output_dir, "pca_plot.pdf"), pca_plot, width = 8, height = 6)
  ggsave(file.path(output_dir, "pca_plot.png"), pca_plot, width=8, height=6, dpi=300, bg="white")

  # 遍历比较
  walk(comparisons, function(pair) {
    contrast_name1 <- paste(pair[2], "vs", pair[1])
    contrast_name <- paste(pair[2], "vs", pair[1], "[control:", pair[1], "]")
    contrast_dir <- file.path(output_dir, contrast_name1)
    dir.create(contrast_dir, showWarnings = FALSE, recursive = TRUE)

    # 获取分析结果
    res <- results(dds,
                   contrast = c("condition", pair[2], pair[1])) %>%
      as.data.frame() %>%
      rownames_to_column("Geneid") %>%
      left_join(
        count_data %>% rownames_to_column("Geneid") %>% select(Geneid, gene_name, gene_type),
        by = "Geneid"
      )

    res <- res %>%
       select(Geneid, gene_name, gene_type, everything())
    # 保存结果文件
    write_csv(res, file.path(contrast_dir, "full_results.csv"))
    sig_genes <- res %>% filter(padj < padj_cutoff & abs(log2FoldChange) > lfc_cutoff)
    write_csv(sig_genes, file.path(contrast_dir, "significant_genes.csv"))


    # 生成火山图
#     volcano_plot <- ggplot(res, aes(x = log2FoldChange, y = -log10(padj))) +
#       geom_point(aes(color = ifelse(padj < padj_cutoff & abs(log2FoldChange) > lfc_cutoff, "sig", "ns")),
#                  alpha = 0.6, size = 1.5) +
#       geom_text_repel(
#         data = subset(res, padj < padj_cutoff & abs(log2FoldChange) > lfc_cutoff),
#         aes(label = gene_name),
#         size = 3,
#         max.overlaps = 20
#       ) +
#       geom_hline(yintercept = -log10(padj_cutoff), linetype = "dashed", color = "grey50") +
#       geom_vline(xintercept = c(-lfc_cutoff, lfc_cutoff), linetype = "dashed", color = "grey50") +
#       scale_color_manual(values = c(ns = "grey60", sig = "red")) +
#       labs(title = contrast_name) +
#       theme_bw()
#     ggsave(file.path(contrast_dir, "volcano.pdf"), volcano_plot, width = 8, height = 6)
#     ggsave(file.path(contrast_dir, "volcano.png"), volcano_plot, width=8, height=6, dpi=300, bg="white")


    res$set2 <- ifelse(
      abs(res$log2FoldChange) >= lfc_cutoff & res$padj <= padj_cutoff,
      "log2 FC & P",
      ifelse(
        abs(res$log2FoldChange) < lfc_cutoff & res$padj <= padj_cutoff,
        "P",
        ifelse(
          abs(res$log2FoldChange) >= lfc_cutoff & res$padj > padj_cutoff,
          "log2 FC",
          "NS"
        )
      )
    )
    res$set2 <- factor(res$set2, levels = c("log2 FC", "log2 FC & P", "NS", "P"))

    # 处理p值避免极端值（添加微小量防止log(0)）
    res$pvalue_t <- -log10(res$padj + 1e-50)
    res$pvalue_t <- ifelse(res$pvalue_t >= 15, 15, res$pvalue_t)  # 截断超高值

    #在设置横坐标时过滤掉padj为NA值的数据
    logFC_vals <- res$log2FoldChange[!is.na(res$padj)]
    max_abs_logFC <- max(abs(logFC_vals))
    x_axis_limit <- max_abs_logFC * 1.2

    # 绘制增强版火山图
    volcano_plot <- ggplot(res) +
      # 1. 散点图层（四分类着色）
      geom_point(
        aes(x = log2FoldChange, y = pvalue_t, colour = set2),
        size = 1.5, alpha = 0.6
      ) +
      # 2. 阈值线
      geom_vline(xintercept = c(-lfc_cutoff, lfc_cutoff),
                 linetype = "dashed", size = 0.4) +
      geom_hline(yintercept = -log10(padj_cutoff),
                 linetype = "dashed", size = 0.4) +
      # 3. 自定义颜色方案
      scale_colour_manual(
        values = c("#27754C", "#B84044", "#666666", "#2B717B"),
        labels = c(
          paste0("log2 FC (|FC|>", lfc_cutoff, ")"),
          paste0("Significant (P<", padj_cutoff, " & |FC|>", lfc_cutoff, ")"),
          "Not Significant",
          paste0("P-value only (P<", padj_cutoff, ")")
        )
      ) +
      # 4. 标签标记
      geom_text_repel(
        data = subset(res, padj < padj_cutoff & abs(log2FoldChange) > lfc_cutoff),
        aes(x = log2FoldChange, y = pvalue_t, label = gene_name),
        size = 3,
        max.overlaps = 20
      ) +
      # 5. 坐标轴标签
      labs(
        title = contrast_name,
        x = "log2(Fold Change)",
        y = "-log10(adjusted p-value)"
      ) +
      # 6. 主题美化
      theme_classic() +
      theme(
        legend.key.size = unit(0.5, "cm"),
        axis.title = element_text(size = 11),
        legend.title = element_blank(),
        legend.position = "bottom"
      ) +
      coord_cartesian(xlim = c(-x_axis_limit, x_axis_limit))

    # 保持原有的输出方式不变
    ggsave(file.path(contrast_dir, "volcano1.pdf"), volcano_plot, width = 8, height = 6)
    ggsave(file.path(contrast_dir, "volcano1.png"), volcano_plot, width=8, height=6, dpi=300, bg="white")


    # 生成热图
     if (nrow(sig_genes) > 3) {
        heatmap_normalized_counts <- normalized_counts_sorted%>%
            filter(Geneid %in% sig_genes$Geneid) %>%
            select(Geneid, gene_name, gene_type, everything())

        write_csv(heatmap_normalized_counts, file.path(contrast_dir, "heatmap_normalized_counts.csv"))

        heatmap_data <- heatmap_normalized_counts %>%
          select(-Geneid, -gene_type) %>%
          column_to_rownames("gene_name") %>%
          t() %>%
          scale()

        write.csv(heatmap_data, file.path(contrast_dir, "heatmap_normalized_counts_zscore.csv"),row.names = FALSE)
        # 计算数据范围，用于设置对称的颜色映射
        pheatmap_colors <- colorRampPalette(c("blue", "white", "red"))(100)
        data_range <- range(heatmap_data, na.rm = TRUE)
        max_abs <- max(abs(data_range))
        color_limits <- c(-max_abs, max_abs)
#        pdf(file.path(contrast_dir, "heatmap.pdf"), width = 10)
#         pheatmap(heatmap_data,
#                  main = paste("Group DEGs heatmap", contrast_name),
#                  show_colnames = FALSE)
#           dev.off()
#           png(file.path(contrast_dir, "heatmap.png"),
#               width    = plot_width,    # 动态宽度
#               height   = plot_height,   # 根据基因数量计算
#               units    = "in",          # 英寸单位
#               res      = 300,           # 高分辨率
#               bg       = "white")       # 白色背景
#           pheatmap(heatmap_data,
#                    main = paste("Group DEGs heatmap", contrast_name),
#                    show_rownames = TRUE)
#           dev.off()
         deg_group_heatmap_path <- file.path(contrast_dir, "group_deg_heatmap.html")
        heatmaply(
          heatmap_data,
          colors = pheatmap_colors,
          limits = color_limits,
          plot_method = "plotly",
          width = "100%",
          height = "60vh",
          showticklabels = c(FALSE, TRUE),
          margins = c(NA, NA, 30, 30),
          file = deg_group_heatmap_path,
          main = paste("Group DEGs Heatmap -", contrast_name)
        )
    }
  })
}

merge_all_degs_expression <- function(output_dir, normalized_counts_file = "normalized_rle_counts.csv") {

  # 1. 查找所有比较组目录
  comparison_dirs <- list.dirs(output_dir, recursive = FALSE, full.names = FALSE)
  comparison_dirs <- comparison_dirs[grepl("vs", comparison_dirs)]

  if (length(comparison_dirs) == 0) {
    message("未找到比较组目录")
    return(NULL)
  }

  # 2. 读取并合并所有差异基因
  all_degs <- data.frame()
  degs_list <- list()

  for (dir in comparison_dirs) {
    sig_genes_file <- file.path(output_dir, dir, "significant_genes.csv")
    message(paste("检查文件:", sig_genes_file))
    if (file.exists(sig_genes_file)) {
      tryCatch({
        sig_genes <- read_csv(sig_genes_file, show_col_types = FALSE)
        if (nrow(sig_genes) > 0) {
          # 添加比较组信息，确保列名一致性
          sig_genes$comparison <- dir
          all_degs <- bind_rows(all_degs, sig_genes)
          degs_list[[dir]] <- sig_genes$Geneid
          message(paste("  读取到", nrow(sig_genes), "个差异基因"))
        }
      }, error = function(e) {
        message(paste("  读取文件失败:", e$message))
      })
    } else {
      message(paste("  文件不存在:", sig_genes_file))
    }
  }

  if (nrow(all_degs) == 0) {
    message("所有比较组均未发现显著差异基因")
    return(NULL)
  }

  # 3. 去重并统计
  message("去重并统计")
  unique_degs <- all_degs %>%
    distinct(Geneid, .keep_all = TRUE) %>%
    select(Geneid, gene_name, gene_type)

  # 统计信息
  deg_stats <- all_degs %>%
    group_by(comparison) %>%
    summarise(
      n_degs = n(),
      n_up = sum(log2FoldChange > 0, na.rm = TRUE),
      n_down = sum(log2FoldChange < 0, na.rm = TRUE)
    )

  # 4. 读取标准化计数矩阵
  message("读取标准化计数矩阵")
  normalized_file <- file.path(output_dir, normalized_counts_file)
  if (!file.exists(normalized_file)) {
    message("标准化计数矩阵文件不存在: ", normalized_file)
    return(NULL)
  }

  normalized_counts <- read_csv(normalized_file, show_col_types = FALSE)

  # 6. 保存结果
  # 6.1 保存所有差异基因列表（包含比较组信息）
  #write_csv(all_degs, file.path(output_dir, "all_comparisons_degs.csv"))
  message(paste("开始将差异基因列表保存至:", output_dir))
  # 6.2 保存去重后的差异基因列表
  write.csv(unique_degs, file.path(output_dir, "unique_degs_list.csv"),row.names = FALSE)


  # 5. 提取差异基因的表达矩阵
  message("提取差异基因的表达矩阵")
  deg_expression <- normalized_counts %>%
    filter(Geneid %in% unique_degs$Geneid) %>%
    select(Geneid, gene_name, gene_type, everything())


  # 6.3 保存差异基因表达矩阵
  message(paste("开始将表达矩阵保存至:", output_dir))
  write.csv(deg_expression, file.path(output_dir, "merged_degs_expression.csv"),row.names = FALSE)
  message(paste("差异基因列表和表达矩阵保存至:", output_dir))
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

  merge_all_degs_expression(opt$output)

}, error = function(e) {
  message(paste("分析失败:", e$message))
  quit(status = 1)
})