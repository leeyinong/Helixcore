package com.ruoyi.project.view.sample.service.impl;

import java.io.File;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.ruoyi.project.view.sample.mapper.VProjectExperimentSampleMapper;
import com.ruoyi.project.analysis.analysisitems.domain.AnalysisItems;
import com.ruoyi.project.analysis.analysisitems.mapper.AnalysisItemsMapper;
import com.ruoyi.project.experiment.experimentItems.domain.ExperimentItems;
import com.ruoyi.project.experiment.experimentItems.mapper.ExperimentItemsMapper;
import com.ruoyi.project.project.projectItems.domain.ProjectItems;
import com.ruoyi.project.project.projectItems.mapper.ProjectItemsMapper;
import com.ruoyi.project.sample.sampleItems.domain.AnalysisRequestDTO;
import com.ruoyi.project.sample.sampleItems.mapper.SampleItemsMapper;
import com.ruoyi.project.sequencing.sequencingItems.domain.SequencingItems;
import com.ruoyi.project.sequencing.sequencingItems.mapper.SequencingItemsMapper;
import com.ruoyi.project.view.anaSample.mapper.SampleAnaRelationMapper;
import com.ruoyi.project.view.sample.domain.VProjectExperimentSample;
import com.ruoyi.project.view.sample.service.IVProjectExperimentSampleService;
import com.ruoyi.common.utils.file.SampleExcelUtil;
import com.ruoyi.common.utils.text.Convert;
import com.ruoyi.framework.aspectj.lang.annotation.DataScope;

/**
 * 项目实验样本信息Service业务层处理
 * 
 * @author liyinong
 * @date 2024-08-05
 */


@Service
public class VProjectExperimentSampleServiceImpl implements IVProjectExperimentSampleService 
{
	
	private String dateFormat = "yyyyMMdd"; // 例如，"20230101"
	private SimpleDateFormat dateFormater = new SimpleDateFormat(dateFormat);
    //设置文件上传根目录
    @Value("${ruoyi.seqroot}")
    private String ROOT_UPLOAD_DIR;
    
    @Value("${sampleExcel.status}")
    private String STATUS;
    
    @Value("${sampleExcel.exclude}")
    private String EXCLUDE;
    
    @Autowired
    private TransactionTemplate transactionTemplate;
    
    @Autowired
    private VProjectExperimentSampleMapper vProjectExperimentSampleMapper;
    
    @Autowired
    private AnalysisItemsMapper analysisItemsMapper;
    
    @Autowired
    private SampleItemsMapper sampleItemsMapper;
    
    @Autowired
    private SampleAnaRelationMapper sampleAnaRelationMapper;
    
    @Autowired
    private ProjectItemsMapper projectItemsMapper;
    
    @Autowired
    private ExperimentItemsMapper experimentItemsMapper;
    
    @Autowired
    private SequencingItemsMapper sequencingItemsMapper;

    /**
     * 查询项目实验样本信息
     * 
     * @param projectNo 项目实验样本信息主键
     * @return 项目实验样本信息
     */
    @Override
    @DataScope(deptAlias = "v", userAlias = "v")
    public VProjectExperimentSample selectVProjectExperimentSampleByProjectNo(Long projectNo)
    {
        return vProjectExperimentSampleMapper.selectVProjectExperimentSampleByProjectNo(projectNo);
    }

    /**
     * 查询项目实验样本信息列表
     * 
     * @param vProjectExperimentSample 项目实验样本信息
     * @return 项目实验样本信息
     */
    @Override
    @DataScope(deptAlias = "v", userAlias = "v")
    public List<VProjectExperimentSample> selectVProjectExperimentSampleList(VProjectExperimentSample vProjectExperimentSample)
    {
        return vProjectExperimentSampleMapper.selectVProjectExperimentSampleList(vProjectExperimentSample);
    }

    /**
     * 新增项目实验样本信息
     * 
     * @param vProjectExperimentSample 项目实验样本信息
     * @return 结果
     */
    @Override
    public int insertVProjectExperimentSample(VProjectExperimentSample vProjectExperimentSample)
    {
        return vProjectExperimentSampleMapper.insertVProjectExperimentSample(vProjectExperimentSample);
    }

    /**
     * 修改项目实验样本信息
     * 
     * @param vProjectExperimentSample 项目实验样本信息
     * @return 结果
     */
    @Override
    public int updateVProjectExperimentSample(VProjectExperimentSample vProjectExperimentSample)
    {
        return vProjectExperimentSampleMapper.updateVProjectExperimentSample(vProjectExperimentSample);
    }

