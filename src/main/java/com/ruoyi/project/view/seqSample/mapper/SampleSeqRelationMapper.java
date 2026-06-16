package com.ruoyi.project.view.seqSample.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.project.view.seqSample.domain.SampleSeqRelation;

/**
 * 测序实验样本信息Mapper接口
 * 
 * @author liyinong
 * @date 2025-04-11
 */
public interface SampleSeqRelationMapper 
{
    /**
     * 查询测序实验样本信息
     * 
     * @param sampleSeqNo 测序实验样本信息主键
     * @return 测序实验样本信息
     */
    public SampleSeqRelation selectSampleSeqRelationBySampleSeqNo(Long sampleSeqNo);

    /**
     * 查询测序实验样本信息列表
     * 
     * @param sampleSeqRelation 测序实验样本信息
     * @return 测序实验样本信息集合
     */
    public List<SampleSeqRelation> selectSampleSeqRelationList(SampleSeqRelation sampleSeqRelation);

    /**
     * 新增测序实验样本信息
     * 
     * @param sampleSeqRelation 测序实验样本信息
     * @return 结果
     */
    public int insertSampleSeqRelation(SampleSeqRelation sampleSeqRelation);

    /**
     * 修改测序实验样本信息
     * 
     * @param sampleSeqRelation 测序实验样本信息
     * @return 结果
     */
    public int updateSampleSeqRelation(SampleSeqRelation sampleSeqRelation);

    /**
     * 删除测序实验样本信息
     * 
     * @param sampleSeqNo 测序实验样本信息主键
     * @return 结果
     */
    public int deleteSampleSeqRelationBySampleSeqNo(Long sampleSeqNo);

    /**
     * 批量删除测序实验样本信息
     * 
     * @param sampleSeqNos 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteSampleSeqRelationBySampleSeqNos(String[] sampleSeqNos);

    /**
     * 根据sampleNo和sequencingNo更新测序查询样本信息
     * 
     * @param sampleNo  sequencingNo 测序实验样本信息主键
     * @return 结果
     */
	public SampleSeqRelation selectSampleSeqRelationBySaSe(@Param("sampleNo") Long sampleNo,@Param("sequencingNo") Long sequencingNo);

}
