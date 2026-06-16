package com.ruoyi.project.view.taskSample.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.project.view.taskSample.domain.SampleTaskRelation;

/**
 * 分析任务样本信息Mapper接口
 * 
 * @author liyinong
 * @date 2025-04-14
 */
public interface SampleTaskRelationMapper 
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
     * 删除分析任务样本信息
     * 
     * @param sampleTaskNo 分析任务样本信息主键
     * @return 结果
     */
    public int deleteSampleTaskRelationBySampleTaskNo(Long sampleTaskNo);

    /**
     * 批量删除分析任务样本信息
     * 
     * @param sampleTaskNos 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteSampleTaskRelationBySampleTaskNos(String[] sampleTaskNos);

    /**
     * 查询当前任务关联的样本
     * 
     * @param subAnalysisNo 
     * @return 结果
     */
	public List<SampleTaskRelation> findBySubAnalysisNo(@Param("subAnalysisNo") Long subAnalysisNo);

    /**
     * 批量删除分析无效样本
     * 
     * @param sampleTaskNos 需要删除的数据主键集合
     * @return 结果
     */
	public int deleteAll(@Param("list") List<SampleTaskRelation> toDelete);

    /**
     * 批量新增有效样本
     * 
     * @param sampleTaskNos 需要新增的数据主键集合
     * @return 结果
     */
	public int insertBatch(@Param("list") List<SampleTaskRelation> records);

    /**
     * 查询当前任务下对应步骤的样本
     * 
     * @param subAnalysisNo flowNo
     * @return 结果
     */
	public List<SampleTaskRelation> findByStep( @Param("flowNo")Long flowNo, @Param("subAnalysisNo")Long subAnalysisNo);

    /**
     * 校验样本是否还在分析任务中
     */
	public boolean checkSamplesUsage(@Param("sampleSeqNoList") List<Long> sampleSeqNoList, @Param("analysisNo") Long analysisNo);

    /**
     * 根据分析流程号和分析任务号删除数据
     * 
     * @param sampleTaskNos 需要删除的数据主键集合
     * @return 结果
     */
	public void deleteSampleTaskRelationByAnalysisNoSubAnalysisNo(@Param("analysisNo") Long analysisNo, @Param("subAnalysisNo")Long subAnalysisNo);

    /**
     * 根据SampleTaskRelation更新任务样本表的样本状态
     * @param subAnalysisNo 
     * 
     * @param 
     * @return 
     */
	public int batchUpdateStatus(@Param("updates") List<SampleTaskRelation> updates);

}
