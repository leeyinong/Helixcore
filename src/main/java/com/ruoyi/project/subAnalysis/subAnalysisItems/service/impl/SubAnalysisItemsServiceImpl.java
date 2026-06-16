package com.ruoyi.project.subAnalysis.subAnalysisItems.service.impl;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.StringJoiner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.ruoyi.project.subAnalysis.subAnalysisItems.mapper.SubAnalysisItemsMapper;
import com.ruoyi.project.analysis.analysisitems.domain.AnalysisItems;
import com.ruoyi.project.analysis.analysisitems.mapper.AnalysisItemsMapper;
import com.ruoyi.project.subAnalysis.subAnalysisItems.domain.InvalidSample;
import com.ruoyi.project.subAnalysis.subAnalysisItems.domain.SubAnalysisItems;
import com.ruoyi.project.subAnalysis.subAnalysisItems.domain.ValidationResult;
import com.ruoyi.project.subAnalysis.subAnalysisItems.service.ISubAnalysisItemsService;
import com.ruoyi.project.system.pipelines.domain.DaPipelines;
import com.ruoyi.project.system.pipelines.mapper.DaPipelinesMapper;
import com.ruoyi.project.system.process.domain.DaProcess;
import com.ruoyi.project.system.process.mapper.DaProcessMapper;
import com.ruoyi.project.view.anaSample.domain.SampleAnaRelation;
import com.ruoyi.project.view.anaSample.mapper.SampleAnaRelationMapper;
import com.ruoyi.project.view.sample.domain.VProjectExperimentSample;
import com.ruoyi.project.view.sample.mapper.VProjectExperimentSampleMapper;
import com.ruoyi.project.view.sample.service.impl.VProjectExperimentSampleServiceImpl;
import com.ruoyi.project.view.seqSample.mapper.SampleSeqRelationMapper;
import com.ruoyi.project.view.taskSample.domain.SampleTaskRelation;
import com.ruoyi.project.view.taskSample.mapper.SampleTaskRelationMapper;
import com.ruoyi.common.utils.file.SampleExcelUtil;
import com.ruoyi.common.utils.text.Convert;

/**
 * 子分析任务Service业务层处理
 * 
 * @author liyinong
 * @date 2024-09-05
 */

@Service
public class SubAnalysisItemsServiceImpl implements ISubAnalysisItemsService 
{
    private static final String STATUS_RUNNING = "2";
    private static final String STATUS_SUCCESS = "0";
    private static final String STATUS_FAILED = "1";
    private static final String STATUS_VALIDATION_FAILED = "3";
	// 获取conda相关信息
    @Value("${conda.env}")
    private String condaName;
    
    @Value("${conda.bin}")
    private String condaBin;
    
    @Value("${ruoyi.seqresultroot}")
    private String BASE_DIR;
    
    //设置文件上传根目录
    @Value("${ruoyi.seqroot}")
    private String ROOT_UPLOAD_DIR;
    
    @Autowired
    private SampleExcelUtil sampleExcelUtil;

    @Autowired
    private Environment env;
    
    @Autowired
    private AnalysisValidator analysisValidator;
    
    @Autowired
    private SubAnalysisItemsMapper subAnalysisItemsMapper;
    
    @Autowired
    private SampleAnaRelationMapper sampleAnaRelationMapper;
    
    @Autowired
    private SampleTaskRelationMapper sampleTaskRelationMapper;
    
    @Autowired
    private AnalysisItemsMapper analysisItemsMapper;
    
    @Autowired
    private DaProcessMapper daProcessMapper;
    
    @Autowired
    private DaPipelinesMapper daPipelinesMapper;

    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private SseEventManager sseEventManager;
    
    @Autowired
    private VProjectExperimentSampleMapper vProjectExperimentSampleMapper;
    

    
    private static volatile String currentDateStamp = "";
    
    private static final AtomicInteger dailyCounter = new AtomicInteger(1);
    
    private static final String TASK_PREFIX = "DAT";
    
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    
    /**
     * 查询子分析任务
     * 
     * @param subAnalysisNo 子分析任务主键
     * @return 子分析任务
     */
    @Override
    public SubAnalysisItems selectSubAnalysisItemsBySubAnalysisNo(Long subAnalysisNo)
    {
        return subAnalysisItemsMapper.selectSubAnalysisItemsBySubAnalysisNo(subAnalysisNo);
    }

    /**
     * 查询子分析任务列表
     * 
     * @param subAnalysisItems 子分析任务
     * @return 子分析任务
     */
    @Override
    public List<SubAnalysisItems> selectSubAnalysisItemsList(SubAnalysisItems subAnalysisItems)
    {
        return subAnalysisItemsMapper.selectSubAnalysisItemsList(subAnalysisItems);
    }