    /**
     * 批量删除项目实验样本信息
     * 
     * @param projectNos 需要删除的项目实验样本信息主键
     * @return 结果
     */
    @Override
    public int deleteVProjectExperimentSampleByProjectNos(String projectNos)
    {
        return vProjectExperimentSampleMapper.deleteVProjectExperimentSampleByProjectNos(Convert.toStrArray(projectNos));
    }

    /**
     * 删除项目实验样本信息信息
     * 
     * @param projectNo 项目实验样本信息主键
     * @return 结果
     */
    @Override
    public int deleteVProjectExperimentSampleByProjectNo(Long projectNo)
    {
        return vProjectExperimentSampleMapper.deleteVProjectExperimentSampleByProjectNo(projectNo);
    }

    /**
     * 根据sequencingNo查询项目实验样本信息列表
     * param sequencingNo
     * 结果  List<VProjectExperimentSample>
     */
	@Override
	public List<VProjectExperimentSample> selectVProjectExperimentSampleList1(String sequencingNo) {
		return vProjectExperimentSampleMapper.selectVProjectExperimentSampleList1(sequencingNo);
	}

    /**
     * 根据sequencingNo查询项目实验样本信息列表
     * param sequencingNo
     * 结果  List<VProjectExperimentSample>
     */
	@Override
	public List<VProjectExperimentSample> selectVProjectExperimentSampleList1(VProjectExperimentSample sampleCriteria) {
		return vProjectExperimentSampleMapper.selectVProjectExperimentSampleList1(sampleCriteria);
	}

    /**
     * 根据是否为公共数据查询项目实验样本信息视图列表
     * param ispublic
     * 结果  List<VProjectExperimentSample>
     */
	
	@Override
	public List<VProjectExperimentSample> selectVProjectExperimentSampleSeqList(
			VProjectExperimentSample sampleCriteria) {
		
		return vProjectExperimentSampleMapper.selectVProjectExperimentSampleSeqList(sampleCriteria);
	}
	
    /**
     * 根据sequencingNo查询已添加项目实验样本信息列表
     * param sequencingNo
     * 结果  List<VProjectExperimentSample>
     */
	@Override
	public List<VProjectExperimentSample> selectVProjectExperimentSampleList2(VProjectExperimentSample sampleCriteria) {
		return vProjectExperimentSampleMapper.selectVProjectExperimentSampleList2(sampleCriteria);
	}
	
    /**
     * 添加样本至测序实验
     * @param projectNos 需要添加的项目实验样本信息主键集合
     * @param sequencingNo 需要添加的项目实验样本信息测序No
     * @return 结果
     */

	@Override
	public int insertSequencingItems(String sampleNos,String sequencingNo) {
		return vProjectExperimentSampleMapper.insertSequencingItems(Convert.toStrArray(sampleNos),sequencingNo);
	}


    /**
     * 移出样本出测序实验
     * @param sequencingNo 
     * @param projectNos 需要添加的项目实验样本信息主键集合
     * @param sequencingNo 需要添加的项目实验样本信息测序No
     * @return 结果
     */
	@Override
	public int deleteSequencingItems(String sampleNos, String sequencingNo) {
		return vProjectExperimentSampleMapper.deleteSequencingItems(Convert.toStrArray(sampleNos),sequencingNo);
	}

    /**
     * 根据analysisNo查询已添加项目实验样本信息列表
     * param analysisNo
     * 结果  List<VProjectExperimentSample>
     */
	@Override
	public List<VProjectExperimentSample> selectVProjectExperimentSampleList3(VProjectExperimentSample sampleCriteria) {
		return vProjectExperimentSampleMapper.selectVProjectExperimentSampleList3(sampleCriteria);
	}

    /**
     * 根据sequencingNo查询已添加项目实验样本信息列表
     * param sequencingNo
     * 结果  List<VProjectExperimentSample>
     */
	@Override
	public List<VProjectExperimentSample> selectVProjectExperimentSampleList4(VProjectExperimentSample sampleCriteria) {
		return vProjectExperimentSampleMapper.selectVProjectExperimentSampleList4(sampleCriteria);
	}

