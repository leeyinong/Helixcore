package com.ruoyi.project.view.seqSample.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.project.view.seqSample.mapper.SampleSeqRelationMapper;
import com.ruoyi.project.view.seqSample.domain.SampleSeqRelation;
import com.ruoyi.project.view.seqSample.service.ISampleSeqRelationService;
import com.ruoyi.common.utils.text.Convert;

/**
 * 测序实验样本信息Service业务层处理
 * 
 * @author liyinong
 * @date 2025-04-11
 */
@Service
public class SampleSeqRelationServiceImpl implements ISampleSeqRelationService 
{
    @Autowired
    private SampleSeqRelationMapper sampleSeqRelationMapper;

    /**
     * 查询测序实验样本信息
     * 
     * @param sampleSeqNo 测序实验样本信息主键
     * @return 测序实验样本信息
     */
    @Override
    public SampleSeqRelation selectSampleSeqRelationBySampleSeqNo(Long sampleSeqNo)
    {
        return sampleSeqRelationMapper.selectSampleSeqRelationBySampleSeqNo(sampleSeqNo);
    }

    /**
     * 查询测序实验样本信息列表
     * 
     * @param sampleSeqRelation 测序实验样本信息
     * @return 测序实验样本信息
     */
    @Override
    public List<SampleSeqRelation> selectSampleSeqRelationList(SampleSeqRelation sampleSeqRelation)
    {
        return sampleSeqRelationMapper.selectSampleSeqRelationList(sampleSeqRelation);
    }

    /**
     * 新增测序实验样本信息
     * 
     * @param sampleSeqRelation 测序实验样本信息
     * @return 结果
     */
    @Override
    public int insertSampleSeqRelation(SampleSeqRelation sampleSeqRelation)
    {
        return sampleSeqRelationMapper.insertSampleSeqRelation(sampleSeqRelation);
    }

    /**
     * 修改测序实验样本信息
     * 
     * @param sampleSeqRelation 测序实验样本信息
     * @return 结果
     */
    @Override
    public int updateSampleSeqRelation(SampleSeqRelation sampleSeqRelation)
    {
        return sampleSeqRelationMapper.updateSampleSeqRelation(sampleSeqRelation);
    }

    /**
     * 批量删除测序实验样本信息
     * 
     * @param sampleSeqNos 需要删除的测序实验样本信息主键
     * @return 结果
     */
    @Override
    public int deleteSampleSeqRelationBySampleSeqNos(String sampleSeqNos)
    {
        return sampleSeqRelationMapper.deleteSampleSeqRelationBySampleSeqNos(Convert.toStrArray(sampleSeqNos));
    }

    /**
     * 删除测序实验样本信息信息
     * 
     * @param sampleSeqNo 测序实验样本信息主键
     * @return 结果
     */
    @Override
    public int deleteSampleSeqRelationBySampleSeqNo(Long sampleSeqNo)
    {
        return sampleSeqRelationMapper.deleteSampleSeqRelationBySampleSeqNo(sampleSeqNo);
    }

    /**
     * 根据sampleNo和sequencingNo更新测序查询样本信息
     * 
     * @param sampleNo  sequencingNo 测序实验样本信息主键
     * @return 结果
     */
	@Override
	public SampleSeqRelation selectSampleSeqRelationBySaSe(Long sampleNo, Long sequencingNo) {
		 return sampleSeqRelationMapper.selectSampleSeqRelationBySaSe(sampleNo, sequencingNo);
	}
}