    /**
     * 新增子分析任务
     * 
     * @param subAnalysisItems 子分析任务
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertSubAnalysisItems(SubAnalysisItems subAnalysisItems)
    {
        // 1.生成临时编号（不含ID部分）
        Long flowNo = subAnalysisItems.getFlowNo();
//        String abbr = generateProcessAbbr(flowNo);
//        System.out.println("abbr=============================================="+abbr);
        String tempProjectId = generateTempTaskId(subAnalysisItems.getFlowNo());
        System.out.println("tempProjectId=============================================="+tempProjectId);
        subAnalysisItems.setBack3(tempProjectId);
        
        // 2. 数据库插入操作
        int result = subAnalysisItemsMapper.insertSubAnalysisItems(subAnalysisItems);
        
        // 3. 仅在插入成功时执行文件操作
        if (result > 0) {
            try {
                // 4. 创建目录结构（此时会生成 subAnsisPath）
                createDirectoriesForTask(subAnalysisItems); 

                // 5. 获取数据库存储的路径
                String targetPath = subAnalysisItems.getSubAnsisPath();
                System.out.println("获取到目标路径: " + targetPath);
                validateTargetPath(targetPath);

                // 6. 执行文件拷贝
                Path source = buildSourcePath(flowNo);
                Path target = Paths.get(targetPath);
                System.out.println("开始拷贝文件，源路径: " + source + " -> 目标路径: " + target);
                copyDirectoryRecursively(source, target);

                // 7. 更新数据库
                subAnalysisItemsMapper.updateSubAnalysisItems(subAnalysisItems);
                syncTaskSamples(subAnalysisItems.getSubAnalysisNo().toString());
                System.out.println("文件拷贝完成，项目ID: " + tempProjectId);
            } catch (IOException e) {
                System.err.println("文件操作失败！项目ID: " + tempProjectId 
                                 + "，路径: " + subAnalysisItems.getSubAnsisPath()
                                 + "，错误信息: " + e.getMessage());
                e.printStackTrace(); // 打印完整堆栈
                throw new RuntimeException("文件存储失败: " + e.getMessage());
            }
        }
        return result;
    }
    
//    public String generateProcessAbbr(Long flowNo) {
//        // 1. 校验输入参数
//        if (flowNo == null) {
//            throw new IllegalArgumentException("流程编号不能为空");
//        }
//
//        // 2. 获取流程信息
//        DaProcess process = daProcessMapper.selectDaProcessByFlowNo(flowNo);
//        if (process == null) {
//            throw new RuntimeException("未找到流程编号为 " + flowNo + " 的配置信息");
//        }
//
//        // 3. 获取流程字段（带空值处理）
//        String flowName = Optional.ofNullable(process.getFlowName()).orElse("");
//        String processCode = Optional.ofNullable(process.getBack2()).orElse("");
//        Long typeNo = process.getTypeNo();
//
//        // 4. 获取管道配置信息
//        DaPipelines pipeline = daPipelinesMapper.selectDaPipelinesByTypeNo(typeNo);
//        if (pipeline == null) {
//            throw new RuntimeException("未找到类型编号为 " + typeNo + " 的管道配置");
//        }
//        String pipelineCode = Optional.ofNullable(pipeline.getBack2()).orElse("");
//        String pipelineName = Optional.ofNullable(pipeline.getTypeName()).orElse("");
//        
//        pipelineName = pipelineName.length() > 5 ? 
//                pipelineName.substring(0, 5) : 
//                pipelineName;
//	    flowName = flowName.length() > 5 ? 
//	            flowName.substring(0, 5) : 
//	            flowName;
//        System.out.println("pipelineName================"+pipelineName+"pipelineCode=========="+pipelineCode+"flowName=============="+flowName+"processCode==========="+processCode);
//        
//        // 6. 拼接最终标识符
//        return 
//        	pipelineName+pipelineCode+flowName+processCode;
//    }

    /**
     * 修改子分析任务
     * 
     * @param subAnalysisItems 子分析任务
     * @return 结果
     */
    @Override
    public int updateSubAnalysisItems(SubAnalysisItems subAnalysisItems)
    {
        return subAnalysisItemsMapper.updateSubAnalysisItems(subAnalysisItems);
    }

    /**
     * 批量删除子分析任务
     * 
     * @param subAnalysisNos 需要删除的子分析任务主键
     * @return 结果
     */
    @Override
    public int deleteSubAnalysisItemsBySubAnalysisNos(String subAnalysisNos)
    {
        return subAnalysisItemsMapper.deleteSubAnalysisItemsBySubAnalysisNos(Convert.toStrArray(subAnalysisNos));
    }

    /**
     * 删除子分析任务信息
     * 
     * @param subAnalysisNo 子分析任务主键
     * @return 结果
     */
    @Override
    public int deleteSubAnalysisItemsBySubAnalysisNo(Long subAnalysisNo)
    {
        return subAnalysisItemsMapper.deleteSubAnalysisItemsBySubAnalysisNo(subAnalysisNo);
    }

    /**
     * 根据analysisNo查询子分析任务列表
     * param analysisNo
     * 结果  List<SubAnalysisItems>
     */
	@Override
	public List<SubAnalysisItems> selectSubAnalysisItemsListByAnalysisNo(Long analysisNo) {
		return subAnalysisItemsMapper.selectSubAnalysisItemsListByAnalysisNo(analysisNo);
	}
	
