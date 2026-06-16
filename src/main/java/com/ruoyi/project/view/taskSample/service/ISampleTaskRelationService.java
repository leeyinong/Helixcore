package com.ruoyi.project.view.taskSample.service;

import java.util.List;
import com.ruoyi.project.view.taskSample.domain.SampleTaskRelation;

/**
 * 分析任务样本信息Service接口
 * 
 * @author liyinong
 * @date 2025-04-14
 */
public interface ISampleTaskRelationService 
{
    /**
     * 查询分析任务样本信息
     * 
     * @param sampleTaskNo 分析任务样本信息主键
     * @return 分析任务样本信息
     */
    public SampleTaskRelation selectSampleTaskRelationBySampleTaskNo(Long sampleTaskNo);

    /**
     * 查询分析任务样本信息列表
     * 
     * @param sampleTaskRelation 分析任务样本信息
     * @return 分析任务样本信息集合
     */
    public List<SampleTaskRelation> selectSampleTaskRelationList(SampleTaskRelation sampleTaskRelation);

    /**
     * 新增分析任务样本信息
     * 
     * @param sampleTaskRelation 分析任务样本信息
     * @return 结果
     */
    public int insertSampleTaskRelation(SampleTaskRelation sampleTaskRelation);

    /**
     * 修改分析任务样本信息
     * 
     * @param sampleTaskRelation 分析任务样本信息
     * @return 结果
     */
    public int updateSampleTaskRelation(SampleTaskRelation sampleTaskRelation);

    /**
     * 批量删除分析任务样本信息
     * 
     * @param sampleTaskNos 需要删除的分析任务样本信息主键集合
     * @return 结果
     */
    public int deleteSampleTaskRelationBySampleTaskNos(String sampleTaskNos);

    /**
     * 删除分析任务样本信息信息
     * 
     * @param sampleTaskNo 分析任务样本信息主键
     * @return 结果
     */
    public int deleteSampleTaskRelationBySampleTaskNo(Long sampleTaskNo);

    /**
     * 校验样本是否还在分析任务中
     */
	public boolean checkSamplesUsage(List<Long> sampleSeqNoList, Long analysisNo);
}
