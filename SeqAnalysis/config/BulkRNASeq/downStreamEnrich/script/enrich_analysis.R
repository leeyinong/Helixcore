#!/usr/bin/env Rscript
suppressPackageStartupMessages({
  library(clusterProfiler)
  library(org.Mm.eg.db)
  library(org.Hs.eg.db)       # 人类数据库，小鼠用 org.Hs.eg.db
  library(readr)
  library(ggplot2)
  library(optparse)
  library(GOplot)
  library(dplyr)
  library(tidyr)
  library(forcats)
  library(ggforce)
  library(stringr)
  library(pheatmap)
  library(reshape2)
  library(tibble)
  library(KEGG.db)
  library(aPEAR)
  library(htmlwidgets)
  library(ggplotify)
  library(heatmaply)
  library(htmltools)
  library(dendextend)
})

option_list <- list(
  make_option(c("-c", "--counts"), type = "character", help = "Counts矩阵文件路径"),
  make_option(c("-m", "--metadata"), type = "character", help = "样本元数据文件路径"),
  make_option(c("-o", "--output"), type = "character", default = "results",
              help = "输出目录路径"),
  make_option(c("-d", "--deseq2_path"), type = "character", default = "results",
              help = "deseq2目录路径"),
  make_option(c("-s", "--species"), type = "character", default = "mus",
              help = "物种缩写（human/mus）"),
  make_option(c("-p", "--padj_cutoff"), type = "double", default = 0.05,
              help = "显著性阈值"),
  make_option(c("-l", "--lfc_cutoff"), type = "double", default = 1,
              help = "差异倍数阈值(log2)"),
  make_option(c("-v", "--pvalueCutoff"), type = "double", default = 0.05,
              help = "p阈值"),
  make_option(c("-q", "--qvalueCutoff"), type = "double", default = 0.05,
              help = "q阈值")
)

opt <- parse_args(OptionParser(option_list = option_list))

# 根据物种选择数据库
SelectOrgDb <- function(species) {
  if (species == "human") {
    return(org.Hs.eg.db)
  } else if (species == "mus") {
    return(org.Mm.eg.db)
  } else {
    stop("不支持的物种类型，请使用human(人类)或mus(小鼠)")
  }
}

SelectOrganism <- function(species) {
  if (species == "human") {
    return("hsa")
  } else if (species == "mus") {
    return("mmu")
  } else {
    stop("不支持的物种类型，请使用human(人类)或mus(小鼠)")
  }
}

# 清理矩阵函数
CleanMatrix <- function(mat) {
  invalid_rows <- apply(mat, 1, function(row) any(is.na(row) | is.nan(row) | is.infinite(row)))
  zero_sd_rows <- apply(mat, 1, function(row) sd(row) < 1e-10)
  clean_mat <- mat[!(invalid_rows | zero_sd_rows), ]
  return(clean_mat)
}

# 保存图表函数
SavePlot <- function(plot, filename, output_dir, width = 8, height = 6, dpi = 300) {
  vis_dir <- file.path(output_dir, "visualization_results")
  if (!dir.exists(vis_dir)) dir.create(vis_dir, recursive = TRUE)

  # PDF格式
  ggsave(
    filename = file.path(vis_dir, paste0(filename, ".pdf")),
    plot = plot,
    width = width,
    height = height,
    device = cairo_pdf
  )

  # PNG格式
  ggsave(
    filename = file.path(vis_dir, paste0(filename, ".png")),
    plot = plot,
    width = width,
    height = height,
    dpi = dpi,
    bg = "white"
  )
}

