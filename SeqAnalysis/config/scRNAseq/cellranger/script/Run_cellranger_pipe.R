#!/usr/bin/env Rscript

# 加载必要的R包
library(optparse)
library(openxlsx)

# ==================== 函数定义区域 ====================

#' 为单样本创建符号链接以适应cellranger的命名规范
#'
#' @param sample_id 样本ID
#' @param r1_path R1文件路径
#' @param r2_path R2文件路径（可选）
#' @param out_dir 输出目录，用于存放符号链接
#' @param format 文件格式，默认为'fastq.gz'
ln_SC_file_single_sample <- function(sample_id, r1_path, r2_path = NULL, out_dir, format = 'fastq.gz') {
  # 确保输出目录存在
  if (dir.exists(out_dir)) {
    cat("目录已存在，清理并重新创建...\n")
    unlink(out_dir, recursive = TRUE)
  }
  dir.create(out_dir, recursive = TRUE)

  # 检查输入文件是否存在
  if (!file.exists(r1_path)) {
    stop(paste("R1文件不存在:", r1_path))
  }

  cat('处理样本:', sample_id, '\n')
  cat('R1文件:', r1_path, '\n')
  if (!is.null(r2_path)) {
    if (!file.exists(r2_path)) {
      warning(paste("R2文件不存在:", r2_path))
    } else {
      cat('R2文件:', r2_path, '\n')
    }
  }

  # 创建R1文件的符号链接
  r1_link_name <- paste0(out_dir, '/SC_S1_L001_R1_001.', sub('.*?\\.', '', r1_path))
  cmd_r1 <- paste0('ln -s "', normalizePath(r1_path), '" "', r1_link_name, '"')
  cat("创建链接: ", cmd_r1, '\n')
  system(cmd_r1)

  # 如果有R2文件，创建R2文件的符号链接
  if (!is.null(r2_path) && file.exists(r2_path)) {
    r2_link_name <- paste0(out_dir, '/SC_S1_L001_R2_001.', sub('.*?\\.', '', r2_path))
    cmd_r2 <- paste0('ln -s "', normalizePath(r2_path), '" "', r2_link_name, '"')
    cat("创建链接: ", cmd_r2, '\n')
    system(cmd_r2)
  }

  # 验证创建的链接
  created_links <- list.files(out_dir, full.names = TRUE)
  cat('成功创建了', length(created_links), '个符号链接\n')
  cat('链接目录内容:\n')
  for (link in created_links) {
    target <- tryCatch(readlink(link), error = function(e) "N/A")
    cat(basename(link), '->', target, '\n')
  }

  return(out_dir)
}

