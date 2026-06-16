package com.ruoyi.project.analysis.analysisitems.service.impl;

import java.io.File;
import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.ruoyi.project.analysis.analysisitems.mapper.AnalysisItemsMapper;
import com.ruoyi.project.analysis.analysisitems.domain.AnalysisItems;
import com.ruoyi.project.analysis.analysisitems.service.IAnalysisItemsService;
import com.ruoyi.common.utils.text.Convert;
import com.ruoyi.framework.aspectj.lang.annotation.DataScope;

/**
 * 数据分析任务Service业务层处理
 * 
 * @author liyinong
 * @date 2024-08-25
 */
@Service
public class AnalysisItemsServiceImpl implements IAnalysisItemsService 
{
	// 设置分析结果根目录
    @Value("${ruoyi.seqresultroot}")
    private String ROOT_RESULT_DIR;
    
    @Autowired
    private AnalysisItemsMapper analysisItemsMapper;
    
    private static final String PROJECT_PREFIX = "DAP";
    private static final AtomicInteger dailyCounter = new AtomicInteger(1);
    private static volatile String currentDateStamp = "";
    private static final int FIXED_ID_LENGTH = 5;

    /**
     * 查询数据分析任务
     * 
     * @param analysisNo 数据分析任务主键
     * @return 数据分析任务
     */
    @Override
    public AnalysisItems selectAnalysisItemsByAnalysisNo(Long analysisNo)
    {
        return analysisItemsMapper.selectAnalysisItemsByAnalysisNo(analysisNo);
    }

    /**
     * 查询数据分析任务列表
     * 
     * @param analysisItems 数据分析任务
     * @return 数据分析任务
     */
    @Override
    @DataScope(deptAlias = "t", userAlias = "t")
    public List<AnalysisItems> selectAnalysisItemsList(AnalysisItems analysisItems)
    {
        return analysisItemsMapper.selectAnalysisItemsList(analysisItems);
    }

    /**
     * 新增数据分析任务
     * 
     * @param analysisItems 数据分析任务
     * @return 结果
     */
    @Override
    public int insertAnalysisItems(AnalysisItems analysisItems)
    {
        Date now = new Date();
        
        // 生成临时编号（不含ID部分）
        String tempProjectId = generateTempProjectId();
        analysisItems.setBack1(tempProjectId);
        analysisItems.setAnalysisDate(now);
        int result = analysisItemsMapper.insertAnalysisItems(analysisItems);
        if (result > 0) {
            // 生成最终编号（带自增ID）
            String finalProjectId = generateFinalProjectId(tempProjectId, analysisItems.getAnalysisNo());
            analysisItems.setBack1(finalProjectId); 
            // 只有当插入操作成功时（即result大于0），才调用创建目录的方法
            createDirectoriesForAnalysis(analysisItems);
            analysisItemsMapper.updateAnalysisItems(analysisItems);
        }
        return result;
    }

    /**
     * 修改数据分析任务
     * 
     * @param analysisItems 数据分析任务
     * @return 结果
     */
    @Override
    public int updateAnalysisItems(AnalysisItems analysisItems)
    {
        return analysisItemsMapper.updateAnalysisItems(analysisItems);
    }

    /**
     * 批量删除数据分析任务
     * 
     * @param analysisNos 需要删除的数据分析任务主键
     * @return 结果
     */
    @Override
    public int deleteAnalysisItemsByAnalysisNos(String analysisNos)
    {
        return analysisItemsMapper.deleteAnalysisItemsByAnalysisNos(Convert.toStrArray(analysisNos));
    }

    /**
     * 删除数据分析任务信息
     * 
     * @param analysisNo 数据分析任务主键
     * @return 结果
     */
    @Override
    public int deleteAnalysisItemsByAnalysisNo(Long analysisNo)
    {
        return analysisItemsMapper.deleteAnalysisItemsByAnalysisNo(analysisNo);
    }
    /**
     * 根据analysisNo查询子分析任务列表
     * param analysisNo
     * 结果  List<AnalysisItems>
     */
	@Override
	public List<AnalysisItems> selectAnalysisItemsListByAnalysisNo(Long analysisNo) {
		return analysisItemsMapper.selectAnalysisItemsListByAnalysisNo(analysisNo);
	}
	
	/**
	 * 生成临时项目编号（插入前使用）
	 * 格式：年月日
	 */
	private String generateTempProjectId() {
	    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
	    String today = sdf.format(new Date());
	    
	    // 使用双重检查锁处理日期变更
	    if (!today.equals(currentDateStamp)) {
	        synchronized (this.getClass()) {
	            if (!today.equals(currentDateStamp)) {
	                dailyCounter.set(1);
	                currentDateStamp = today;
	            }
	        }
	    }
	    
	    // 生成三位流水号并递增
	    int currentNumber = dailyCounter.getAndIncrement();
	    if (currentNumber > 999) {
	        throw new IllegalStateException("当日项目编号已超过999个限制");
	    }
	    return String.format("%s%s%03d", 
                currentDateStamp, 
                PROJECT_PREFIX, 
                currentNumber);
	}
	