# 主分析函数
RunEnrichmentAnalysis <- function(sig_genes_file, full_genes_file,
                                  counts_file, metadata_file,
                                  output_dir, org_db, organism, species) {
  # 1. 读取数据
  metadata <- read.csv(metadata_file, header = TRUE)
  metadata <- metadata %>%
    mutate(SampleID = as.character(SampleID))

  significant_genes <- read_csv(sig_genes_file)
  full_genes <- read_csv(full_genes_file)
  if (nrow(significant_genes) <= 2) {
    message("significant_genes差异基因数小于2个，不做后续操作")
  } else {
  # 2. 准备基因数据
  PrepareGeneData <- function(df) {
    df$ENSEMBLID <- sub("\\..*", "", df$Geneid)
    df$ID <- df$gene_name
    df$logFC <- df$log2FoldChange
    return(df)
  }

  significant_genes <- PrepareGeneData(significant_genes)
  full_genes <- PrepareGeneData(full_genes)

  # 3. 基因ID转换
  ConvertIds <- function(df, org_db) {
    entrez_ids <- bitr(
      df$ENSEMBLID,
      fromType = "ENSEMBL",
      toType = "ENTREZID",
      OrgDb = org_db
    )
    return(entrez_ids)
  }

  entrez_ids <- ConvertIds(significant_genes, org_db)
  full_entrez_ids <- ConvertIds(full_genes, org_db)

    # 5. ORA GO富集分析
    gene <- entrez_ids$ENTREZID

    ego_ALL <- enrichGO(
      gene = gene,
      OrgDb = org_db,
      keyType = "ENTREZID",
      ont = "ALL",
      pAdjustMethod = "BH",
      minGSSize = 1,
      pvalueCutoff = opt$pvalueCutoff,
      qvalueCutoff = opt$qvalueCutoff,
      readable = TRUE
    )

    if (is.null(ego_ALL) || nrow(ego_ALL) == 0) {
      warning("ORA GO 分析无显著结果，跳过绘图")
    } else {
      ego_df <- as.data.frame(ego_ALL)
      ego_df$category <- ego_df$ONTOLOGY
      ego_df$term <- ego_df$Description
      ego_df$adj_pval <- ego_df$p.adjust
      ego_df$genes <- gsub("/", ", ", ego_df$geneID)

      write.csv(ego_df, file = file.path(output_dir, "1_ego_df.csv"), row.names = TRUE)
      circ <- circle_dat(terms = ego_df, genes = significant_genes)

      # GO点图
      df <- circ %>%
        dplyr::select(category, term, adj_pval, zscore) %>%
        distinct() %>%
        filter(!is.na(zscore)) %>%
        group_by(category) %>%
        arrange(adj_pval) %>%
        slice_head(n = 10)
        max_abs <- max(abs(df$zscore), na.rm = TRUE) * 1.1
      write.csv(df, file = file.path(output_dir, "2_ego_df_ggplot.csv"), row.names = TRUE)
      tryCatch({
        p <- ggplot(df) +
          geom_vline(xintercept = c(0), size = 0.5, color = "black") +
          ggforce::geom_link(
            aes(x = 0, xend = zscore, y = term, yend = term,
                alpha = stat(index), size = after_stat(index), color = zscore),
            n = 200, show.legend = FALSE
          ) +
          geom_point(
            aes(x = zscore, y = fct_reorder(term, adj_pval, .desc = TRUE), color = zscore),
            fill = "white", size = 6, shape = 21
          ) +
          scale_color_gradient2(
            low = 'dodgerblue1',
            mid = 'white',
            high = 'firebrick1',
            midpoint = 0,
            limits = c(-max_abs, max_abs),
            breaks = c(min(df$zscore), max(df$zscore)),
            labels = c('suppressed', 'activated')
          ) +
          facet_wrap(
            ~category, scales = "free_y", ncol = 1, strip.position = "right"
          ) +
          xlim(-max_abs, max_abs) +
          scale_y_discrete(
            labels = function(x) {
              sapply(x, function(y) {
                if (is.na(y)) return(y)
                max_chars <- 50
                if (nchar(y) > max_chars) {
                  paste0(substr(y, 1, max_chars), "...")
                } else {
                  y
                }
              })
            }
          ) +
          theme_bw() +
          theme(
            legend.position = "top",
            axis.text.y = element_text(size = 10, color = "black"),
            legend.box.spacing = unit(0, "pt"),
            legend.margin = margin(0, 0, 0, 0)
          ) +
          guides(
            colour = guide_colourbar(
              barwidth = 26.5, label.position = "top",
              title.position = "top", title.hjust = 0.5
            )
          ) +
          xlab("") + ylab("go term")

        go_dot_plot <- p + geom_text(
          aes(x = zscore, y = fct_reorder(term, adj_pval, .desc = TRUE),
              label = paste0("padj=", formatC(adj_pval, format = "e", digits = 3))),
          size = 4, color = "grey20", hjust = 0.5, nudge_x = 0.05
        )

        SavePlot(go_dot_plot, "GO_dot_plot", output_dir, width = 12, height = 9)
      }, error = function(e) {
        message("GO可视化失败，跳过并继续执行。错误信息：\n", e$message)
      })
    }

    # 6. ORA KEGG富集分析
    kegg <- enrichKEGG(
      gene = gene,
      keyType = 'kegg',
      organism = organism,
      pAdjustMethod = 'fdr',
      pvalueCutoff = opt$pvalueCutoff,
      qvalueCutoff = opt$qvalueCutoff,
      use_internal_data = T
    )

    if (is.null(kegg) || nrow(kegg) == 0) {
      warning("ORA KEGG 分析无显著结果，跳过绘图")
    } else {
      all_path <- as.data.frame(KEGG.db::KEGGPATHID2NAME)
      kegg@result$Description <- all_path$path_name[match(kegg@result$ID, all_path$path_id)]

      tryCatch({
        kegg_network <- enrichmentNetwork(
          kegg@result,
          colorBy = "p.adjust",
          nodeSize = "Count",
          clustMethod = "markov",
          repelLabels = TRUE,
          fontSize = 4,
          colorType = "pval",
          minClusterSize = 5
        )

        ggsave(file.path(output_dir, "visualization_results", "kegg_network.png"),
               plot = kegg_network, width = 10, height = 8, dpi = 300)
        ggsave(file.path(output_dir, "visualization_results", "kegg_network.pdf"),
               plot = kegg_network, width = 10, height = 8)
      }, error = function(e) {
        message("KEGG网络可视化失败，跳过并继续执行。错误信息：\n", e$message)
      })

      kegg_df <- setReadable(kegg, OrgDb = org_db, keyType = "ENTREZID")
      kegg_df <- as.data.frame(kegg_df)
      write.csv(kegg_df, file = file.path(output_dir, "3_kegg_df.csv"), row.names = TRUE)

      # KEGG点图
      kegg_circ <- data.frame(
        ID = kegg_df$ID,
        category = kegg_df$category,
        term = kegg_df$Description,
        adj_pval = kegg_df$p.adjust,
        genes = gsub("/", ", ", kegg_df$geneID),
        count = sapply(strsplit(kegg_df$geneID, "/"), length)
      )

      kegg_circ_res <- circle_dat(terms = kegg_circ, genes = significant_genes)

      df_kegg <- kegg_circ_res %>%
        dplyr::select(category, term, adj_pval, zscore) %>%
        distinct() %>%
        filter(!is.na(zscore)) %>%
        group_by(category) %>%
        arrange(adj_pval) %>%
        slice_head(n = 10)

      df_kegg$term_short <- str_remove(df_kegg$term, " - .*")
      max_abs <- max(abs(df_kegg$zscore), na.rm = TRUE) * 1.1
      write.csv(df_kegg, file = file.path(output_dir, "4_kegg_df_ggplot.csv"), row.names = TRUE)

    df_kegg$category_short <- sapply(strsplit(df_kegg$category, " "), function(x) {
      paste(toupper(substring(x, 1, 1)), collapse = "")
    })
    category_mapping <- unique(df_kegg[, c("category", "category_short")])
    mapping_label <- paste(category_mapping$category_short, category_mapping$category, sep = ": ", collapse = "\n")

      tryCatch({
        p_kegg <- ggplot(df_kegg) +
          geom_vline(xintercept = c(0), size = 0.5, color = "black") +
          ggforce::geom_link(
            aes(x = 0, xend = zscore, y = term_short, yend = term_short,
                alpha = stat(index), size = after_stat(index), color = zscore),
            n = 200, show.legend = FALSE
          ) +
          geom_point(
            aes(x = zscore, y = fct_reorder(term_short, adj_pval, .desc = TRUE), color = zscore),
            fill = "white", size = 6, shape = 21
          ) +
          scale_color_gradient2(
            low = 'dodgerblue1',
            mid = 'white',
            high = 'firebrick1',
            midpoint = 0,
            limits = c(-max_abs, max_abs),
            breaks = c(min(df_kegg$zscore), max(df_kegg$zscore)),
            labels = c('suppressed', 'activated')
          )+
          facet_grid(
            rows = vars(category_short),
            scales = "free_y",
            space = "free_y"
          ) +
          xlim(-max_abs, max_abs) +
          theme_bw() +
          theme(
            legend.position = "top",
            axis.text.y = element_text(size = 10, color = "black"),
            legend.box.spacing = unit(0, "pt"),
            legend.margin = margin(0, 0, 0, 0)
          ) +
          labs(caption = str_wrap(mapping_label, width = 100)) +
          guides(
            colour = guide_colourbar(
              barwidth = 26.5, label.position = "top",
              title.position = "top", title.hjust = 0.5
            )
          ) +
          xlab("") + ylab("KEGG Description")

        kegg_dot_plot <- p_kegg + geom_text(
          aes(x = zscore, y = fct_reorder(term_short, adj_pval, .desc = TRUE),
              label = paste0("padj=", formatC(adj_pval, format = "e", digits = 3))),
          size = 4, color = "grey20", hjust = 0.5, nudge_x = 0.05
        )

        SavePlot(kegg_dot_plot, "KEGG_dot_plot", output_dir, width = 12, height = 9)
      }, error = function(e) {
        message("KEGG可视化失败，跳过并继续执行。错误信息：\n", e$message)
      })
    }

    # 7. GSEA GO富集分析
    gene_list <- full_genes$log2FoldChange
    names(gene_list) <- full_genes$ENSEMBLID
    matched_indices <- match(names(gene_list), full_entrez_ids$ENSEMBL)
    gene_entrez <- full_entrez_ids$ENTREZID[matched_indices]
    names(gene_list)[!is.na(gene_entrez)] <- gene_entrez[!is.na(gene_entrez)]
    gene_list <- gene_list[!is.na(names(gene_list)) & !grepl("^ENSMUSG", names(gene_list))]
    gene_list <- gene_list[!duplicated(names(gene_list))]
    gene_list <- sort(gene_list, decreasing = TRUE)

    gsea_go <- gseGO(
      geneList = gene_list,
      OrgDb = org_db,
      ont = "ALL",
      keyType = "ENTREZID",
      pAdjustMethod = "BH",
      pvalueCutoff = opt$pvalueCutoff
    )

    if (is.null(gsea_go) || (is(gsea_go, "gseaResult") && nrow(gsea_go) == 0)) {
      warning("GSEA GO 分析无显著结果，跳过绘图")
    } else {
      # 进一步检查结果是否真的有效
      gsea_go_df <- as.data.frame(gsea_go)
      if (nrow(gsea_go_df) == 0 || all(is.na(gsea_go_df$NES))) {
        warning("GSEA GO 结果数据框为空或NES全为NA，跳过绘图")
      } else {
        # 只有有有效结果时才进行绘图
        if (nrow(gsea_go) <= 3) {
          tryCatch({
            gsea_go_plot <- dotplot(gsea_go, showCategory = 10, split = ".sign") +
              facet_grid(.~.sign)
            SavePlot(gsea_go_plot, "GSEA_GO_plot", output_dir, width = 12, height = 9)
          }, error = function(e) {
            message("GSEA GO简易点图绘制失败: ", e$message)
          })
        } else {
          # 您原有的多结果处理代码（保持不动）
          gsea_go_df <- as.data.frame(gsea_go)
          gsea_go_df <- gsea_go_df %>%
            mutate(
              core_count = str_count(core_enrichment, "/") + 1,
              GeneRatio = core_count / setSize
            )

          write.csv(gsea_go_df, file = file.path(output_dir, "5_gsea_go_df.csv"), row.names = TRUE)

        # GSEA GO点图
        gsea_go_df_top <- gsea_go_df %>%
          group_by(ONTOLOGY) %>%
          arrange(p.adjust) %>%
          slice_head(n = 10) %>%
          ungroup()

        tryCatch({
          gsea_go_x_min <- min(gsea_go_df_top$NES, na.rm = TRUE) - 0.1
          gsea_go_x_max <- max(gsea_go_df_top$NES, na.rm = TRUE) + 0.1
          gsea_go_p <- ggplot(gsea_go_df_top) +
            geom_vline(xintercept = c(0), size = 0.5, color = "black") +
            ggforce::geom_link(
              aes(x = 0, xend = NES, y = Description, yend = Description,
                  alpha = stat(index), size = after_stat(index), color = NES),
              n = 200, show.legend = FALSE
            ) +
            geom_point(
              aes(x = NES, y = fct_reorder(Description, p.adjust, .desc = TRUE), color = NES),
              fill = "white", size = 6, shape = 21
            ) +
            scale_color_gradientn(
              colors = c('dodgerblue1', 'white', 'firebrick1'),
              breaks = c(min(gsea_go_df_top$NES), max(gsea_go_df_top$NES)),
              labels = c('suppressed', 'activated')
            ) +
            coord_cartesian(xlim = c(gsea_go_x_min, gsea_go_x_max)) +
            facet_wrap(
              ~ONTOLOGY, scales = "free_y", ncol = 1, strip.position = "right"
            ) +
            theme_bw() +
            theme(
              legend.position = "top",
              axis.text.y = element_text(size = 10, color = "black"),
              legend.box.spacing = unit(0, "pt"),
              legend.margin = margin(0, 0, 0, 0)
            ) +
            guides(
              colour = guide_colourbar(
                barwidth = 26.5, label.position = "top",
                title.position = "top", title.hjust = 0.5
              )
            ) +
            xlab("") + ylab("GO Description")

          gsea_go_plot <- gsea_go_p + geom_text(
            aes(x = NES, y = fct_reorder(Description, p.adjust, .desc = TRUE),
                label = paste0("padj=", formatC(adj_pval, format = "e", digits = 10))),
            size = 4, color = "grey20", hjust = 0.5, nudge_x = 0.05
          )

          SavePlot(gsea_go_plot, "GSEA_GO_plot", output_dir, width = 12, height = 9)
        }, error = function(e) {
          message("GSEA_GO可视化失败，跳过并继续执行。错误信息：\n", e$message)
        })
      }
    }
    }

    # 8. GSEA KEGG富集分析
    gsea_kegg <- gseKEGG(
      geneList = gene_list,
      organism = organism,
      pvalueCutoff = opt$pvalueCutoff,
      use_internal_data = T,
      pAdjustMethod = "BH"
    )

# 添加空结果检查
if (is.null(gsea_kegg) || (is(gsea_kegg, "gseaResult") && nrow(gsea_kegg) == 0)) {
      warning("GSEA KEGG 分析无显著结果，跳过绘图")
    } else {
      if (nrow(gsea_kegg) <= 3) {
        gsea_kegg_plot <- dotplot(
          gsea_kegg,
          showCategory = 10,
          split = ".sign") + facet_grid(.~.sign)
      } else {
        all_path <- as.data.frame(KEGG.db::KEGGPATHID2NAME)
        gsea_kegg@result$Description <- all_path$path_name[match(gsea_kegg@result$ID, all_path$path_id)]

        gsea_kegg_df <- as.data.frame(gsea_kegg)
        gsea_kegg_df <- gsea_kegg_df %>%
          mutate(
            core_count = str_count(core_enrichment, "/") + 1,
            GeneRatio = core_count / setSize
          )

        write.csv(gsea_kegg_df, file = file.path(output_dir, "6_gsea_kegg_df.csv"), row.names = TRUE)

        # GSEA KEGG点图
        gsea_kegg_df$Description_short <- str_trunc(gsea_kegg_df$Description, width = 35, side = "right", ellipsis = "...")
        tryCatch({
          gsea_kegg_p <- ggplot(gsea_kegg_df) +
            geom_vline(xintercept = c(0), size = 0.5, color = "black") +
            ggforce::geom_link(
              aes(x = 0, xend = NES, y = Description_short, yend = Description_short,
                  alpha = stat(index), size = after_stat(index), color = NES),
              n = 200, show.legend = FALSE
            ) +
            geom_point(
              aes(x = NES, y = fct_reorder(Description_short, p.adjust, .desc = TRUE), color = NES),
              fill = "white", size = 6, shape = 21
            ) +
            scale_color_gradientn(
              colors = c('dodgerblue1', 'white', 'firebrick1'),
              breaks = c(min(gsea_kegg_df$NES), max(gsea_kegg_df$NES)),
              labels = c('suppressed', 'activated')
            ) +
            coord_cartesian(xlim = c(gsea_go_x_min, gsea_go_x_max)) +
            theme_bw() +
            theme(
              legend.position = "top",
              axis.text.y = element_text(size = 10, color = "black"),
              legend.box.spacing = unit(0, "pt"),
              legend.margin = margin(0, 0, 0, 0)
            ) +
            guides(
              colour = guide_colourbar(
                barwidth = 26.5, label.position = "top",
                title.position = "top", title.hjust = 0.5
              )
            ) +
            xlab("") + ylab("KEGG Description")

          gsea_kegg_plot <- gsea_kegg_p + geom_text(
            aes(x = NES, y = fct_reorder(Description_short, p.adjust, .desc = TRUE),
                label = paste0("padj=", formatC(adj_pval, format = "e", digits = 10))),
            size = 4, color = "grey20", hjust = 0.5, nudge_x = 0.05
          )

          SavePlot(gsea_kegg_plot, "GSEA_KEGG_plot", output_dir, width = 12, height = 9)
        }, error = function(e) {
          message("GSEA_KEGG可视化失败，跳过并继续执行。错误信息：\n", e$message)
        })
      }

      tryCatch({
        kegg_gsea_network <- enrichmentNetwork(gsea_kegg@result, drawEllipses = TRUE, fontSize = 2.5)

        ggsave(file.path(output_dir, "visualization_results", "kegg_gsea_network.png"),
               plot = kegg_gsea_network, width = 10, height = 8, dpi = 300)
        ggsave(file.path(output_dir, "visualization_results", "kegg_gsea_network.pdf"),
               plot = kegg_gsea_network, width = 10, height = 8)
      }, error = function(e) {
        message("GSEA_KEGG网络图可视化失败，跳过并继续执行。错误信息：\n", e$message)
      })
    }
  }

  message("富集分析完成，结果保存至:", output_dir, "\n")
}

