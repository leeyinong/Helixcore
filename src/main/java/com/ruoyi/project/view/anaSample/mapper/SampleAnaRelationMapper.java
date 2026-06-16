package com.ruoyi.project.view.anaSample.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.project.view.anaSample.domain.SampleAnaRelation;

/**
 * 分析项目样本信息Mapper接口
 * 
 * @author liyinong
 * @date 2025-03-29
 */
public interface SampleAnaRelationMapper 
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
     * 删除分析项目样本信息
     * 
     * @param sampleAnaNo 分析项目样本信息主键
     * @return 结果
     */
    public int deleteSampleAnaRelationBySampleAnaNo(Long sampleAnaNo);

    /**
     * 批量删除分析项目样本信息
     * 
     * @param sampleAnaNos 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteSampleAnaRelationBySampleAnaNos(String[] sampleAnaNos);
    
    /**
     * 批量移除分析项目样本信息
     * 
     * @param sampleAnaNos 需要删除的数据主键集合
     * @return 结果
     */
	public int updateSampleExcludeByBatch(Map<String, Object> params);

    /**
     * 批量更新分析项目编组信息
     * 
     * @param sampleAnaNos 需要删除的数据主键集合
     * @return 结果
     */
	public int updateDownGroupByBatch(Map<String, Object> params);

    /**
     * 查询项目关联的有效样本（未被移出的）
     * 
     * @param analysisNo 
     * @return 结果
     */
	public List<SampleAnaRelation> findByAnalysisNoAndExcludeFalse(Long analysisNo);

    /**
     * 查询DownGroup
     * 
     */
	public String selectDownGroupBySampleAnaNoAndAnalysisNo(@Param("sampleSeqNo")Long sampleSeqNo, @Param("analysisNo") Long analysisNo);
}