	/**
	 * 生成临时项目编号（插入前使用）
	 * 格式：年月日
	 * @param abbr 
	 */
	private String generateTempTaskId(Long abbr) {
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
	        throw new IllegalStateException("当日任务编号已超过999个限制");
	    }
	    return String.format("%s%s%03d%s%s", 
                currentDateStamp, 
                TASK_PREFIX, 
                currentNumber,
                "P",
                abbr);
	}
	
	/**
	 * 创建与任务编号同名的目录
	 * @param item 包含最终生成的项目编号
	 */
	private String createDirectoriesForTask(SubAnalysisItems item) {
	    String finalProjectId = analysisItemsMapper.selectAnalysisItemsByAnalysisNo(item.getAnalysisNo()).getBack3();
	    Path directoryPath = Paths.get(finalProjectId, item.getBack3());
	    
	    try {
	        // 创建目录并获取绝对路径
	        Files.createDirectories(directoryPath);
	        Path absolutePath = directoryPath.toAbsolutePath();
	        System.out.println("成功创建项目目录: " + absolutePath);
	        
	        // 验证目录是否存在
	        if (Files.exists(absolutePath) && Files.isDirectory(absolutePath)) {
	            item.setSubAnsisPath(absolutePath.toString());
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
	
	private void validateTargetPath(String path) {
	    if (path == null || path.trim().isEmpty()) {
	        throw new IllegalStateException("数据库未存储有效路径");
	    }
	    if (path.contains("..")) {
	        throw new SecurityException("非法路径格式: " + path);
	    }
	}

	private Path buildSourcePath(Long flowNo) {
		String path = daProcessMapper.selectDaProcessByFlowNo(flowNo).getBack1();
		return Paths.get(path);
	}
	
	private void copyDirectoryRecursively(Path source, Path target) throws IOException {
	    try (Stream<Path> paths = Files.walk(source)) {
	        paths.forEach(sourcePath -> {
	            try {
	                Path relativePath = source.relativize(sourcePath);
	                Path destPath = target.resolve(relativePath);
	                
	                if (Files.isDirectory(sourcePath)) {
	                    Files.createDirectories(destPath);
	                } else {
	                    System.out.println("正在拷贝: " + sourcePath + " -> " + destPath);
	                    Files.copy(sourcePath, destPath, StandardCopyOption.REPLACE_EXISTING);
	                }
	            } catch (IOException e) {
	                System.err.println("拷贝失败: " + sourcePath 
	                                + "，原因: " + e.getMessage());
	                throw new UncheckedIOException(e);
	            }
	        });
	    } catch (UncheckedIOException e) {
	        throw e.getCause();
	    }
	}

	@SuppressWarnings("unused")
	private String sanitizePath(String input) {
	    // 更严格的安全过滤
	    return input.replaceAll("[^a-zA-Z0-9-_.]", "_")
	               .replaceAll("\\.\\.", ""); // 防止路径穿越
	}


    /**
     * 根据subAnalysisNo执行对应的脚本
     * param subAnalysisNo
     * 结果  List<SubAnalysisItems>
     */

    @Override
    @Async
    public void performAnalysis(String subAnalysisNo,String tmpFile) {
        SubAnalysisItems item = new SubAnalysisItems();
        try {
            // ================== 任务初始化 ==================
            System.out.println("[ANALYSIS START] 启动子分析任务: " + subAnalysisNo);
            item = validateTask(subAnalysisNo);
//
//            // ================== 初始化任务样本关联表 ==================
////            syncTaskSamples(subAnalysisNo);            
//
//            // ================== 前置校验 ==================
//            System.out.println("[PRE CHECK] 执行前置条件校验");
//            ValidationResult validationResult = analysisValidator.validate(subAnalysisNo);

            // ================== 路径验证 ==================
            System.out.println("[PATH VERIFICATION] 开始路径检查");
            Path scriptPath = validateScriptPath(item);
            Path tmpFilePath = validateTempFile(tmpFile);
//            Path sampleSheet = validateSampleSheet(item);
//            验证临时文件存在性
            System.out.println("[PATH VERIFIED] 所有路径验证通过");

            // ================== 命令生成与执行 ==================
            String command = buildExecutionCommand(item, scriptPath, tmpFilePath);
            System.out.println("[COMMAND GENERATED] 生成执行命令: \n" + command);

            executeCommand(command, item, tmpFile);
            
        } catch (Exception e) {
            handleExecutionError(item, e);
        } finally {
            System.out.println("[ANALYSIS END] 完成子分析任务处理: " + subAnalysisNo);
        }
    }
    
    // 验证任务有效性
    private SubAnalysisItems validateTask(String subAnalysisNo) {
        SubAnalysisItems item = subAnalysisItemsMapper.selectSubAnalysisItemsBySubAnalysisNo(
            Long.parseLong(subAnalysisNo));
        if (item == null) {
            throw new AnalysisResultException("TASK_NOT_FOUND", 
                "子分析任务不存在", subAnalysisNo, null);
        }
        return item;
    }
    
    // 路径验证
    private Path validateScriptPath(SubAnalysisItems item) throws IOException {
        Path path = Paths.get(item.getSubAnsisPath(), "script/main.py")
                      .toAbsolutePath()
                      .normalize();
        
        if (!Files.exists(path)) {
            throw new AnalysisResultException("SCRIPT_MISSING", 
                "主脚本不存在: " + path, item.getSubAnalysisNo().toString(), null);
        }
        if (!Files.isReadable(path)) {
            throw new AnalysisResultException("SCRIPT_UNREADABLE", 
                "脚本不可读: " + path, item.getSubAnalysisNo().toString(), null);
        }
        return path;
    }

    // 临时文件验证
    private Path validateTempFile(String tmpFile) throws IOException {
        Path path = Paths.get(tmpFile).toAbsolutePath().normalize();
        if (!path.startsWith(BASE_DIR)) {
            throw new AnalysisResultException("INVALID_TEMP_PATH", 
                "临时文件路径非法", "", null);
        }
        if (!Files.exists(path)) {
            throw new AnalysisResultException("TEMP_FILE_MISSING", 
                "临时样本表不存在", "", null);
        }
        return path;
    }
    public String generateInputFile(List<InvalidSample> pendingSamples,String subAnalysisNo) {
        // 1. 提取有效样本ID
    	List<Long> sampleSeqNos = pendingSamples.stream()
    		    .map(s -> Long.parseLong(s.getSampleNo())) // 将 String 转为 Long
    		    .collect(Collectors.toList());
        // 2. 获取完整样本数据（需实现DAO方法）
        List<VProjectExperimentSample> samples = vProjectExperimentSampleMapper.getSamplesBySampleSeqNos(sampleSeqNos);
        if (samples.isEmpty()) {
            throw new IllegalArgumentException("未找到有效样本数据");
        }

        // 3. 生成临时文件路径
        String timestamp = LocalDateTime.now()
            .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm"));
        String fileName = "temp_samples_" + timestamp + ".xlsx";
        String tempRoot = subAnalysisItemsMapper.selectSubAnalysisItemsBySubAnalysisNo(Long.parseLong(subAnalysisNo)).getSubAnsisPath();
        Path tempFile = Paths.get(tempRoot, fileName);
        SubAnalysisItems item = subAnalysisItemsMapper.selectSubAnalysisItemsBySubAnalysisNo(Long.parseLong(subAnalysisNo));
        if (item == null) {
            throw new RuntimeException("子任务不存在");
        }
        Long analysisNo = item.getAnalysisNo();
        // 4. 生成Excel文件
        sampleExcelUtil.generateTempExcelFile(
            samples,
            tempFile.toString(),
            ROOT_UPLOAD_DIR,
            analysisNo
        );

        return tempFile.toAbsolutePath().toString();
    }
    
    @Transactional
    public void syncTaskSamples(String subAnalysisNo) {
        try {
            System.out.println("[SYNC START] 开始同步子任务样本: " + subAnalysisNo);

            // 1. 获取子任务信息
            // 1. 获取子任务信息
            SubAnalysisItems item = subAnalysisItemsMapper.selectSubAnalysisItemsBySubAnalysisNo(Long.parseLong(subAnalysisNo));
            if (item == null) {
                throw new RuntimeException("子任务不存在");
            }
            Long analysisNo = item.getAnalysisNo();

            // 2. 查询项目关联的有效样本
            List<SampleAnaRelation> validProjectSamples = sampleAnaRelationMapper
                    .findByAnalysisNoAndExcludeFalse(analysisNo);
            Set<Long> validSampleNos = validProjectSamples.stream()
                    .map(SampleAnaRelation::getSampleSeqNo)
                    .collect(Collectors.toSet());
            System.out.println("[SYNC INFO] 项目有效样本数: " + validSampleNos.size());

            // 3. 查询当前任务关联的样本
            List<SampleTaskRelation> existingTaskSamples = sampleTaskRelationMapper
                    .findBySubAnalysisNo(Long.parseLong(subAnalysisNo));
            Set<Long> existingSampleNos = existingTaskSamples.stream()
                    .map(SampleTaskRelation::getSampleSeqNo)
                    .collect(Collectors.toSet());
            System.out.println("[SYNC INFO] 任务当前样本数: " + existingSampleNos.size());

            // 4. 删除无效样本（存在于任务表但不在有效样本中）
//            List<SampleTaskRelation> toDelete = existingTaskSamples.stream()
//                    .filter(task -> !validSampleNos.contains(task.getSampleNo()))
//                    .collect(Collectors.toList());
//            if (!toDelete.isEmpty()) {
//                sampleTaskRelationMapper.deleteAll(toDelete);
//                System.out.println("[SYNC INFO] 删除无效样本数: " + toDelete.size());
//            } else {
//                System.out.println("[SYNC INFO] 无需删除样本");
//            }

            // 5. 新增有效样本（存在于有效样本但不在任务表中）
            List<SampleTaskRelation> toAdd = validProjectSamples.stream()
                    .filter(sample -> !existingSampleNos.contains(sample.getSampleSeqNo()))
                    .map(sample -> {
                        SampleTaskRelation task = new SampleTaskRelation();
                        task.setSubAnalysisNo(Long.parseLong(subAnalysisNo));
                        task.setSampleSeqNo(sample.getSampleSeqNo());
                        task.setAnalysisNo(analysisNo);
                        task.setFlowNo(item.getFlowNo());
                        task.setStatus("uncompleted");  // 初始状态
                        return task;
                    })
                    .collect(Collectors.toList());
            if (!toAdd.isEmpty()) {
                sampleTaskRelationMapper.insertBatch(toAdd);
                System.out.println("[SYNC INFO] 新增有效样本数: " + toAdd.size());
            }
            System.out.println("[SYNC SUCCESS] 同步完成");
        } catch (Exception e) {
            System.out.println("[SYNC ERROR] 同步失败: " + e.getMessage());
            throw new RuntimeException("样本同步异常", e); // 抛出异常以便上层捕获
        }
    }

    // ================== 核心私有方法 ==================

    private SubAnalysisItems getSubAnalysisItem(String subAnalysisNo) {
        System.out.println("[DB QUERY] 查询子任务信息: " + subAnalysisNo);
        SubAnalysisItems item = subAnalysisItemsMapper.selectSubAnalysisItemsBySubAnalysisNo(Long.parseLong(subAnalysisNo));
        if (item == null) {
            System.err.println("[INVALID TASK] 无效的子任务编号: " + subAnalysisNo);
            throw new IllegalArgumentException("无效的子任务编号");
        }
        return item;
    }

//    private Path validateScriptPath(SubAnalysisItems item) throws IOException {
//        Path scriptPath = Paths.get(item.getSubAnsisPath())
//            .resolve("script/main.py")
//            .toAbsolutePath();
//        System.out.println("[SCRIPT PATH] 主脚本路径: " + scriptPath);
//        
//        if (!Files.exists(scriptPath)) {
//            System.err.println("[MISSING SCRIPT] 主脚本不存在: " + scriptPath);
//            throw new FileNotFoundException("主脚本不存在");
//        }
//        return scriptPath;
//    }

//    private Path validateSampleSheet(SubAnalysisItems item) throws IOException {
//        Path analysisPath = Paths.get(item.getSubAnsisPath()).toAbsolutePath();
//        Path sampleSheet = analysisPath.getParent()
//            .resolve(analysisPath.getParent().getFileName() + ".xlsx");
//        System.out.println("[SAMPLE SHEET] 样本表路径: " + sampleSheet);
//        
//        if (!Files.exists(sampleSheet)) {
//            System.err.println("[MISSING SAMPLE] 样本表不存在: " + sampleSheet);
//            throw new FileNotFoundException("样本表不存在");
//        }
//        return sampleSheet;
//    }

    private String buildExecutionCommand(SubAnalysisItems item, Path scriptPath, Path tmpFile){
        return String.format(
            "sudo bash -c 'source \"%s/activate\" %s && python \"%s\" " +
            "--sub-analysis %s --sample-sheet \"%s\" " + 
            "--config-dir \"%s\" --output-dir \"%s\"'",
            condaBin,
            condaName,
            scriptPath.toString(),
            item.getSubAnalysisNo(),
            tmpFile.toString(),
            Paths.get(item.getSubAnsisPath(),"config").toString(),
            Paths.get(item.getSubAnsisPath(),"analysis_results").toString()
        );
    }

//    private void executeCommand(String command, SubAnalysisItems item, String tmpFile) throws IOException, InterruptedException {
//        System.out.println("[EXECUTION START] 开始执行分析流程");
//        updateStatus(item, STATUS_RUNNING, "分析执行中");
//        item.setRunTime(new Date());
//        subAnalysisItemsMapper.updateSubAnalysisItems(item);
//        Process process = new ProcessBuilder("bash", "-c", command)
//            .redirectErrorStream(true)
//            .start();
//
//        logProcessOutput(process);
//        handleExitCode(process, item ,tmpFile);
//    }
    private void executeCommand(String command, SubAnalysisItems item, String tmpFile) throws IOException, InterruptedException {
        System.out.println("[EXECUTION START] 开始执行分析流程");
        updateStatus(item, STATUS_RUNNING, "分析执行中");
        item.setRunTime(new Date());
        subAnalysisItemsMapper.updateSubAnalysisItems(item);
        Process process = null;
        try {
            process = new ProcessBuilder("bash", "-c", command)
                .redirectErrorStream(true)
                .start();

            logProcessOutput(process);
            handleExitCode(process, item, tmpFile);
        } finally {  //添加 finally 块确保资源释放
            if (process != null) {
                try {
                    // 关闭所有流
                    process.getInputStream().close();
                    process.getOutputStream().close();
                    // 尽管重定向了错误流，显式关闭更安全
                    process.getErrorStream().close(); 
                } catch (IOException e) {
                    System.err.println("[资源关闭异常] " + e.getMessage());
                }
                // 强制销毁进程（防御性编程）
                process.destroy();
            }
        }
    }
    
    private void logProcessOutput(Process process) throws IOException {
        // 使用异步线程读取输出，避免主线程阻塞
        new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println("[PROCESS OUTPUT] " + line);
                }
            } catch (IOException e) {
                System.err.println("[输出读取异常] " + e.getMessage());
            }
        }).start();
    }