    /**
     * 添加样本至数据分析
     * @param projectNos 需要添加的项目实验样本信息主键集合
     * @param analysisNo 需要添加的项目实验样本信息测序No
     * @return 结果
     */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int insertAnalysisItems(String sampleSeqs, String analysisNo) {
	    System.out.println("\n=== 开始样本关联操作 [INSERT] ===");
	    System.out.printf("输入参数 | sampleNos: %s | analysisNo: %s%n", sampleSeqs, analysisNo);
	    
	    // 参数解析
	    String[] sampleSeqNoArray = Convert.toStrArray(sampleSeqs);
	    System.out.printf("解析后的样本ID列表: %s%n", Arrays.toString(sampleSeqNoArray));
	    System.out.printf("样本ID类型验证: %s%n", sampleSeqNoArray.length > 0 ? sampleSeqNoArray[0].getClass().getName() : "Empty");

	    try {
	        // 数据库插入
	        System.out.println("\n[阶段1] 执行数据库关联...");
	        int result = vProjectExperimentSampleMapper.insertAnalysisItems(Convert.toStrArray(sampleSeqs), analysisNo, EXCLUDE);
	        System.out.printf("数据库插入完成 | 影响行数: %d%n", result);
	        
	        if (result > 0) {
	            // 强制提交事务以获取最新数据
	            TransactionAspectSupport.currentTransactionStatus().flush();
	            System.out.println("事务已提交，准备查询新增样本");

	            // 样本查询
	            System.out.println("\n[阶段2] 查询新增样本数据...");
	            VProjectExperimentSample criteria = new VProjectExperimentSample();
	            criteria.setAnalysisNo(Long.parseLong(analysisNo));
	            List<VProjectExperimentSample> allSamples = selectVProjectExperimentSampleList4(criteria);
	            System.out.printf("数据库查询结果总数: %d%n", allSamples.size());

	            // 筛选逻辑
	            System.out.println("\n[阶段3] 筛选目标样本...");
	            Set<Long> addedIds = Arrays.stream(sampleSeqNoArray)
	                .map(Long::parseLong)
	                .collect(Collectors.toSet());
	            List<VProjectExperimentSample> addedSamples = allSamples.stream()
	                .filter(s -> addedIds.contains(s.getSampleSeqNo()))
	                .collect(Collectors.toList());
	            
	            System.out.printf("筛选条件: %s%n", addedIds);
	            System.out.printf("匹配到的样本数量: %d%n", addedSamples.size());
	            addedSamples.forEach(s -> 
	                System.out.printf("有效样本ID: %d (类型: %s)%n", 
	                    s.getSampleSeqNo(), 
	                    s.getSampleSeqNo().getClass().getName())
	            );

	            // Excel操作
	            System.out.println("\n[阶段4] 更新Excel文件...");
	            String excelPath = generateExcelFilePath(analysisNo);
	            System.out.printf("生成文件路径: %s%n", excelPath);
	            System.out.printf("传入工具类的样本数量: %d%n", addedSamples.size());
	            
	            long startTime = System.currentTimeMillis();
	            SampleExcelUtil.handleInsertOrUpdate(addedSamples, excelPath, ROOT_UPLOAD_DIR, false);
	            System.out.printf("Excel操作完成 | 耗时: %dms%n", System.currentTimeMillis()-startTime);
	            
	            // 更新元数据
	            System.out.println("\n[阶段5] 更新数据库元数据...");
	            updateAnalysisBack2(analysisNo, excelPath);
	            System.out.println("back2字段已更新");
	        }
	        System.out.println("=== 操作成功结束 ===\n");
	        return result;
	    } catch (Exception e) {
	        System.out.println("\n!! 操作异常 !!");
	        e.printStackTrace();
	        throw new RuntimeException("样本关联失败: " + e.getMessage());
	    }
	}
//	@Override
//	public int insertAnalysisItems(String sampleNos, String analysisNo) {
//	    String[] sampleNoArray = Convert.toStrArray(sampleNos);
//	    int result = vProjectExperimentSampleMapper.insertAnalysisItems(sampleNoArray, analysisNo);
//	    if (result > 0) {
//	        // 根据原有逻辑获取全部样本
//	        VProjectExperimentSample criteria = new VProjectExperimentSample();
//	        criteria.setAnalysisNo(Long.parseLong(analysisNo));
//	        List<VProjectExperimentSample> allSamples = selectVProjectExperimentSampleList4(criteria);
//	        
//	        // 筛选本次新增的样本
//	        Set<String> addedSet = new HashSet<>(Arrays.asList(sampleNoArray));
//	        List<VProjectExperimentSample> addedSamples = allSamples.stream()
//	            .filter(s -> addedSet.contains(s.getSampleNo().toString()))
//	            .collect(Collectors.toList());
//	        
//	        // 更新Excel
//	        String excelPath = generateExcelFilePath(analysisNo);
//	        SampleExcelUtil.handleInsertOrUpdate(addedSamples, excelPath, ROOT_UPLOAD_DIR, false);
//	        updateAnalysisBack2(analysisNo, excelPath);
//	    }
//	    return result;
//	}
//	public int insertAnalysisItems(String sampleNos, String analysisNo) {
//		int result = vProjectExperimentSampleMapper.insertAnalysisItems(Convert.toStrArray(sampleNos), analysisNo);
//	    if (result > 0) {
//	        // 获取样本信息列表
//	        VProjectExperimentSample sampleCriteria = new VProjectExperimentSample();
//	        sampleCriteria.setAnalysisNo(Long.parseLong(analysisNo));
//	        List<VProjectExperimentSample> samples = selectVProjectExperimentSampleList4(sampleCriteria);
//	        String excelFilePath = generateExcelFilePath(analysisNo);
//	        // 生成或替换Excel文件
//	        generateOrReplaceExcel(samples, excelFilePath);
//	        AnalysisItems analysisItems = analysisItemsMapper.selectAnalysisItemsByAnalysisNo(Long.parseLong(analysisNo));
//	        analysisItems.setBack2(excelFilePath);
//	        analysisItemsMapper.updateAnalysisItems(analysisItems);
//	    }
//	    return result;
//	}

	
    /**
     * 删除样本出数据分析
     * @param analysisNo 
     * @param projectNos 需要添加的项目实验样本信息主键集合
     * @param analysisNo 需要添加的项目实验样本信息测序No
     * @return 结果
     */
//	@Override
//	public int deleteAnalysisItems(String sampleNos, String analysisNo) {
//	    String[] sampleNoArray = Convert.toStrArray(sampleNos);
//	    int result = vProjectExperimentSampleMapper.deleteAnalysisItems(sampleNoArray, analysisNo);
//	    if (result > 0) {
//	        // 根据原有逻辑获取全部样本
//	        VProjectExperimentSample criteria = new VProjectExperimentSample();
//	        criteria.setAnalysisNo(Long.parseLong(analysisNo));
//	        List<VProjectExperimentSample> allSamples = selectVProjectExperimentSampleList4(criteria);
//	        
//	        // 筛选本次移除的样本
//	        Set<String> removedSet = new HashSet<>(Arrays.asList(sampleNoArray));
//	        List<VProjectExperimentSample> removedSamples = allSamples.stream()
//	            .filter(s -> removedSet.contains(s.getSampleNo().toString()))
//	            .collect(Collectors.toList());
//	        
//	        // 更新Excel
//	        String excelPath = generateExcelFilePath(analysisNo);
//	        SampleExcelUtil.handleInsertOrUpdate(removedSamples, excelPath, ROOT_UPLOAD_DIR, true);
//	        updateAnalysisBack2(analysisNo, excelPath);
//	    }
//	    return result;
//	}
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int deleteAnalysisItems(String sampleSeqNos, String analysisNo) {
	    System.out.println("=== 开始删除操作 ===");
	    
	    // 1. 先获取需要删除的样本
	    String[] sampleSeqNoArray = Convert.toStrArray(sampleSeqNos);
	    System.out.println("解析后的样本ID列表: " + Arrays.toString(sampleSeqNoArray));
	    
	    // 2. 查询需要删除的样本（在数据库删除前获取）
	    VProjectExperimentSample criteria = new VProjectExperimentSample();
	    criteria.setAnalysisNo(Long.parseLong(analysisNo));
	    List<VProjectExperimentSample> allSamples = selectVProjectExperimentSampleList4(criteria);
	    
	    // 3. 筛选目标样本（使用Long类型对比）
	    Set<Long> removedIdSet = Arrays.stream(sampleSeqNoArray)
	        .map(Long::parseLong)
	        .collect(Collectors.toSet());
	    List<VProjectExperimentSample> removedSamples = allSamples.stream()
	        .filter(s -> removedIdSet.contains(s.getSampleSeqNo()))
	        .collect(Collectors.toList());
	    
	    System.out.println("需要操作的样本数量: " + removedSamples.size());
	    removedSamples.forEach(s -> 
	        System.out.println("待处理样本ID: " + s.getSampleSeqNo())
	    );
	    
	    // 4. 更新Excel（数据库删除前操作）
	    try {
	        String excelPath = generateExcelFilePath(analysisNo);
	        System.out.println("生成的Excel路径: " + excelPath);
	        System.out.println("调用工具类处理删除操作...");
	        SampleExcelUtil.handleInsertOrUpdate(removedSamples, excelPath, ROOT_UPLOAD_DIR, true);
	        System.out.println("Excel标记删除完成");
	    } catch (Exception e) {
	        System.out.println("Excel操作失败，事务回滚");
	        throw new RuntimeException(e);
	    }
	    
	    // 5. 执行数据库删除
	    int result = vProjectExperimentSampleMapper.deleteAnalysisItems(sampleSeqNoArray, analysisNo);
	    System.out.println("数据库删除操作结果: " + result + " 条记录受影响");
	    
	    // 6. 更新数据库记录（可选）
	    if (result > 0) {
	        updateAnalysisBack2(analysisNo, generateExcelFilePath(analysisNo));
	        System.out.println("数据库back2字段更新完成");
	    }
	    
	    System.out.println("=== 删除操作结束 ===\n");
	    return result;
	}
//	public int deleteAnalysisItems(String sampleNos, String analysisNo) {
//	    int result = vProjectExperimentSampleMapper.deleteAnalysisItems(Convert.toStrArray(sampleNos), analysisNo);
//	    if (result > 0) {
//	        // 获取样本信息列表
//	        VProjectExperimentSample sampleCriteria = new VProjectExperimentSample();
//	        sampleCriteria.setAnalysisNo(Long.parseLong(analysisNo));
//	        List<VProjectExperimentSample> samples = selectVProjectExperimentSampleList4(sampleCriteria);
//	        String excelFilePath = generateExcelFilePath(analysisNo);
//	        // 生成或替换Excel文件
//	        generateOrReplaceExcel(samples, excelFilePath);
//	        AnalysisItems analysisItems = analysisItemsMapper.selectAnalysisItemsByAnalysisNo(Long.parseLong(analysisNo));
//	        analysisItems.setBack2(excelFilePath);
//	        analysisItemsMapper.updateAnalysisItems(analysisItems);
//	        
//	    }
//	    return result;
//	}
	
