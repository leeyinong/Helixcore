package com.ruoyi.project.view.anaSample.service;

import java.util.List;
import com.ruoyi.project.view.anaSample.domain.SampleAnaRelation;

/**
 * 分析项目样本信息Service接口
 * 
 * @author liyinong
 * @date 2025-03-29
 */
public interface ISampleAnaRelationService 
{
    /**
     * 查询分析项目样本信息
     * 
     * @param sampleAnaNo 分析项目样本信息主键
     * @return 分析项目样本信息
     */
    public SampleAnaRelation selectSampleAnaRelationBySampleAnaNo(Long sampleAnaNo);

    /**
     * 查询分析项目样本信息列表
     * 
     * @param sampleAnaRelation 分析项目样本信息
     * @return 分析项目样本信息集合
     */
    public List<SampleAnaRelation> selectSampleAnaRelationList(SampleAnaRelation sampleAnaRelation);

    /**
     * 新增分析项目样本信息
     * 
     * @param sampleAnaRelation 分析项目样本信息
     * @return 结果
     */
    public int insertSampleAnaRelation(SampleAnaRelation sampleAnaRelation);

    /**
     * 修改分析项目样本信息
     * 
     * @param sampleAnaRelation 分析项目样本信息
     * @return 结果
     */
    public int updateSampleAnaRelation(SampleAnaRelation sampleAnaRelation);

    /**
     * 批量删除分析项目样本信息
     * 
     * @param sampleAnaNos 需要删除的分析项目样本信息主键集合
     * @return 结果
     */
    public int deleteSampleAnaRelationBySampleAnaNos(String sampleAnaNos);

    /**
     * 删除分析项目样本信息信息
     * 
     * @param sampleAnaNo 分析项目样本信息主键
     * @return 结果
     */
    public int deleteSampleAnaRelationBySampleAnaNo(Long sampleAnaNo);
}