	/**
	 * 生成最终项目编号（插入后使用）
	 * 格式：临时编号-补零自增ID（固定5位）
	 */
	private String generateFinalProjectId(String tempId, Long analysisId) {
	    String suffix = StringUtils.leftPad(
	        analysisId.toString(), 
	        FIXED_ID_LENGTH, 
	        '0'
	    );
	    return tempId + "N" + suffix;
	}
	
	
    /**
     * 创建分析结果目录
     */
//	private void createDirectoriesForAnalysis(AnalysisItems analysisItems) {
//        try {
////            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
////            String dateDirName = dateFormat.format(new Date());
//        	String dateDirName = analysisItems.getBack1();
//            String taskDirName = dateDirName + "analy" + analysisItems.getAnalysisNo();
//            File baseDir = new File(ROOT_RESULT_DIR, taskDirName);
//
//            // 确保基础目录被创建
//            if (!baseDir.exists()) {
//                baseDir.mkdirs();
//            }
//
//            // 创建子目录
//            File scriptDir = new File(baseDir, "script");
//            if (!scriptDir.exists()) {
//                scriptDir.mkdirs();
//            }
//
//            File resultDir = new File(baseDir, "result");
//            if (!resultDir.exists()) {
//                resultDir.mkdirs();
//            }
//            
//            // 在result目录下创建fastq, upstream, downstream三个子文件夹
//            File fastqDir = new File(resultDir, "fastq");
//            if (!fastqDir.exists()) {
//                fastqDir.mkdirs();
//            }
//
//            File upstreamDir = new File(resultDir, "upstream");
//            if (!upstreamDir.exists()) {
//                upstreamDir.mkdirs();
//            }
//
//            File downstreamDir = new File(resultDir, "downstream");
//            if (!downstreamDir.exists()) {
//                downstreamDir.mkdirs();
//            }
//
//            // 检查目录是否创建成功
//            if (baseDir.exists() && scriptDir.exists() && resultDir.exists()) {
//                System.out.println("Directories created successfully: " + baseDir.getAbsolutePath());
//            } else {
//                System.out.println("Failed to create directories.");
//            }
//            analysisItems.setBack3(baseDir.getAbsolutePath());
//        } catch (Exception e) {
//            // 处理异常
//            e.printStackTrace();
//        }
//    }
	
	/**
	 * 创建与项目编号同名的目录
	 * @param item 包含最终生成的项目编号
	 */
	private String createDirectoriesForAnalysis(AnalysisItems item) {
	    String finalProjectId = item.getBack1();
	    Path directoryPath = Paths.get(ROOT_RESULT_DIR, finalProjectId);
	    
	    try {
	        // 创建目录并获取绝对路径
	        Files.createDirectories(directoryPath);
	        Path absolutePath = directoryPath.toAbsolutePath();
	        System.out.println("成功创建项目目录: " + absolutePath);
	        
	        // 验证目录是否存在
	        if (Files.exists(absolutePath) && Files.isDirectory(absolutePath)) {
	            item.setBack3(absolutePath.toString());
	            return absolutePath.toString(); // 返回绝对路径字符串
	        } else {
	            System.out.println("警告：目录验证失败 " + absolutePath);
	            cleanupCreatedDirectories(directoryPath);
	            return null; // 验证失败返回 null
	        }
	    } catch (IOException e) {
	        System.out.println("目录创建失败 | 项目ID: " + finalProjectId + " | 路径: " + directoryPath);
	        e.printStackTrace();
	        
	        // 清理并返回 null
	        boolean cleaned = cleanupCreatedDirectories(directoryPath);
	        System.out.println("清理结果: " + (cleaned ? "成功" : "无需清理或失败"));
	        return null; // 异常情况下返回 null
	    }
	}

	/**
	 * 带返回值的清理方法
	 */
	private boolean cleanupCreatedDirectories(Path targetPath) {
	    try {
	        if (Files.exists(targetPath)) {
	            deleteDirectoryRecursively(targetPath);
	            System.out.println("已清理目录: " + targetPath);
	            return true;
	        }
	        return false;
	    } catch (IOException ex) {
	        System.out.println("清理目录失败 | 路径: " + targetPath + " | 错误: " + ex.getMessage());
	        return false;
	    }
	}

	/**
	 * 静默递归删除（无日志依赖）
	 */
	private void deleteDirectoryRecursively(Path path) throws IOException {
	    Files.walkFileTree(path, new SimpleFileVisitor<Path>() {
	        @Override
	        public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
	            Files.delete(file);
	            return FileVisitResult.CONTINUE;
	        }

	        @Override
	        public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
	            Files.delete(dir);
	            return FileVisitResult.CONTINUE;
	        }
	    });
	}
}