	private void updateAnalysisBack2(String analysisNo, String excelPath) {
	    AnalysisItems item = analysisItemsMapper.selectAnalysisItemsByAnalysisNo(Long.parseLong(analysisNo));
	    if (item != null) {
	        item.setBack2(excelPath);
	        analysisItemsMapper.updateAnalysisItems(item);
	    }
	}
//	private List<VProjectExperimentSample> getSamplesByNos(String[] sampleNos) {
//	    List<VProjectExperimentSample> samples = new ArrayList<>();
//	    for (String sampleNo : sampleNos) {
//	        VProjectExperimentSample sample = vProjectExperimentSampleMapper.selectVProjectExperimentSampleBySampleNo(Long.parseLong(sampleNo));
//	        if (sample != null) {
//	            samples.add(sample);
//	        }
//	    }
//	    return samples;
//	}
//
//	private void updateAnalysisItemsBack2(String analysisNo, String excelFilePath) {
//	    AnalysisItems analysisItems = analysisItemsMapper.selectAnalysisItemsByAnalysisNo(Long.parseLong(analysisNo));
//	    if (analysisItems != null) {
//	        analysisItems.setBack2(excelFilePath);
//	        analysisItemsMapper.updateAnalysisItems(analysisItems);
//	    }
//	}
//	private void generateOrReplaceExcel(List<VProjectExperimentSample> samples, String excelFilePath) {
//	    File file = new File(excelFilePath);
//	    if (file.exists()) {
//	        file.delete(); // 删除已存在的文件
//	    }
//	    SampleExcelUtil.generateExcel(samples, excelFilePath, ROOT_UPLOAD_DIR);
//	}
	