//    private void logProcessOutput(Process process) throws IOException {
//        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
//            String line;
//            while ((line = reader.readLine()) != null) {
//                System.out.println("[PROCESS OUTPUT] " + line);
//            }
//        }
//    }
    
//
//    private void handleExitCode(Process process, SubAnalysisItems item, String tmpFile) 
//    		throws InterruptedException, ResultProcessingException {
//    	
//        int exitCode = process.waitFor();
//        if (exitCode == 0) {
//            try {
//                System.out.println("[EXECUTION SUCCESS] 分析流程成功完成");
//                Path resultFile = getResultFilePath(item, tmpFile); // 传入tmpFile
//                updateSampleStatuses(item, resultFile);
//                updateStatus(item, STATUS_SUCCESS, "分析完成");
//            } catch (ResultProcessingException e) {
//                System.err.println("[STATUS UPDATE ERROR] " + e.getMessage());
//                updateStatus(item, STATUS_FAILED, "结果处理失败");
//                throw e;
//            }
//        } else {
//            System.err.println("[EXECUTION FAILED] 异常退出码: " + exitCode);
//            updateStatus(item, STATUS_FAILED, "流程错误，退出码: " + exitCode);
//        }        	
////            System.out.println("[EXECUTION SUCCESS] 分析流程成功完成");
////            Path resultFile = getResultFilePath(item,tmpFile);
////            updateSampleStatuses(item, resultFile);
////            updateStatus(item, STATUS_SUCCESS, "分析完成");
////        } else {
////            System.err.println("[EXECUTION FAILED] 异常退出码: " + exitCode);
////            updateStatus(item, STATUS_FAILED, "流程错误，退出码: " + exitCode);
////        }
//    }
//    private void handleExitCode(Process process, SubAnalysisItems item, String tmpFile) 
//            throws InterruptedException, ResultProcessingException {
//            
//            int exitCode = process.waitFor();
//            if (exitCode == 0) {
//                try {
//                    Path resultFile = getValidResultFile(item, tmpFile);
//                    updateSampleStatuses(item, resultFile);
//                    updateStatus(item, STATUS_SUCCESS, "分析完成");
//                } catch (ResultProcessingException e) {
//                    updateStatus(item, STATUS_FAILED, e.getMessage());
//                    throw e; // 向上层抛出
//                }
//            } else {
//                String errorMsg = "脚本异常退出，代码: " + exitCode;
//                updateStatus(item, STATUS_FAILED, errorMsg);
//                throw new ResultProcessingException(errorMsg);
//            }
//        }
    private void handleExitCode(Process process, SubAnalysisItems item, String tmpFile) throws IOException {
        try {
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                try {
                    Path resultFile = getValidResultFile(item, tmpFile);
                    updateSampleStatuses(item, resultFile);
                    updateStatus(item, STATUS_SUCCESS, "分析完成");
                } catch (ResultProcessingException e) {
                    System.err.println("[结果处理失败] " + e.getMessage());
                    updateStatus(item, STATUS_FAILED, "结果文件处理异常: " + e.getMessage());
                }
            } else {
                String errorMsg = String.format("脚本异常退出 (代码:%d)", exitCode);
                System.err.println("[执行失败] " + errorMsg);
                updateStatus(item, STATUS_FAILED, errorMsg);
            }
        } catch (ResultProcessingException e) {
            System.err.println("[结果处理失败] " + e.getMessage());
            updateStatus(item, STATUS_FAILED, e.getMessage());
        } catch (InterruptedException e) {
            System.err.println("[执行中断] 进程被意外终止");
            updateStatus(item, STATUS_FAILED, "进程执行被中断");
            Thread.currentThread().interrupt();
        }
    }
    
    private Path getValidResultFile(SubAnalysisItems item, String tmpFile) 
            throws ResultProcessingException {
            
            try {
                Path resultFile = getResultFilePath(item, tmpFile);
                if (!Files.exists(resultFile)) {
                    throw new ResultProcessingException("结果文件未生成");
                }
                return resultFile;
            } catch (InvalidPathException e) {
                throw new ResultProcessingException("无效结果路径格式");
            }
        }
    
    @Transactional(rollbackFor = Exception.class)
    public void updateSampleStatuses(SubAnalysisItems item, Path resultFile) throws IOException {
        // 1. 读取结果文件
    	parseAndSetEndTime(resultFile, item);
    	Map<Long, String> statusMap = readResultFile(resultFile);
        // 2. 构建更新列表
        List<SampleTaskRelation> updates = statusMap.entrySet().stream()
        	    .map(entry -> {
        	        SampleTaskRelation relation = new SampleTaskRelation();
        	        relation.setSubAnalysisNo(item.getSubAnalysisNo());
        	        relation.setSampleSeqNo(entry.getKey());
        	        relation.setStatus(entry.getValue());
        	        return relation;
        	    })
        	    .collect(Collectors.toList());
        
        // 3. 批量更新
        int affected = sampleTaskRelationMapper.batchUpdateStatus(updates);
        System.out.printf("成功更新%d/%d个样本状态%n", affected, updates.size());
        
        // 4. 验证一致性
        if (affected != updates.size()) {
            throw new DataIntegrityViolationException(
                String.format("更新数量不一致！期望%d，实际%d", updates.size(), affected)
            );
        }
    }