#' 为多样本目录创建符号链接
#'
#' @param in_dir 输入目录，包含原始FastQ文件
#' @param out_dir 输出目录，用于存放符号链接
#' @param format 文件格式，默认为'fastq.gz'
ln_SC_file_multi_samples <- function(in_dir, out_dir, format = 'fastq.gz') {
  # 确保输出目录存在
  if (dir.exists(out_dir)) {
    cat("目录已存在，清理并重新创建...\n")
    unlink(out_dir, recursive = TRUE)
  }
  dir.create(out_dir, recursive = TRUE)

  # 获取所有FASTQ文件
  fns <- list.files(in_dir, full.names = TRUE, pattern = format)
  if (length(fns) == 0) {
    stop(paste("在目录", in_dir, "中未找到", format, "文件"))
  }

  cat('在', in_dir, '中找到', length(fns), '个文件\n')

  # 从文件名中提取样本ID
  get_sample_id <- function(filename) {
    basename <- basename(filename)
    sample_id <- sub("_(R1|R2)\\..*$", "", basename)
    return(sample_id)
  }

  # 按样本ID分组
  sample_ids <- sapply(fns, get_sample_id, USE.NAMES = FALSE)
  unique_samples <- unique(sample_ids)
  cat('找到', length(unique_samples), '个独特的样本\n')

  # 验证每个样本都有R1和R2文件
  for (sample in unique_samples) {
    r1_files <- fns[grepl(paste0(sample, "_R1\\..*$"), fns)]
    r2_files <- fns[grepl(paste0(sample, "_R2\\..*$"), fns)]

    if (length(r1_files) == 0 || length(r2_files) == 0) {
      warning(paste("样本", sample, "缺少R1或R2文件"))
    } else if (length(r1_files) > 1 || length(r2_files) > 1) {
      warning(paste("样本", sample, "有多个R1或R2文件"))
    }
  }

  # 为每个样本创建符号链接
  lane_counter <- 1
  for (sample in unique_samples) {
    r1_file <- fns[grepl(paste0("^", sample, "_R1\\..*$"), basename(fns))]
    r2_file <- fns[grepl(paste0("^", sample, "_R2\\..*$"), basename(fns))]

    if (length(r1_file) == 1 && length(r2_file) == 1) {
      # 创建R1文件的符号链接
      r1_link_name <- paste0(out_dir, '/SC_S1_L', sprintf("%03d", lane_counter), '_R1_001.', sub('.*?\\.', '', r1_file[1]))
      cmd_r1 <- paste0('ln -s "', r1_file[1], '" "', r1_link_name, '"')
      cat("创建链接: ", cmd_r1, '\n')
      system(cmd_r1)

      # 创建R2文件的符号链接
      r2_link_name <- paste0(out_dir, '/SC_S1_L', sprintf("%03d", lane_counter), '_R2_001.', sub('.*?\\.', '', r2_file[1]))
      cmd_r2 <- paste0('ln -s "', r2_file[1], '" "', r2_link_name, '"')
      cat("创建链接: ", cmd_r2, '\n')
      system(cmd_r2)

      lane_counter <- lane_counter + 1
    } else {
      warning(paste("样本", sample, "的R1/R2文件数量异常，跳过"))
    }
  }

  # 验证创建的链接
  created_links <- list.files(out_dir, full.names = TRUE)
  cat('成功创建了', length(created_links), '个符号链接\n')

  return(out_dir)
}

#' 运行cellranger分析的主函数
#'
#' @param mode 运行模式: 'single' (单样本) 或 'multi' (多样本)
#' @param sample_id 样本ID (单样本模式)
#' @param r1_path R1文件路径 (单样本模式)
#' @param r2_path R2文件路径 (单样本模式，可选)
#' @param in_dir 输入目录路径 (多样本模式)
#' @param out_dir 输出目录名称
#' @param type 分析类型: 'gene', 'TCR', 或 'BCR'
#' @param species 物种: 'mum' (小鼠) 或 'homo' (人)
#' @param format 文件格式，默认为'fastq.gz'
#' @param localcores 使用的CPU核心数
#' @param cellranger_path cellranger软件路径
#' @param reference 参考基因组路径
run_cellranger <- function(mode = 'single', sample_id = NULL, r1_path = NULL, r2_path = NULL,
                          in_dir = NULL, out_dir = NULL, type = 'gene', species = 'mum',
                          format = 'fastq.gz', localcores = 60,
                          cellranger_path = '/home/liyinong/dbms/cellranger-6.1.2/cellranger',
                          reference = NULL) {
  # 创建符号链接目录
  fq_dir <- file.path(dirname(out_dir), paste0(basename(out_dir), '_fq'))

  if (mode == 'single') {
    # 单样本模式
    if (is.null(sample_id) || is.null(r1_path)) {
      stop("单样本模式需要 sample_id 和 r1_path 参数")
    }
    fq_dir <- ln_SC_file_single_sample(sample_id, r1_path, r2_path, fq_dir, format = format)
  } else if (mode == 'multi') {
    # 多样本模式
    if (is.null(in_dir)) {
      stop("多样本模式需要 in_dir 参数")
    }
    fq_dir <- ln_SC_file_multi_samples(in_dir, fq_dir, format = format)
  } else {
    stop("无效的模式，必须是 'single' 或 'multi'")
  }

  # 如果没有提供参考基因组，使用默认值
  if (is.null(reference)) {
    if (type == 'gene') {
      # 基因表达分析
      if (species == 'mum') {
        reference <- '/home/liyinong/dbms/references/refdata-gex-GRCm39-2024-A'
      } else {
        reference <- '/home/liyinong/dbms/references/refdata-gex-GRCh38-2024-A'
      }
    } else {
      # TCR/BCR分析
      if (species == 'mum') {
        reference <- '/home/nqs/DATA/refdata/refdata-cellranger-vdj-GRCm38-alts-ensembl-5.0.0'
      } else {
        reference <- '/home/nqs/DATA/refdata/refdata-cellranger-vdj-GRCh38-alts-ensembl-5.0.0'
      }
    }
  }

  if (type == 'gene') {
    # 基因表达分析
    cmd <- paste0(cellranger_path, ' count',
                  ' --id=', basename(out_dir),
                  ' --fastqs=', fq_dir,
                  ' --sample=SC',
                  ' --transcriptome=', reference,
                  ' --localcores=', localcores)
  } else {
    # TCR/BCR分析
    if (type == 'TCR') {
      type_use = 'TR'
    } else if (type == 'BCR') {
      type_use = 'IG'
    }

    cmd <- paste0(cellranger_path, ' vdj',
                  ' --id=', basename(out_dir),
                  ' --fastqs=', fq_dir,
                  ' --sample=SC',
                  ' --chain=', type_use,
                  ' --reference=', reference,
                  ' --localcores=', localcores)
  }

  cat('运行命令:\n', cmd, '\n')
  system(cmd)
}