	private String generateExcelFilePath(String analysisNo) {
	    try {
	        AnalysisItems item = analysisItemsMapper.selectAnalysisItemsByAnalysisNo(Long.parseLong(analysisNo));
	        if (item == null) {
	                System.out.println("生成Excel路径失败：未找到分析项目记录 AnalysisNo: " + analysisNo);
	                throw new RuntimeException("未找到分析项目记录");
	        }
	        
	        String filePath = item.getBack3();
	        String fileName = item.getBack1() + ".xlsx";
	        String fullPath = Paths.get(filePath,fileName).toString();
	        
	        System.out.println("生成Excel路径成功：" + fullPath);
	        return fullPath;
	    } catch (Exception e) {
	        System.out.println("生成Excel路径失败 AnalysisNo: " + analysisNo + "，错误信息：" + e.getMessage());
	        e.printStackTrace();  // 打印完整堆栈
	        throw new RuntimeException("文件路径生成失败", e);
	    }
	}
//	
//    private String generateExcelFilePath(String analysisNo) {
//        try {
//        	AnalysisItems item = analysisItemsMapper.selectAnalysisItemsByAnalysisNo(Long.parseLong(analysisNo));
//            if (item == null) {
//                throw new RuntimeException("未找到分析项目记录");
//            }
//        	String filePath = item.getBack3();
//            String fileName = item.getBack1() + ".xlsx";
////            return ROOT_RESULT_DIR + File.separator + filePath + File.separator + "script"  + File.separator + fileName;
//            return Paths.get(filePath,fileName).toString();
//        } catch (Exception e) {
//            // 异常处理，如日志记录等
//            System.out.println("生成Excel路径失败 AnalysisNo: {}"+"analysisNo==========="+analysisNo+e);
//            throw new RuntimeException("文件路径生成失败", e);
//        }
//    }
    /**
     * 下游分析重新编组
     */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int updateDownGroup(String sampleSeqNos, String analysisNo,String groupName) {
	    String[] sampleSeqNoArray = Convert.toStrArray(sampleSeqNos);
	    if (sampleSeqNoArray.length == 0) {
	        return 0;
	    }
	    
	    // 构建更新参数
	    Map<String, Object> params = new HashMap<>();
	    params.put("sampleSeqNos", Arrays.asList(sampleSeqNoArray));
	    params.put("groupName", groupName);
	    params.put("analysisNo", analysisNo); 
	    
	    // Excel文件操作
	    String excelPath = analysisItemsMapper.selectAnalysisItemsByAnalysisNo(Long.parseLong(analysisNo)).getBack2();
	    SampleExcelUtil.handleGroupUpdateDirect(
	    		sampleSeqNoArray,
	            excelPath, 
	            groupName
	        );
	    return sampleAnaRelationMapper.updateDownGroupByBatch(params);
	}
    /**
     * 移除样本出数据分析
     */
	@Override
	public int excludeAnalysisItems(String sampleSeqNos, String analysisNo) {
	    String[] sampleSeqNoArray = Convert.toStrArray(sampleSeqNos);
	    if (sampleSeqNoArray.length == 0) {
	        return 0;
	    }
	    // 构建更新参数
	    Map<String, Object> params = new HashMap<>();
	    params.put("sampleSeqNos", Arrays.asList(sampleSeqNoArray));
	    params.put("exclude", "true");
	    params.put("analysisNo", analysisNo);
	    return sampleAnaRelationMapper.updateSampleExcludeByBatch(params);
	}
    /**
     * 解除移除样本出数据分析
     */
	@Override
	public int includeAnalysisItems(String sampleSeqNos, String analysisNo) {
	    String[] sampleSeqNoArray = Convert.toStrArray(sampleSeqNos);
	    if (sampleSeqNoArray.length == 0) {
	        return 0;
	    }
	    // 构建更新参数
	    Map<String, Object> params = new HashMap<>();
	    params.put("sampleSeqNos", Arrays.asList(sampleSeqNoArray));
	    params.put("exclude", "false");
	    params.put("analysisNo", analysisNo);
	    return sampleAnaRelationMapper.updateSampleExcludeByBatch(params);
	}

