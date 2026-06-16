package com.ruoyi.project.subAnalysis.subAnalysisItems.service.impl;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.project.analysis.analysisitems.domain.AnalysisItems;
import com.ruoyi.project.analysis.analysisitems.mapper.AnalysisItemsMapper;
import com.ruoyi.project.sample.sampleItems.mapper.SampleItemsMapper;
import com.ruoyi.project.subAnalysis.subAnalysisItems.domain.*;
import com.ruoyi.project.subAnalysis.subAnalysisItems.mapper.SubAnalysisItemsMapper;
import com.ruoyi.project.system.pipelines.domain.DaPipelines;
import com.ruoyi.project.system.pipelines.mapper.DaPipelinesMapper;
import com.ruoyi.project.system.pipelines.service.IDaPipelinesService;
import com.ruoyi.project.system.process.domain.DaProcess;
import com.ruoyi.project.system.process.mapper.DaProcessMapper;
import com.ruoyi.project.view.anaSample.domain.SampleAnaRelation;
import com.ruoyi.project.view.anaSample.mapper.SampleAnaRelationMapper;
import com.ruoyi.project.view.sample.mapper.VProjectExperimentSampleMapper;
import com.ruoyi.project.view.taskSample.domain.SampleTaskRelation;
import com.ruoyi.project.view.taskSample.mapper.SampleTaskRelationMapper;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class AnalysisValidator {

    @Autowired
    private SubAnalysisItemsMapper subAnalysisItemsMapper;
    
    @Autowired
    private IDaPipelinesService daPipelinesService;
    
    @Autowired
    private  SampleAnaRelationMapper sampleAnaRelationan;
    
    @Autowired
    private  SampleTaskRelationMapper sampleTaskRelationMapper;
    
    @Autowired
    private  DaProcessMapper daProcessMapper;
    
    @Autowired
    private  VProjectExperimentSampleMapper vProjectExperimentSampleMapper;
    

   
    public ValidationResult validate(String subAnalysisNo) {
        System.out.println("[校验开始] 子分析任务: " + subAnalysisNo);
        try {
        // 1. 获取当前步骤信息
        SubAnalysisItems item = subAnalysisItemsMapper.selectSubAnalysisItemsBySubAnalysisNo(Long.parseLong(subAnalysisNo));
        if (item == null) {
            System.out.println("[校验异常] 子分析项不存在");
            return ValidationResult.fail("任务配置错误");
        }
        Long analysisNo = item.getAnalysisNo();
        Long currentFlowNo = item.getFlowNo();
        System.out.println("[步骤解析] 当前步骤ID: " + currentFlowNo + "当前分析项目No:" + analysisNo);

        // 2. 获取当前步骤样本列表（提前获取用于后续比较）
        List<SampleTaskRelation> currentStepsamples = sampleTaskRelationMapper.findByStep(
            currentFlowNo,
            Long.parseLong(subAnalysisNo)
        );
        List<Long> currentSampleIds = currentStepsamples.stream()
            .map(SampleTaskRelation::getSampleSeqNo)
            .collect(Collectors.toList());

        // 3. 获取当前步骤流程信息
        DaProcess currentStep = daProcessMapper.selectDaProcessByFlowNo(currentFlowNo);
        
        // ==================== 新增：SOP 值校验 ====================
        System.out.println("[SOP校验] 开始校验样本类型是否符合流程要求");
        try {
            // 1. 获取当前流程类型并查询允许的 SOP 值列表
            Long typeNo = currentStep.getTypeNo();
            String back3 = daPipelinesService.selectDaPipelinesByTypeNo(typeNo).getBack3();

            // 2. 处理 back3 字符串：转换为一个集合便于快速查询
            if (StringUtils.isBlank(back3)) {
                System.out.println("[SOP校验] 流程未配置允许的SOP类型(back3为空)，跳过校验");
            } else {
                // 使用 Set 提高查询效率
                Set<String> allowedSopSet = Arrays.stream(back3.split(","))
                        .map(String::trim) // 去除空格
                        .filter(s -> !s.isEmpty()) // 过滤空字符串
                        .collect(Collectors.toSet());

                System.out.println("[SOP校验] 流程允许的SOP类型为: " + allowedSopSet);

                // 3. 遍历当前步骤的所有样本，检查其 SOP 值
                List<InvalidSample> invalidSopSamples = new ArrayList<>();
                for (SampleTaskRelation sample : currentStepsamples) {
                    String sampleSopValue = String.valueOf(vProjectExperimentSampleMapper.selectVProjectExperimentSampleBySampleNo(sample.getSampleSeqNo()).getSOP()); 

                    if (!allowedSopSet.contains(sampleSopValue)) {
                        invalidSopSamples.add(new InvalidSample(
                                sample.getSampleSeqNo().toString(),
                                "invalid_sop",
                                "样本实验方法[" + sampleSopValue + "]不在流程处理的类型的范围内[" + back3 + "],即该流程不支持当前实验方法，请联系管理员"
                        ));
                        System.out.println("[SOP校验异常] 样本序列号 " + sample.getSampleSeqNo() + " 的SOP值 " + sampleSopValue + " 无效。");
                    }
                }

                // 4. 如果存在无效的 SOP 样本，直接返回错误结果
                if (!invalidSopSamples.isEmpty()) {
                    System.out.println("[SOP校验阻断] 发现SOP类型不符的样本数: " + invalidSopSamples.size());
                    return ValidationResult.fail("存在样本的类型不符合当前流程要求", invalidSopSamples);
                }
                System.out.println("[SOP校验] 所有样本类型校验通过");
            }
        } catch (Exception e) {
            System.err.println("[SOP校验异常] 查询流程SOP配置失败: " + e.getMessage());
        }
        
        
        if (currentStep == null) {
            System.out.println("[校验异常] 当前步骤不存在");
            return ValidationResult.fail("流程配置错误");
        }
        String prevFlowNoStr = currentStep.getBack3();
        if (StringUtils.isBlank(prevFlowNoStr)) {
            System.out.println("[依赖检查] 无前置步骤要求");
            return checkCurrentStep(currentFlowNo, Long.parseLong(subAnalysisNo));
        }
        
        // ==================== 4. 校验前置步骤 ====================
        
        Long prevFlowNo = Long.parseLong(prevFlowNoStr);
        Long preSubAnalysisNo = getpreSubAnalysisNo(prevFlowNoStr,analysisNo);
        if (preSubAnalysisNo == null) {
            System.out.println("[校验异常] 前置步骤子分析任务不存在");
            return ValidationResult.fail("前置步骤子分析任务不存在,请创建");
        }
        System.out.println("[依赖检查] 前置步骤ID: " + prevFlowNoStr + "前置步骤任务ID" + subAnalysisNo);
        List<SampleTaskRelation> prevTasks = sampleTaskRelationMapper.findByStep(
            prevFlowNo, 
            preSubAnalysisNo
        );
        
        List<Long> prevSampleIds = prevTasks.stream()
                .map(SampleTaskRelation::getSampleSeqNo)
                .collect(Collectors.toList());
        
        // 4.1 检测未同步到前置步骤的样本
        List<InvalidSample> unsyncedErrors = currentSampleIds.stream()
            .filter(sampleId -> !prevSampleIds.contains(sampleId))
            .map(sampleId -> new InvalidSample(
                sampleId.toString(),
                "unsynced",
                "样本未同步到前置步骤[" + prevFlowNoStr + "]"
            ))
            .collect(Collectors.toList());
        
        // 4.2 检测前置步骤未完成的样本
        List<InvalidSample> prevErrors = prevTasks.stream()
            .filter(task -> !"completed".equals(task.getStatus()))
            .peek(task -> System.out.println("[前置步骤] 未完成样本: " + task.getSampleSeqNo()))
            .map(task -> new InvalidSample(
                task.getSampleSeqNo().toString(),
                task.getStatus(),
                "前置步骤[" + prevFlowNoStr + "]未完成"
            ))
            .collect(Collectors.toList());
        
        prevErrors.addAll(unsyncedErrors);

        if (!prevErrors.isEmpty()) {
            System.out.println("[校验阻断] 发现前置步骤未完成样本数: " + prevErrors.size());
            return ValidationResult.fail("前置步骤未完成或新增样本未同步", prevErrors);
        }

        // ==================== 4. 检查当前步骤 ====================
        return checkCurrentStep(currentFlowNo, Long.parseLong(subAnalysisNo));

    } catch (NumberFormatException e) {
        System.out.println("[格式错误] 流程编号非数字: " + e.getMessage());
        return ValidationResult.fail("流程编号格式错误");
    }
}

	private Long getpreSubAnalysisNo(String prevFlowNoStr, Long analysisNo) {
	    SubAnalysisItems item = subAnalysisItemsMapper.selectSubAnalysisItemsByFlowNoAnalysisNo(prevFlowNoStr, analysisNo);
	    return item != null ? item.getSubAnalysisNo() : null;
		}

	// 独立的当前步骤校验方法
	private ValidationResult checkCurrentStep(Long currentFlowNo, Long subAnalysisNo ) {
	    List<SampleTaskRelation> currentTasks = sampleTaskRelationMapper.findByStep(
	        currentFlowNo,
	        subAnalysisNo
	    );
	    List<InvalidSample> currentPending = currentTasks.stream()
	        .filter(task -> !"completed".equals(task.getStatus()))
	        .peek(task -> System.out.println("[当前步骤] 待处理样本: " + task.getSampleSeqNo()))
	        .map(task -> new InvalidSample(
	            task.getSampleSeqNo().toString(),
	            task.getStatus(),
	            "当前步骤未完成"
	        ))
	        .collect(Collectors.toList());
	
	    // 关键变更点：区分两种成功状态
	    if (currentPending.isEmpty()) {
	        System.out.println("[校验完成] 所有样本已完成");
	        return ValidationResult.success("所有样本已完成");
	    } else {
	        System.out.println("[校验通过] 发现待处理样本数: " + currentPending.size());
	        return ValidationResult.successWithPending("存在待处理样本", currentPending);
	    }
	}
}