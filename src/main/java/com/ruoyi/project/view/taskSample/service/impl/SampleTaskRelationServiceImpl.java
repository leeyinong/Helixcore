package com.ruoyi.project.view.taskSample.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.project.view.taskSample.mapper.SampleTaskRelationMapper;
import com.ruoyi.project.view.taskSample.domain.SampleTaskRelation;
import com.ruoyi.project.view.taskSample.service.ISampleTaskRelationService;
import com.ruoyi.common.utils.text.Convert;

/**
 * 分析任务样本信息Service业务层处理
 * 
 * @author liyinong
 * @date 2025-04-14
 */
@Service
public class SampleTaskRelationServiceImpl implements ISampleTaskRelationService 
{
    @Autowired
    private SampleTaskRelationMapper sampleTaskRelationMapper;

    /**
     * 查询分析任务样本信息
     * 
     * @param sampleTaskNo 分析任务样本信息主键
     * @return 分析任务样本信息
     */
    @Override
    public SampleTaskRelation selectSampleTaskRelationBySampleTaskNo(Long sampleTaskNo)
    {
        return sampleTaskRelationMapper.selectSampleTaskRelationBySampleTaskNo(sampleTaskNo);
    }

    /**
     * 查询分析任务样本信息列表
     * 
     * @param sampleTaskRelation 分析任务样本信息
     * @return 分析任务样本信息
     */
    @Override
    public List<SampleTaskRelation> selectSampleTaskRelationList(SampleTaskRelation sampleTaskRelation)
    {
        return sampleTaskRelationMapper.selectSampleTaskRelationList(sampleTaskRelation);
    }

    /**
     * 新增分析任务样本信息
     * 
     * @param sampleTaskRelation 分析任务样本信息
     * @return 结果
     */
    @Override
    public int insertSampleTaskRelation(SampleTaskRelation sampleTaskRelation)
    {
        return sampleTaskRelationMapper.insertSampleTaskRelation(sampleTaskRelation);
    }

    /**
     * 修改分析任务样本信息
     * 
     * @param sampleTaskRelation 分析任务样本信息
     * @return 结果
     */
    @Override
    public int updateSampleTaskRelation(SampleTaskRelation sampleTaskRelation)
    {
        return sampleTaskRelationMapper.updateSampleTaskRelation(sampleTaskRelation);
    }

    /**
     * 批量删除分析任务样本信息
     * 
     * @param sampleTaskNos 需要删除的分析任务样本信息主键
     * @return 结果
     */
    @Override
    public int deleteSampleTaskRelationBySampleTaskNos(String sampleTaskNos)
    {
        return sampleTaskRelationMapper.deleteSampleTaskRelationBySampleTaskNos(Convert.toStrArray(sampleTaskNos));
    }

    /**
     * 删除分析任务样本信息信息
     * 
     * @param sampleTaskNo 分析任务样本信息主键
     * @return 结果
     */
    @Override
    public int deleteSampleTaskRelationBySampleTaskNo(Long sampleTaskNo)
    {
        return sampleTaskRelationMapper.deleteSampleTaskRelationBySampleTaskNo(sampleTaskNo);
    }

    /**
     * 校验样本是否还在分析任务中
     */
	@Override
	public boolean checkSamplesUsage(List<Long> sampleSeqNoList, Long analysisNo) {
		return sampleTaskRelationMapper.checkSamplesUsage(sampleSeqNoList, analysisNo);
	}
}