    /**
     * 新增保存公共数据
     */
	@Override
	public int insertPublicData(VProjectExperimentSample sampleCriteria) {
		ProjectItems projectItems = new ProjectItems();
		projectItems.setProjectName(sampleCriteria.getProjectName());
		projectItems.setContactName(sampleCriteria.getContactName());
		projectItems.setUserId(sampleCriteria.getUserId());
		projectItems.setDeptId(sampleCriteria.getDeptId());
		projectItems.setOverallDesign(sampleCriteria.getOverallDesign());
		projectItems.setIspublic("TRUE");
	    transactionTemplate.execute(status -> {
	        projectItemsMapper.insertProjectItems(projectItems);
	        return null;
	    });
	    Long generatedProjectNo = projectItems.getProjectNo();
		ExperimentItems experimentItems = new ExperimentItems();
		experimentItems.setExperimentName(sampleCriteria.getExperimentName());
		experimentItems.setExperimentDate(sampleCriteria.getExperimentDate());
		experimentItems.setSOP(sampleCriteria.getSOP());
		experimentItems.setBack(sampleCriteria.getBack());
		experimentItems.setProjectNo(generatedProjectNo);
		experimentItems.setSummary(sampleCriteria.getSummary());
		int rows1 = experimentItemsMapper.insertExperimentItems(experimentItems);
		
		SequencingItems sequencingItems = new SequencingItems();
		sequencingItems.setSequencingPlatform(sampleCriteria.getSequencingPlatform());
		sequencingItems.setSequencingType(sampleCriteria.getSequencingType());
		sequencingItems.setUserId(sampleCriteria.getUserId());
		sequencingItems.setDeptId(sampleCriteria.getDeptId());
		sequencingItems.setBack1("TRUE");
		sequencingItems.setBack3(generatedProjectNo.toString());
		int rows2 = sequencingItemsMapper.insertSequencingItems(sequencingItems);
		return rows1+rows2;
	}
	
