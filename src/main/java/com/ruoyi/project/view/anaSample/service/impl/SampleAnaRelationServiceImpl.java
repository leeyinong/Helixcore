package com.ruoyi.project.view.anaSample.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.project.view.anaSample.mapper.SampleAnaRelationMapper;
import com.ruoyi.project.view.anaSample.domain.SampleAnaRelation;
import com.ruoyi.project.view.anaSample.service.ISampleAnaRelationService;
import com.ruoyi.common.utils.text.Convert;

/**
 * 分析项目样本信息Service业务层处理
 * 
 * @author liyinong
 * @date 2025-03-29
 */
@Service
public class SampleAnaRelationServiceImpl implements ISampleAnaRelationService 
{
    @Autowired
    private SampleAnaRelationMapper sampleAnaRelationMapper;

    /**
     * 查询分析项目样本信息
     * 
     * @param sampleAnaNo 分析项目样本信息主键
     * @return 分析项目样本信息
     */
    @Override
    public SampleAnaRelation selectSampleAnaRelationBySampleAnaNo(Long sampleAnaNo)
    {
        return sampleAnaRelationMapper.selectSampleAnaRelationBySampleAnaNo(sampleAnaNo);
    }

    /**
     * 查询分析项目样本信息列表
     * 
     * @param sampleAnaRelation 分析项目样本信息
     * @return 分析项目样本信息
     */
    @Override
    public List<SampleAnaRelation> selectSampleAnaRelationList(SampleAnaRelation sampleAnaRelation)
    {
        return sampleAnaRelationMapper.selectSampleAnaRelationList(sampleAnaRelation);
    }

    /**
     * 新增分析项目样本信息
     * 
     * @param sampleAnaRelation 分析项目样本信息
     * @return 结果
     */
    @Override
    public int insertSampleAnaRelation(SampleAnaRelation sampleAnaRelation)
    {
        return sampleAnaRelationMapper.insertSampleAnaRelation(sampleAnaRelation);
    }

    /**
     * 修改分析项目样本信息
     * 
     * @param sampleAnaRelation 分析项目样本信息
     * @return 结果
     */
    @Override
    public int updateSampleAnaRelation(SampleAnaRelation sampleAnaRelation)
    {
        return sampleAnaRelationMapper.updateSampleAnaRelation(sampleAnaRelation);
    }

    /**
     * 批量删除分析项目样本信息
     * 
     * @param sampleAnaNos 需要删除的分析项目样本信息主键
     * @return 结果
     */
    @Override
    public int deleteSampleAnaRelationBySampleAnaNos(String sampleAnaNos)
    {
        return sampleAnaRelationMapper.deleteSampleAnaRelationBySampleAnaNos(Convert.toStrArray(sampleAnaNos));
    }

    /**
     * 删除分析项目样本信息信息
     * 
     * @param sampleAnaNo 分析项目样本信息主键
     * @return 结果
     */
    @Override
    public int deleteSampleAnaRelationBySampleAnaNo(Long sampleAnaNo)
    {
        return sampleAnaRelationMapper.deleteSampleAnaRelationBySampleAnaNo(sampleAnaNo);
    }
}