# ==================== 命令行参数解析 ====================

# 定义命令行选项
option_list <- list(
  make_option(c("--mode"), type = "character", default = "single",
              help = "运行模式: 'single' (单样本) 或 'multi' (多样本) [默认: %default]",
              metavar = "character"),

  # 单样本模式参数
  make_option(c("--sample_id"), type = "character", default = NULL,
              help = "样本ID (单样本模式)", metavar = "character"),
  make_option(c("--r1"), type = "character", default = NULL,
              help = "R1文件路径 (单样本模式)", metavar = "character"),
  make_option(c("--r2"), type = "character", default = NULL,
              help = "R2文件路径 (单样本模式，可选)", metavar = "character"),

  # 多样本模式参数
  make_option(c("-i", "--in_dir"), type = "character", default = NULL,
              help = "输入目录路径，包含原始FastQ文件 (多样本模式)", metavar = "character"),

  # 通用参数
  make_option(c("-o", "--out_dir"), type = "character", default = NULL,
              help = "输出目录名称，用于保存Cell Ranger结果 [必需]", metavar = "character"),
  make_option(c("-t", "--type"), type = "character", default = "gene",
              help = "分析类型: 'gene' (基因表达), 'TCR', 或 'BCR' [默认: %default]",
              metavar = "character"),
  make_option(c("-s", "--species"), type = "character", default = "mum",
              help = "物种: 'mum' (小鼠) 或 'homo' (人) [默认: %default]",
              metavar = "character"),
  make_option(c("-c", "--localcores"), type = "integer", default = 60,
              help = "使用的CPU核心数 [默认: %default]", metavar = "integer"),
  make_option(c("-f", "--format"), type = "character", default = "fastq.gz",
              help = "文件格式 [默认: %default]", metavar = "character"),
  make_option(c("--cellranger_path"), type = "character",
              default = '/home/liyinong/dbms/cellranger-6.1.2/cellranger',
              help = "cellranger软件路径 [默认: %default]",
              metavar = "character"),
  make_option(c("--reference"), type = "character", default = NULL,
              help = "参考基因组路径 [可选]", metavar = "character"),

  # Cell Ranger参数
  make_option(c("--expect_cells"), type = "integer", default = NULL,
              help = "预期细胞数", metavar = "integer"),
  make_option(c("--chemistry"), type = "character", default = NULL,
              help = "化学版本", metavar = "character"),
  make_option(c("--ncores"), type = "integer", default = NULL,
              help = "核心数", metavar = "integer"),
  make_option(c("--memgb"), type = "integer", default = NULL,
              help = "内存(GB)", metavar = "integer")
)