//    private Map<Long, String> readResultFile(Path resultFile) throws IOException {
//        try (InputStream is = Files.newInputStream(resultFile)) {
//            TypeReference<Map<String, String>> typeRef = new TypeReference<Map<String, String>>() {};
//            Map<String, String> stringMap = objectMapper.readValue(is, typeRef);
//            
//            return stringMap.entrySet().stream()
//                .collect(Collectors.toMap(
//                    e -> Long.parseLong(e.getKey()),
//                    Map.Entry::getValue
//                ));
//        }
//    }
    
//    private Path getResultFilePath(SubAnalysisItems item,String tmpFile) {
//        Path tmpFilePath = Paths.get(tmpFile);
//        String tmpFileName = tmpFilePath.getFileName().toString();
//        String jsonFileName = tmpFileName.replaceFirst("\\.xlsx$", ".json");
//        
//        return tmpFilePath.getParent() // 保持与临时文件相同目录
//                         .resolve(jsonFileName);
//    }
//    private Map<Long, String> readResultFile(Path resultFile) throws IOException {
//        try (InputStream is = Files.newInputStream(resultFile)) {
//            JsonNode rootNode = objectMapper.readTree(is);
//            
//            JsonNode resultsNode = rootNode.path("results");
//            if (resultsNode.isMissingNode()) {
//                throw new ResultProcessingException("结果文件缺少results节点");
//            }
//            
//            TypeReference<Map<String, String>> typeRef = 
//                new TypeReference<Map<String, String>>() {};
//            
//            Map<String, String> stringMap = objectMapper.convertValue(resultsNode, typeRef);
//            
//            return stringMap.entrySet().stream()
//                .collect(Collectors.toMap(
//                    entry -> {
//                        try {
//                            return Long.parseLong(entry.getKey());
//                        } catch (NumberFormatException e) {
//                            throw new ResultProcessingException("非法样本序号: " + entry.getKey());
//                        }
//                    },
//                    Map.Entry::getValue
//                ));
//        }
//    }
    
    private Map<Long, String> readResultFile(Path resultFile) throws IOException {
        try (InputStream is = Files.newInputStream(resultFile)) {
            JsonNode rootNode = objectMapper.readTree(is);
            JsonNode resultsNode = rootNode.path("results");
            if (resultsNode.isMissingNode()) {
                throw new ResultProcessingException("结果文件缺少results节点");
            }
            
            TypeReference<Map<String, String>> typeRef = 
                new TypeReference<Map<String, String>>() {};
            
            Map<String, String> stringMap = objectMapper.convertValue(resultsNode, typeRef);
            
            return stringMap.entrySet().stream()
                .collect(Collectors.toMap(
                    entry -> {
                        try {
                            return Long.parseLong(entry.getKey());
                        } catch (NumberFormatException e) {
                            throw new ResultProcessingException("非法样本序号: " + entry.getKey());
                        }
                    },
                    Map.Entry::getValue
                ));
        }
    }
    
    private void parseAndSetEndTime(Path resultFile, SubAnalysisItems item) throws IOException {
        try (InputStream is = Files.newInputStream(resultFile)) {
            JsonNode rootNode = objectMapper.readTree(is);
            
            // 提取metadata节点
            JsonNode metadataNode = rootNode.path("metadata");
            if (metadataNode.isMissingNode()) {
                System.out.println("警告：结果文件缺少metadata节点");
                item.setEndTime(new Date());
                return;
            }
            
            // 提取end_time字段
            JsonNode endTimeNode = metadataNode.path("end_time");
            if (endTimeNode.isMissingNode() || !endTimeNode.isTextual()) {
                System.out.println("警告：metadata中缺少有效的end_time字段");
                item.setEndTime(new Date());
                return;
            }
            
            // 转换时间格式
            String endTimeStr = endTimeNode.asText();
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS");
                // 截断微秒部分到毫秒
                String normalized = endTimeStr.length() > 23 ? 
                    endTimeStr.substring(0, 23) : endTimeStr;
                Date endDate = sdf.parse(normalized);
                item.setEndTime(endDate);
            } catch (ParseException e) {
                System.err.println("时间解析失败，使用当前时间代替: " + endTimeStr);
                item.setEndTime(new Date());
            }
        }
        subAnalysisItemsMapper.updateSubAnalysisItems(item);
    }

    private Path getResultFilePath(SubAnalysisItems item, String tmpFile) 
    	    throws ResultProcessingException {
    	    
    	    try {
    	        Path tmpFilePath = Paths.get(tmpFile);
    	        String jsonFileName = tmpFilePath.getFileName().toString()
    	                                       .replace(".xlsx", ".json");
    	        
    	        Path resultPath = tmpFilePath.getParent().resolve(jsonFileName);
    	        
    	        // 添加路径安全校验
    	        if (!resultPath.startsWith(BASE_DIR)) {
    	            throw new ResultProcessingException("结果文件路径越界");
    	        }
    	        return resultPath;
    	    } catch (InvalidPathException e) {
    	        throw new ResultProcessingException("临时文件路径格式错误: " + tmpFile);
    	    }
    	}

    private void updateStatus(SubAnalysisItems item, String status, String message) {
        System.out.println(String.format(
            "[STATUS UPDATE] 任务状态变更: %s -> %s | 信息: %s",
            item.getRunStatus(), status, message
        ));
        item.setRunStatus(status);
        subAnalysisItemsMapper.updateSubAnalysisItems(item);
//        提交更新
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        sseEventManager.sendUpdate(item.getSubAnalysisNo().toString(), status);
                    }
                }
            );
        } else {
            // 无事务时直接发送
            sseEventManager.sendUpdate(item.getSubAnalysisNo().toString(), status);
        }
    }

    private void handleExecutionError(SubAnalysisItems item, Exception e) {
        System.err.println("[CRITICAL ERROR] 分析任务异常终止");
        e.printStackTrace();
        
//        if (item != null) {
//            String errorMsg = e.getClass().getSimpleName() + ": " + e.getMessage();
//            updateStatus(item, STATUS_FAILED, errorMsg);
//        }
        if (item != null) {
            // 特殊处理校验失败异常
            if (e instanceof PreconditionException) {
                System.out.println("[STATUS LOCK] 保持校验失败状态: " + STATUS_VALIDATION_FAILED);
                return; // 不覆盖已有状态
            }
            
            String errorMsg = e.getClass().getSimpleName() + ": " + e.getMessage();
            updateStatus(item, STATUS_FAILED, errorMsg);
        }
    }

    @Override
    public ValidationResult validateBeforeExecution(String subAnalysisNo) throws IOException {
        System.out.println("[SYNC VALIDATION] 执行同步校验: " + subAnalysisNo);
        return analysisValidator.validate(subAnalysisNo);
    }

    /**
     * 校验是否存在后续步骤
     * @param subAnalysisNo 任务号
     * @param currentScript 当前步骤编号（如"01"）
     */
	@Override
	public boolean checkNextStepsExist(String subAnalysisNo) {
	    SubAnalysisItems currentItem = subAnalysisItemsMapper.selectSubAnalysisItemsBySubAnalysisNo(Long.parseLong(subAnalysisNo));
	    if (currentItem == null) {
	        throw new RuntimeException("未找到子分析任务：" + subAnalysisNo);
	    }
	    Long analysisNo = currentItem.getAnalysisNo();
	    String currentScript = currentItem.getScript();
	    String typeName = currentItem.getBack1();
	    
	    SubAnalysisItems query = new SubAnalysisItems();
	    query.setAnalysisNo(analysisNo);
	    query.setBack1(typeName); 

	    List<SubAnalysisItems> itemsList = subAnalysisItemsMapper.selectSubAnalysisItemsList(query);
	    return itemsList.stream()
	        .filter(item -> item.getSubAnalysisNo() != currentItem.getSubAnalysisNo()) // 排除自己
	        .anyMatch(item -> {
	            String itemScript = item.getScript();
	            // 双重校验逻辑
	            return StringUtils.isNotBlank(itemScript) && 
	                  (itemScript.compareTo(currentScript) > 0 ||  // 字典序比较
	                  Integer.parseInt(itemScript) > Integer.parseInt(currentScript)); // 数值序比较
	        });

	}

    /**
     * 校验子任务是否在分析项目中已存在
     */
	@Override
	public boolean checkMethodExists(String flowNo,String analysisNo) {
		
		Integer count = subAnalysisItemsMapper.checkMethodExists(Long.parseLong(flowNo),Long.parseLong(analysisNo));
		return count != null && count > 0;
	}

    /**
     * 根据当前步骤获取他的前置步骤的任务No
     *  
     */
	@Override
    public String getPreviousSubAnalysisNo(String subAnalysisNo) {
        System.out.println("[DEBUG] 开始查询前置步骤，当前任务号: " + subAnalysisNo);

        // 1. 获取当前任务信息
        SubAnalysisItems currentItem = subAnalysisItemsMapper.selectSubAnalysisItemsBySubAnalysisNo(
            Long.parseLong(subAnalysisNo)
        );
        if (currentItem == null) {
            System.out.println("[WARN] 当前任务不存在: " + subAnalysisNo);
            return null;
        }

        // 2. 获取流程配置
        Long currentFlowNo = currentItem.getFlowNo();
        if (StringUtils.isBlank(currentFlowNo.toString())) { // 使用Apache Commons Lang
            System.out.println("[WARN] 当前任务未配置流程号: " + subAnalysisNo);
            return null;
        }

        DaProcess currentStep = daProcessMapper.selectDaProcessByFlowNo(currentFlowNo);
        if (currentStep == null) {
            System.out.println("[WARN] 流程配置不存在，流程号: " + currentFlowNo);
            return null;
        }

        // 3. 获取直接前置流程号
        String prevFlowNo = currentStep.getBack3();
        if (StringUtils.isBlank(prevFlowNo)) {
            System.out.println("[INFO] 无前置步骤，当前流程号: " + currentFlowNo);
            return null;
        }

        // 4. 查询前置任务号
        SubAnalysisItems prevItem = subAnalysisItemsMapper.selectSubAnalysisItemsByFlowNoAnalysisNo(
            prevFlowNo, 
            currentItem.getAnalysisNo()
        );

        return (prevItem != null) ? prevItem.getSubAnalysisNo().toString() : null;
    }

}
