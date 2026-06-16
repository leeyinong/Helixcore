#!/usr/bin/env Rscript
suppressMessages(library(optparse))
library(ggplot2)

exit_code <- 0

tryCatch({
    withCallingHandlers({
    # 解析命令行参数
    option_list <- list(
      make_option(c("--sp.name"), type="character", help="Sample ID"),
      make_option(c("--bam.file"), type="character", help="BAM文件路径"),
      make_option(c("--bam.log"), type="character", help="STAR日志路径"),
      make_option(c("--file.unmap"), type="character", help="Unmapped.out.mate1"),
      make_option(c("--count.file"), type="character", help="counts.txt"),
      make_option(c("--out.dir"), type="character", help="输出目录"),
      make_option(c("--paired"), type="logical", help="是否双端测序"),
      make_option(c("--species"), type="character", help="物种信息"),
    #   make_option(c("--bed.rRNA"), type="character", help="rRNA BED文件"),
      make_option(c("--bed.anno"), type="character", help="注释BED文件")
    )
    args <- parse_args(OptionParser(option_list=option_list))

    # 参数直接映射到原变量名
    sp.name    <- args$sp.name
    bam.file   <- args$bam.file
    bam.log    <- args$bam.log
    file.unmap <- args$file.unmap
    count.file <- args$count.file
    out.dir    <- args$out.dir
    paired     <- args$paired
    # bed.rRNA   <- args$bed.rRNA
    bed.anno   <- args$bed.anno
    species    <- args$species

    is_paired <- paired == TRUE
    setwd(out.dir)
#         if(species == "human"){
#           bed.rRNA  <- "/home/liyinong/dbms/references/GRCh38/GRCh38_rRNA.bed"
#           bed.anno  <- "/home/liyinong/dbms/references/GRCh38/GRCh38.bed"
#           gene.mt <- c("ENSG00000198695" ,"ENSG00000198712" ,"ENSG00000198727" ,"ENSG00000198763" ,"ENSG00000198786" ,
#                        "ENSG00000198804" ,"ENSG00000198840" ,"ENSG00000198886" ,"ENSG00000198888" ,"ENSG00000198899",
#                        "ENSG00000198938" ,"ENSG00000212907" ,"ENSG00000228253")
#         }else if(species == "mus"){
#           bed.rRNA  <- "/home/liyinong/dbms/references/GRCm38/mm10_rRNA.bed"
#           bed.anno  <- "/home/liyinong/dbms/references/GRCm38/GRCm38.bed"
#           gene.mt <- c("ENSMUSG00000064341","ENSMUSG00000064345","ENSMUSG00000064351","ENSMUSG00000064354","ENSMUSG00000064356",
#                        "ENSMUSG00000064357","ENSMUSG00000064358","ENSMUSG00000064360","ENSMUSG00000065947","ENSMUSG00000064363",
#                        "ENSMUSG00000064367","ENSMUSG00000064368","ENSMUSG00000064370")
#         }else{
#           stop("The input species does not exist, please check it")
#         }


    safe_system <- function(cmd) {
      modified_cmd <- paste("setsid", cmd)
      status <- system(modified_cmd, wait = TRUE)
      if (status != 0) {
        stop(paste("Command failed:", modified_cmd, "status:", status))
      }
    }

# library(biomaRt)
# mart <- useMart("ensembl", dataset = "mmusculus_gene_ensembl")
# mt_genes <- getBM(attributes = c("ensembl_gene_id", "chromosome_name", "gene_biotype"),
#                   filters = "chromosome_name", values = "MT", mart = mart)
# # 筛选蛋白质编码基因、tRNA、rRNA
# mt_genes <- mt_genes[mt_genes$gene_biotype %in% c("protein_coding", "tRNA", "rRNA"), ]
# print(mt_genes$ensembl_gene_id)


##### get star mapping information from STAR  Log.final.out file
# getSTARMappedInfo <- function(fns){
#   sapply(fns,function(fn){
#     #    log_file <- "/home/nqs/work/00_Osteoclasts/rawdata/Nature2022/Raw264.7_G9_notreat/STAR/SRR18966793Log.final.out"
#     if(file.exists(fn)){
#       log_data <- readLines(fn)
#       dat <- strsplit(log_data,"\\|")
#       num_input <- as.integer(dat[[6]][2])
#       u_mapped  <- as.integer(dat[[9]][2])
#       m_mapped  <- as.integer(dat[[24]][2])
#       many_mapped <- as.integer(dat[[26]][2])
#       short_unmapped <- as.integer(dat[[31]][2])
#       other_unmapped <- as.integer(dat[[33]][2])
#       uniquely_mapped_percent <- as.integer(dat[[10]][2])
#       multimapped_percent <- as.integer(dat[[25]][2])
#       v = c(reads_input = num_input, reads_umapped=u_mapped,reads_mmapped=m_mapped )
#     }else{
#       v = c(reads_input = -1, reads_umapped=-1,reads_mmapped=-1)
#     }
#     v
#   })
# }

getSTARMappedInfo <- function(fns) {
  sapply(fns, function(fn) {
    if (file.exists(fn)) {
      # 读取日志文件并分割字段
      log_data <- readLines(fn)
      dat <- strsplit(log_data, "\\|")

      # 定义数据清洗函数
      clean_numeric <- function(x) {
        # 移除所有非数字字符（逗号、百分号、空格等）
        cleaned <- gsub("[^0-9.]", "", x)
        # 转换为数值类型
        if (cleaned == "") return(NA_real_)
        as.numeric(cleaned)
      }

      tryCatch({
        num_input        <- clean_numeric(dat[[6]][2])
        u_mapped         <- clean_numeric(dat[[9]][2])
        m_mapped         <- clean_numeric(dat[[24]][2])
        many_mapped      <- clean_numeric(dat[[26]][2])
        unmapped_many_mismatches   <- clean_numeric(dat[[30]][2])
        unmapped_too_short   <- clean_numeric(dat[[32]][2])
        unmapped_other   <- clean_numeric(dat[[34]][2])
        uniquely_mapped_percent <- clean_numeric(dat[[10]][2])
        multimapped_percent     <- clean_numeric(dat[[25]][2])

        # 构建结果向量
        c(
          reads_input = num_input,
          reads_umapped = u_mapped,
          reads_mmapped = m_mapped,
          many_mapped = many_mapped,
          unmapped_many_mismatches = unmapped_many_mismatches,
          unmapped_too_short = unmapped_too_short,
          unique_percent = uniquely_mapped_percent,
          multi_percent = multimapped_percent,
          unmapped_other = unmapped_other
        )
      }, error = function(e) {
        warning(paste("Error processing", fn, ":", e$message))
        rep(NA_real_, 8)  # 返回8个NA值
      })

    } else {
      warning(paste("File not found:", fn))
      c(
        reads_input = NA,
        reads_umapped = NA,
        reads_mmapped = NA,
        many_mapped = NA,
        short_unmapped = NA,
        other_unmapped = NA,
        unique_percent = NA,
        multi_percent = NA
      )
    }
  })
}

out_log <- T
message(paste0("\n[", Sys.time(), "] R脚本启动 - 样本:", sp.name))

    out <- file.path(out.dir,sp.name)
    if(!dir.exists(out)) dir.create(out)
    out_tmp <- paste0(out,"tmp")
    if(!dir.exists(out_tmp)) dir.create(out_tmp)

        # 定义日志文件路径
    log_file <- file.path(out.dir, paste0(sp.name, "_postqc.log"))
    log_con <- file(log_file, open = "wt")

    # 捕获所有输出
    sink(log_con, type = "output")
    sink(log_con, type = "message")
    message("当前用户: ", system("whoami", intern = TRUE))
    message("实际权限: ", system("id -u", intern = TRUE))
  message(paste0("\n[", Sys.time(), "] Processing sample: ", sp.name))
   # ========== 主要分析流程 ==========

  #
  # 1. rRNA分析
  # 2. 插入片段分析
  # 3. reads分布分析
  # 4. 剪切位点分析
  # 5. 过表达序列分析
  # 6. 线粒体基因分析等
  #

    #rRNA占比
#     message("================rRNA占比=================================")
#     fn_rRNA <- file.path(out_tmp,"rRNA_info.txt")
#     cmd <- paste0("split_bam.py",
#                   " -i ", bam.file,
#                   " -r ", bed.rRNA,
#                   " -o ", file.path(out_tmp,"rRNA"),
#                   " > ",fn_rRNA)
#     if(out_log) cat("\n\n\n",cmd)
#     safe_system(cmd)
#
#     res   <- readLines(fn_rRNA)
#     res   <- strsplit(res,":")
#     ratio.rRNA <- as.integer(res[[2]][2]) / as.integer(res[[1]][2])


    #inner_distance
if(is_paired){
    message("================inner_distance分析=============================")
    fn  <- file.path(out_tmp,"inner_distance.txt")
    cmd <- paste0("inner_distance.py",
                  " -i ", bam.file,
                  " -r ", bed.anno,
                  " -o ",file.path(out_tmp,"tmp"))
    if(out_log) cat("\n\n\n",cmd)
    system(cmd)
    res <- read.delim(file.path(out_tmp,"tmp.inner_distance_freq.txt"),header = F)
    df  <-  data.frame( distance = (res[,1] + res[,2])/2, freq = res[,3])
    write.csv(df,file=file.path(out,"inner_distance.csv"),row.names = F)

    df1 <- data.frame(x = rep(df$distance,times=df$freq))

    p <- ggplot(df1,aes(x=x))+
      geom_density(color = "darkblue", fill = "lightblue") + theme_classic()+
      xlab("Inner distance (bp)") + ylab("Density")
    ggsave(file.path(out,"inner_distance.pdf"),plot=p, units = "in",width=8,height=6)
} else {
  message("单端测序数据，跳过inner_distance分析。")
}


    #插入片段长度分布分析
    cmd <- paste0("insertion_profile.py",
                  " -i ", bam.file,
                  " -s ", ifelse(paired,"PE" , "SE"),
                  " -o ", file.path(out_tmp,"tmp"))
    if(out_log) cat("\n\n\n",cmd)
    safe_system(cmd)
    res <- readLines(file.path(out_tmp,"tmp.insertion_profile.r"))

    if(paired){
      eval(parse(text=res[2]))  # read_pos
      eval(parse(text=res[3]))  # r1_insert_count
      eval(parse(text=res[4]))  # r1_noninsert_count

      df1 <- data.frame(read= 1,
                        pos   = read_pos,
                        insert_count = r1_insert_count,
                        insert= r1_insert_count*100/(r1_insert_count + r1_noninsert_count))
      df <- df1
      p <- ggplot(df,aes(x=pos,y=insert)) +
        geom_line(linewidth=0.5) + theme_classic()+
        xlab("Position of read (read 1)") + ylab("Insertion (%)")
      ggsave(file.path(out,"insertion_profile_read1.pdf"),plot=p, units = "in",width=8,height=6)

      eval(parse(text=res[8]))  # read_pos
      eval(parse(text=res[9]))  # r1_insert_count
      eval(parse(text=res[10]))  # r1_noninsert_count
      df2 <- data.frame(read= 2,
                        pos   = read_pos,
                        insert_count = r2_insert_count,
                        insert= r2_insert_count*100/(r2_insert_count + r2_noninsert_count))
      df <- df2
      p <- ggplot(df,aes(x=pos,y=insert)) +
        geom_line(linewidth=0.5) + theme_classic()+
        xlab("Position of read (read 2)") + ylab("Insertion (%)")
      ggsave(file.path(out,"insertion_profile_read2.pdf"),plot=p, units = "in",width=8,height=6)

      df <- rbind(df1,df2)
      colnames(df) <- c("Read","Position","Insert_count","Insert_ratio(%)")
      write.csv(df,file=file.path(out,"insertion_profile.csv"),row.names = F)
    }else{
      eval(parse(text=res[2]))  # read_pos
      eval(parse(text=res[3]))  # insert_count
      eval(parse(text=res[4]))  # noninsert_count

      df <- data.frame(pos   = read_pos,
                        insert_count = insert_count,
                        insert= insert_count*100/(insert_count + noninsert_count))
      p <- ggplot(df,aes(x=pos,y=insert)) +
        geom_line(linewidth=0.5) + theme_classic()+
        xlab("Position of read") + ylab("Insertion (%)")
      ggsave(file.path(out,"insertion_profile.pdf"),plot=p, units = "in",width=8,height=6)
      colnames(df) <- c("Position","Insert_count","Insert_ratio(%)")
      write.csv(df,file=file.path(out,"insertion_profile.csv"),row.names = F)
    }


    #测序reads基因组分布分析
    message("================测序reads基因组分布分析=============================")
    fn  <- file.path(out_tmp,"read_distribution.txt")
    cmd <- paste0("read_distribution.py",
                  " -i ", bam.file,
                  " -r ", bed.anno,
                  " > ",fn)
    if(out_log) cat("\n\n\n",cmd)
    safe_system(cmd)
    res <- readLines(fn)
    # 提取Total Tags值 (文本的第二行)
    total_tags_line <- res[2]
    total_tags <- as.numeric(gsub("[^0-9]", "", total_tags_line))  # 提取数字部分
    # 处理数据行
    res <- gsub("\\s+", ",", res[5:(length(res)-1)])
    df <- as.data.frame(do.call(rbind, strsplit(res, ",")))
    colnames(df) <- df[1,]
    df <- df[-1,]
    # 计算Other的Tag_count
    # 需要减去的组
    groups_to_subtract <- c("CDS_Exons", "5'UTR_Exons", "3'UTR_Exons", "Introns", "TSS_up_10kb", "TES_down_10kb")
    # 计算这些组的Tag_count总和
    sum_to_subtract <- 0
    for (group in groups_to_subtract) {
      if (group %in% df$Group) {
        sum_to_subtract <- sum_to_subtract + as.numeric(df$Tag_count[df$Group == group])
      }
    }
    # 计算Other的Tag_count
    other_tag_count <- total_tags - sum_to_subtract
    # 添加Other行（确保总列数一致）
    other_row <- data.frame(
      Group = "Other_intergenic",
      Total_bases = "0",
      Tag_count = as.character(other_tag_count),
      Tags.Kb = "0"
    )
    # 合并到主数据框
    colnames(other_row) <- colnames(df)
    df <- rbind(df, other_row)
    fn <- file.path(out,"read_distribution.csv")
    write.csv(df,file = fn,row.names = F)
    df <- read.csv(fn)
    df$bases_ratio <- df$Total_bases / sum(df$Total_bases) *100
    df$tag_ratio <- df$Tag_count / sum(df$Tag_count) *100
    df$sample <- sp.name
    df$Group <- factor(df$Group, levels = rev(df$Group))


    p <- ggplot(df, aes(x=sample, y = bases_ratio, fill = Group)) +
      geom_bar(stat = "identity", position = "stack") +
      coord_flip() +
      guides(fill = guide_legend(reverse = TRUE)) +
      theme_minimal() +
      theme(legend.position = "top") +
      labs(x="", y = "Ratio (%)")
    ggsave(file.path(out,"read_distribution_base.pdf"),plot=p, units = "in",width=8,height=2)

    p <- ggplot(df, aes(x=sample, y = tag_ratio, fill = Group)) +
      geom_bar(stat = "identity", position = "stack") +
      coord_flip() +
      guides(fill = guide_legend(reverse = TRUE)) +
      theme_minimal() +
      theme(legend.position = "top") +
      labs(x="", y = "Ratio (%)")
    ggsave(file.path(out,"read_distribution_tag.pdf"),plot=p, units = "in",width=8,height=2)

    #剪切位点分析
    fn  <- file.path(out_tmp,"splice_info.txt")
    cmd <- paste0("junction_annotation.py",
                  " -i ", bam.file,
                  " -r ", bed.anno,
                  " -o ", file.path(out_tmp,"tmp"),
                  " &> ",fn)
    if(out_log) cat("\n\n\n",cmd)
    safe_system(cmd)
    res <- readLines(fn)
    idx <- grep("===",res)
    res <- res[(idx[1]+1):(idx[2]-1)]
    res <- res[res!=""]
    df  <- as.data.frame(do.call(rbind, strsplit(res, ":")))
    colnames(df) <- c("Group","Number")

    fn <- file.path(out,"splice_info.csv")
    write.csv(df,file = fn,row.names = F)
    df0 <- read.csv(fn)
    df <- df0[c(2,4,3),]
    df$ratio <- df$Number / sum(df$Number) * 100
    df$sample <- sp.name
    df$Group <- factor(df$Group, levels = rev(df$Group))

    p <- ggplot(df, aes(x=sample, y = ratio, fill = Group)) +
      geom_bar(stat = "identity", position = "stack") +
      coord_flip() +
      guides(fill = guide_legend(reverse = TRUE)) +
      theme_minimal() +
      theme(legend.position = "top") +
      labs(x="", y = "Ratio (%)")
    ggsave(file.path(out,"splice_event.pdf"),plot=p, units = "in",width=8,height=2)


    df <- df0[c(7,9,8),]
    df$ratio <- df$Number / sum(df$Number) * 100
    df$sample <- sp.name
    df$Group <- factor(df$Group, levels = rev(df$Group))

    p <- ggplot(df, aes(x=sample, y = ratio, fill = Group)) +
      geom_bar(stat = "identity", position = "stack") +
      coord_flip() +
      guides(fill = guide_legend(reverse = TRUE)) +
      theme_minimal() +
      theme(legend.position = "top") +
      labs(x="", y = "Ratio (%)")
    ggsave(file.path(out,"splice_junction.pdf"),plot=p, units = "in",width=8,height=2)
    file.copy(paste0(out,".junction.xls"),paste0(out,"/splice.xls"))



    ### Overrepresented_sequences
  message("\n================Overrepresented_sequences=============================")

    cmd <- paste0("fastqc ",
                  " -f fastq",
                  " -o ",out_tmp,
                  "  ", file.unmap)
    if(out_log) cat("\n\n\n",cmd)
    safe_system(cmd)
    message("\n================unzip=============================")
    zip_file <- file.path(
    out_tmp,
    paste0(basename(file.unmap), "_fastqc.zip")
    )
#    zip_file <- file.path(out_tmp, paste0(basename(file.unmap), "_fastqc.zip"))
    message(paste("\n=========zip_file==========", zip_file))
    if (!file.exists(zip_file)) stop("ZIP文件不存在: ", zip_file)
    unzip_dir <- file.path(out_tmp)
    unzip(zip_file, exdir = unzip_dir, overwrite = TRUE)
    fn <- file.path(unzip_dir, paste0(basename(file.unmap),"_fastqc"), "fastqc_data.txt")

    message("FastQC数据文件路径: ", fn)
#     cmd <-  paste0("unzip ", file.path(out_tmp,paste0(basename(file.unmap),"_fastqc.zip")))

#     if(out_log) cat("\n\n\n",cmd)
#     safe_system(cmd)
#    fn  <-  paste0(basename(file.unmap),"_fastqc/fastqc_data.txt")
    res <- readLines(fn)
    idx1 <- grep(">>Overrepresented sequences",res)
    idx2 <- grep(">>Adapter Content",res)

    res <- res[(idx1+1):(idx2-2)]
    res <- gsub("\t",",",res)
    writeLines(res,con=paste0(out,"/unmaping_overrepresented_sequences.csv"))

    message("\n================gene=============================")
    # gene
    mapping.info <- getSTARMappedInfo(bam.log)
    dat      <- read.table(count.file, sep="\t", skip = 1,header = T)
    total_counts <- sum(dat[,9])
    dat_gene <- dat[dat$gene_type=="protein_coding",]
    v        <- dat_gene[,9]
    ratio.mtRNA <- sum(dat[dat$gene_type=="Mt_tRNA" |dat$gene_type=="Mt_rRNA" ,9]) / sum(dat[,9])
    mtRNA <- sum(dat[dat$gene_type=="Mt_tRNA" |dat$gene_type=="Mt_rRNA" ,9])
    ratio.rRNA <- sum(dat[dat$gene_type=="rRNA",9]) / sum(dat[,9])
    rRNA <- sum(dat[dat$gene_type=="rRNA",9])
    protein_coding_percent <- sum(dat[dat$gene_type=="protein_coding",9]) / sum(dat[,9])
    df       <- data.frame(
      reads_input    = mapping.info[1],
      reads_umapped  = mapping.info[2],
      reads_mmapped  = mapping.info[3],
      mapped_percent = mapping.info[7]+mapping.info[8],
      rRNA_percent   = ratio.rRNA,
      mtRNA_percent  = ratio.mtRNA,
      protein_coding = sum(v),
      genes_ge1      = sum(v>=1),
      genes_ge2      = sum(v>=2),
      genes_ge3      = sum(v>=3),
      genes_ge4      = sum(v>=4),
      genes_ge5      = sum(v>=5),
      genes_ge10     = sum(v>=10),
      unique_percent = mapping.info[7],
      multi_percent  = mapping.info[8],
      Mismatches_unmapped_percent = mapping.info[5],
      short_umapped_percent = mapping.info[6],
      other_umapped_percent = mapping.info[9],
      total_counts  = total_counts,
      protein_coding_percent = protein_coding_percent,
      rRNA = rRNA,
      mtRNA = mtRNA,
      other = 1-ratio.rRNA-ratio.mtRNA-protein_coding_percent
    )
    write.csv(df, file=file.path(out,"mapping_info.csv"),row.names = F)


# Remove tmp file
message("================Remove tmp file=============================")
# cmd <- paste0("rm -rf ",out_tmp)
# if(out_log) cat("\n\n\n",cmd)
# safe_system(cmd)
cmd <- paste0("rm -rf ",basename(file.unmap),"_fastqc")
if(out_log) cat("\n\n\n",cmd)
safe_system(cmd)

    }, error = function(e) {
        # 局部错误处理
        message("[局部错误] ", e$message)
        exit_code <<- 1  # 修改全局状态码
        invokeRestart("abort")  # 终止当前执行流
    })

}, error = function(e) {
    # 全局错误处理
    message("[全局错误] ", e$message)
    exit_code <<- 1
}, finally = {
    # 资源清理
    if(exists("log_con")) {
        sink(type = "message")
        sink(type = "output")
        close(log_con)
    }
    # 删除临时目录
#     if(exists("out_tmp") && dir.exists(out_tmp)) {
#         unlink(out_tmp, recursive = TRUE)
#     }
})
# #-------------------------------------------------------------
#
# #RNA完整性分析
# cmd <- paste0("tin.py",
#               " -i ", bam.file,
#               " -r ", bed.anno)
# safe_system(cmd)
#
# #基因覆盖均匀性分析
#
# cmd <- paste0("geneBody_coverage.py",
#               " -i ", bam.file,
#               " -r ", bed.anno,
#               " -o ",out)
# safe_system(cmd)