# 创建解析器并解析参数
opt_parser <- OptionParser(option_list = option_list,
                           usage = "用法: %prog [选项]",
                           description = "运行Cell Ranger分析的脚本，支持单样本和多样本模式。")
opt <- parse_args(opt_parser)

# ==================== 参数验证与主程序 ====================

# 检查必需参数是否提供
if (is.null(opt$out_dir)) {
  print_help(opt_parser)
  stop("必须提供输出目录（--out_dir）参数。", call. = FALSE)
}

# 根据模式验证参数
if (opt$mode == 'single') {
  if (is.null(opt$sample_id) || is.null(opt$r1)) {
    stop("单样本模式需要 --sample_id 和 --r1 参数。", call. = FALSE)
  }
} else if (opt$mode == 'multi') {
  if (is.null(opt$in_dir)) {
    stop("多样本模式需要 --in_dir 参数。", call. = FALSE)
  }
} else {
  stop("无效的模式，必须是 'single' 或 'multi'。", call. = FALSE)
}

# 验证参数取值有效性
valid_types <- c("gene", "TCR", "BCR")
if (!opt$type %in% valid_types) {
  stop("参数 --type 必须是以下值之一: ", paste(valid_types, collapse = ", "))
}

valid_species <- c("mum", "homo", "mm", "hs")
if (!opt$species %in% valid_species) {
  stop("参数 --species 必须是以下值之一: ", paste(valid_species, collapse = ", "))
}

# 检查输入文件/目录是否存在
if (opt$mode == 'single') {
  if (!file.exists(opt$r1)) {
    stop("指定的R1文件不存在: ", opt$r1)
  }
  if (!is.null(opt$r2) && !file.exists(opt$r2)) {
    stop("指定的R2文件不存在: ", opt$r2)
  }
} else if (opt$mode == 'multi') {
  if (!dir.exists(opt$in_dir)) {
    stop("指定的输入目录不存在: ", opt$in_dir)
  }
}

# 打印参数摘要
cat("开始运行Cell Ranger分析，参数如下:\n")
cat("模式:", opt$mode, "\n")
if (opt$mode == 'single') {
  cat("样本ID:", opt$sample_id, "\n")
  cat("R1文件:", opt$r1, "\n")
  if (!is.null(opt$r2)) cat("R2文件:", opt$r2, "\n")
} else {
  cat("输入目录:", opt$in_dir, "\n")
}
cat("输出目录:", opt$out_dir, "\n")
cat("分析类型:", opt$type, "\n")
cat("物种:", opt$species, "\n")
cat("CPU核心数:", opt$localcores, "\n")
cat("文件格式:", opt$format, "\n")
cat("开始时间:", format(Sys.time(), "%Y-%m-%d %H:%M:%S"), "\n")

# 准备传递给run_cellranger的参数
run_params <- list(
  mode = opt$mode,
  out_dir = opt$out_dir,
  type = opt$type,
  species = opt$species,
  format = opt$format,
  localcores = opt$localcores,
  cellranger_path = opt$cellranger_path,
  reference = opt$reference
)

# 根据模式添加不同的参数
if (opt$mode == 'single') {
  run_params$sample_id <- opt$sample_id
  run_params$r1_path <- opt$r1
  run_params$r2_path <- opt$r2
} else if (opt$mode == 'multi') {
  run_params$in_dir <- opt$in_dir
}

# 调用主函数
tryCatch({
  do.call(run_cellranger, run_params)
}, error = function(e) {
  stop("分析过程中出现错误: ", e$message)
})

cat("分析完成时间:", format(Sys.time(), "%Y-%m-%d %H:%M:%S"), "\n")
cat("结果保存在:", paste0(opt$out_dir, "/outs 目录中\n"))