# 主执行逻辑
Main <- function(opt) {
  # 创建输出目录
  if (!dir.exists(opt$output)) {
    dir.create(opt$output, recursive = TRUE)
  }

  # 选择OrgDb
  org_db <- SelectOrgDb(opt$species)
  organism <- SelectOrganism(opt$species)

  # 遍历DESeq2结果目录
  deseq2_folders <- list.dirs(opt$deseq2_path, full.names = TRUE, recursive = FALSE)

  all_sig_genes <- data.frame()

  for (folder in deseq2_folders) {
    # 获取文件夹名称
    folder_name <- basename(folder)
    message("处理文件夹:", folder_name, "\n")

    # 创建对应的输出子目录
    output_subdir <- file.path(opt$output, folder_name)
    if (!dir.exists(output_subdir)) {
      dir.create(output_subdir, recursive = TRUE)
    }

    # 检查必需文件
    sig_genes_file <- file.path(folder, "significant_genes.csv")
    full_genes_file <- file.path(folder, "full_results.csv")


    if (!file.exists(sig_genes_file) || !file.exists(full_genes_file)) {
      message("文件夹", folder, "缺少必需文件，跳过\n")
      next
    }
    # ===== 读取并检查差异基因文件是否为空 =====
    current_sig <- tryCatch({
      read.csv(sig_genes_file, stringsAsFactors = FALSE)
    }, error = function(e) {
      message("读取文件失败: ", sig_genes_file, " 错误: ", e$message)
      return(data.frame()) # 返回空数据框
    })

    # 检查数据框是否为空[9](@ref)
    if (nrow(current_sig) == 0) {
      message("文件夹", folder, "中的差异基因文件为空，跳过\n")
      next
    }
    current_sig$Comparison <- folder_name
    all_sig_genes <- tryCatch({
      if (nrow(all_sig_genes) == 0) {
        # 如果all_sig_genes为空，直接赋值
        current_sig
      } else {
        # 如果all_sig_genes不为空，使用rbind
        rbind(all_sig_genes, current_sig)
      }
    }, error = function(e) {
      message("合并数据失败: ", e$message)
      all_sig_genes # 返回原数据框
    })

    # 复制文件到输出目录
    file.copy(sig_genes_file, output_subdir)
    file.copy(full_genes_file, output_subdir)

    # 运行富集分析
    RunEnrichmentAnalysis(
      sig_genes_file = file.path(output_subdir, "significant_genes.csv"),
      full_genes_file = file.path(output_subdir, "full_results.csv"),
      counts_file = opt$counts,
      metadata_file = opt$metadata,
      output_dir = output_subdir,
      org_db = org_db,
      organism = organism,
      species = opt$species
    )
  }

  if (nrow(all_sig_genes) > 3) {
    summary_file <- file.path(opt$output, "3_combined_significant_genes.csv")
    write.csv(all_sig_genes, summary_file, row.names = FALSE)
    message("\n所有差异基因已汇总至:", summary_file, "\n")
    message("共合并", length(deseq2_folders), "个比较组的", nrow(all_sig_genes), "个差异基因\n")

    metadata <- read.csv(opt$metadata, header = TRUE)
    metadata <- metadata %>%
      mutate(SampleID = as.character(SampleID))

    unique_deg_ids <- unique(all_sig_genes$Geneid)
    # 准备表达矩阵
    expr_matrix <- read.csv(opt$counts, header = TRUE, check.names = FALSE)
    rownames(expr_matrix) <- expr_matrix$Geneid

    count_data_deg <- expr_matrix[rownames(expr_matrix) %in% unique_deg_ids, ]

    columns_to_keep <- c("Geneid", "gene_name", "gene_type")
    info_columns <- expr_matrix[rownames(expr_matrix) %in% unique_deg_ids, columns_to_keep, drop = FALSE]

    count_data_deg <- count_data_deg[, -1]
    count_data_deg <- count_data_deg[, !colnames(count_data_deg) %in% c("gene_name", "gene_type"), drop = FALSE]
    # 添加基因名称（如果存在）
    if ("gene_name" %in% colnames(all_sig_genes)) {
      gene_names <- all_sig_genes$gene_name[match(rownames(count_data_deg), all_sig_genes$Geneid)]
      rownames(count_data_deg) <- paste0(rownames(count_data_deg), "|", gene_names)
    }

    # 样本聚类
    sample_clustering_heatmap_path <- file.path(opt$output, "6_sample_clustering_heatmap.html")
    count_data_deg_log <- count_data_deg %>%
      mutate(
        across(everything(), ~ log2(.x + 1))
      )
    count_data_deg_log_info <- cbind(info_columns, count_data_deg_log)
    write.csv(count_data_deg_log_info,file = file.path(opt$output, "5_sample_clustering_heatmap.csv"),row.names = FALSE)
     kk<-  pheatmap(
       count_data_deg_log,
         scale = "row",
         cluster_rows = TRUE,
         cluster_cols = TRUE,
         show_rownames = FALSE,
         show_colnames = TRUE,
         filename = file.path(opt$output, "6_sample_clustering_heatmap.png"),
         width = 9,
         height = 6,
         color = colorRampPalette(c("#000099", "white", "#990000"))(100)
       )
       row_clust <- kk$tree_row
       col_clust <- kk$tree_col

       scale_row <- function(x) {
         row_means <- rowMeans(x, na.rm = TRUE)
         row_sds <- apply(x, 1, sd, na.rm = TRUE)
         row_sds[row_sds == 0] <- 1
         (x - row_means) / row_sds
       }
       row_dend <- as.dendrogram(row_clust)
       col_dend <- as.dendrogram(col_clust)
       row_dend <- set(row_dend, "branches_lwd", 0.3)
       col_dend <- set(col_dend, "branches_lwd", 0.3)
       # 缩放并排序数据
       scaled_data <- scale_row(count_data_deg_log)
       scaled_data_save <- cbind(info_columns, scaled_data)
       write.csv(scaled_data_save,file = file.path(opt$output, "6_sample_clustering_heatmap.csv"),row.names = FALSE)
       color_palette <- colorRampPalette(c("#000099", "white", "#990000"))(100)
       # 绘制heatmaply
       heatmaply(
         scaled_data,
         scale = "none",
         Rowv = row_dend,
         Colv = col_dend,
         plot_method = "plotly",
         colors = color_palette,
         margins = c(50, 50, 100, 100),
         file = sample_clustering_heatmap_path,
         showticklabels = c(TRUE, FALSE)
       )

    # 组别聚类
    metadata$SampleName_DownGroup <- paste0(metadata$SampleName, "(", metadata$DownGroup, ")")

    count_with_group_deg <- as.data.frame(t(count_data_deg)) %>%
      mutate(SampleID = as.character(rownames(.))) %>%
      inner_join(metadata[, c("SampleName_DownGroup", "DownGroup")], by = c("SampleID" = "SampleName_DownGroup"))

    group_mean_deg <- count_with_group_deg %>%
      group_by(DownGroup) %>%
      summarise(across(where(is.numeric), mean)) %>%
      column_to_rownames("DownGroup")
    group_mean_deg_save <- t(group_mean_deg)
    group_mean_deg_save <- cbind(info_columns, group_mean_deg_save)
    write.csv(group_mean_deg_save, file = file.path(opt$output, "4_group_correlation_heatmap.csv"), row.names = FALSE)
    cor_group_mean_deg <- cor(t(group_mean_deg), method = "spearman")
    group_correlation_heatmap_path <- file.path(opt$output, "4_group_correlation_heatmap.html")
    # heatmaply(
    #   cor_group_mean_deg,
    #   colors = color_palette,
    #   plot_method = "plotly",
    #   width = "100%",
    #   height = "60vh",
    #   margins = c(50, 50, 100, 100),
    #   file = group_correlation_heatmap_path
    # )
    heatmaply(
      cor_group_mean_deg,
      colors = color_palette,
      plot_method = "plotly",
      width = "100%",
      height = "60vh",
      margins = c(50, 50, 100, 100),
      file = group_correlation_heatmap_path
    )
  } else {
    message("\n未找到有效的差异基因文件\n")
  }

}

# 执行主函数
Main(opt)