# tryCatch({
#   # 构建目标路径：上级目录的/download
#   target_dir <- file.path(out.dir, "../download")
#   target_dir <- normalizePath(target_dir, mustWork = FALSE)
#
#   # 创建目标目录
#   if (!dir.exists(target_dir)) {
#     message(paste("创建目标目录:", target_dir))
#     dir.create(target_dir, recursive = TRUE, mode = "0755")
#   }
#
#   # 定义源路径和目标路径
#   source_path <- out
#   dest_path <- file.path(target_dir, basename(out))
#
#   # 执行拷贝操作
#   message(paste("开始拷贝目录:", source_path, "->", dest_path))
#
#   # 如果目标已存在则先删除
#   if (dir.exists(dest_path)) {
#     message("目标目录已存在，执行覆盖")
#     unlink(dest_path, recursive = TRUE)
#     Sys.sleep(2)
#   }
#
#   # 执行拷贝
#   copy_result <- file.copy(source_path, target_dir, recursive = TRUE, copy.mode = TRUE)
#
#   if (copy_result) {
#     message(paste("成功拷贝到:", dest_path))
#   } else {
#     stop("目录拷贝失败")
#   }
#
# }, error = function(e) {
#   message(paste("拷贝操作失败:", e$message))
#   exit_code <<- 1
# })
#   # 显式返回成功
#  message(paste0("\n[", Sys.time(), "] Successfully completed processing"))
#
# }, error = function(e) {
#   message(paste("Error:", e$message))
#   exit_code <<- 1
# })

quit(status = exit_code)