    /**
     * 根据projectNo查询公共数据信息
     */
	@Override
	public VProjectExperimentSample selectVProjectExperimentSampleSeqListByProjectNo(Long projectNo) {
		return vProjectExperimentSampleMapper.selectVProjectExperimentSampleSeqListByProjectNo(projectNo);
	}
	
    /**
     * 修改保存公共数据信息
     */
	@Override
	public int updatePublicData(VProjectExperimentSample publicData) {
		Long projectNo = publicData.getProjectNo();
		Long experimentNo = experimentItemsMapper.selectExperimentItemsByProjectNo(publicData.getProjectNo()).get(0).getExperimentNo();
		ProjectItems projectItems = projectItemsMapper.selectProjectItemsByProjectNo(projectNo);
		projectItems.setProjectName(publicData.getProjectName());
		projectItems.setOverallDesign(publicData.getOverallDesign());
		int rows1 = projectItemsMapper.updateProjectItems(projectItems);
		ExperimentItems experimentItems = experimentItemsMapper.selectExperimentItemsByExperimentNo(experimentNo);
		experimentItems.setExperimentName(publicData.getExperimentName());
		experimentItems.setExperimentDate(publicData.getExperimentDate());
		experimentItems.setSOP(publicData.getSOP());
		experimentItems.setBack(publicData.getBack());
		experimentItems.setSummary(publicData.getSummary());
		int rows2 = experimentItemsMapper.updateExperimentItems(experimentItems);
		SequencingItems sequencingItems = sequencingItemsMapper.selectSequencingItemsByProjectNo(projectNo);
		sequencingItems.setSequencingPlatform(publicData.getSequencingPlatform());
		sequencingItems.setSequencingType(publicData.getSequencingType());
		int rows3 = sequencingItemsMapper.updateSequencingItems(sequencingItems);
		return rows1+rows2+rows3;
	}

    /**
     * 根据projectNo查询公共数据样本信息
     */
	@Override
	public List<VProjectExperimentSample> selectVProjectExperimentSampleSeqByProjectNo(Long projectNo) {
		return vProjectExperimentSampleMapper.selectVProjectExperimentSampleSeqByProjectNo(projectNo);
	}

    /**
     * 根据projectNo删除公共数据样本信息
     */
	@Transactional(rollbackFor = Exception.class)
	@Override
	public int deleteVProjectExperimentSampleSeqByProjectNo(Long projectNo) {
		Long experimentNo = experimentItemsMapper.selectExperimentItemsByProjectNo(projectNo).get(0).getExperimentNo();
		Long sequencingNo = sequencingItemsMapper.selectSequencingItemsByProjectNo(projectNo).getSequencingNo();
		int rows1 = sequencingItemsMapper.deleteSequencingItemsBySequencingNo(sequencingNo);
		int rows2 = experimentItemsMapper.deleteExperimentItemsByExperimentNo(experimentNo);
		int rows3 = projectItemsMapper.deleteProjectItemsByProjectNo(projectNo);
		return rows1+rows2+rows3;
	}

}
