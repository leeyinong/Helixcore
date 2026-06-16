package com.ruoyi.project.experiment.experimentItems.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.project.experiment.experimentItems.mapper.ExperimentItemsMapper;
import com.ruoyi.project.experiment.experimentItems.domain.ExperimentItems;
import com.ruoyi.project.experiment.experimentItems.service.IExperimentItemsService;
import com.ruoyi.common.utils.text.Convert;

/**
 * 实验信息Service业务层处理
 * 
 * @author liyinong
 * @date 2024-07-26
 */
@Service
public class ExperimentItemsServiceImpl implements IExperimentItemsService 
{
    @Autowired
    private ExperimentItemsMapper experimentItemsMapper;

    /**
     * 查询实验信息
     * 
     * @param experimentNo 实验信息主键
     * @return 实验信息
     */
    @Override
    public ExperimentItems selectExperimentItemsByExperimentNo(Long experimentNo)
    {
        return experimentItemsMapper.selectExperimentItemsByExperimentNo(experimentNo);
    }

    /**
     * 查询实验信息列表
     * 
     * @param experimentItems 实验信息
     * @return 实验信息
     */
    @Override
    public List<ExperimentItems> selectExperimentItemsList(ExperimentItems experimentItems)
    {
        return experimentItemsMapper.selectExperimentItemsList(experimentItems);
    }

    /**
     * 新增实验信息
     * 
     * @param experimentItems 实验信息
     * @return 结果
     */
    @Override
    public int insertExperimentItems(ExperimentItems experimentItems)
    {
        return experimentItemsMapper.insertExperimentItems(experimentItems);
    }

    /**
     * 修改实验信息
     * 
     * @param experimentItems 实验信息
     * @return 结果
     */
    @Override
    public int updateExperimentItems(ExperimentItems experimentItems)
    {
        return experimentItemsMapper.updateExperimentItems(experimentItems);
    }

    /**
     * 批量删除实验信息
     * 
     * @param experimentNos 需要删除的实验信息主键
     * @return 结果
     */
    @Override
    public int deleteExperimentItemsByExperimentNos(String experimentNos)
    {
        return experimentItemsMapper.deleteExperimentItemsByExperimentNos(Convert.toStrArray(experimentNos));
    }

    /**
     * 删除实验信息信息
     * 
     * @param experimentNo 实验信息主键
     * @return 结果
     */
    @Override
    public int deleteExperimentItemsByExperimentNo(Long experimentNo)
    {
        return experimentItemsMapper.deleteExperimentItemsByExperimentNo(experimentNo);
    }

    /**
     * 根据projectNo查询实验信息
     * 
     * @param projectNo 实验信息外键
     * @return 实验信息
     */
	@Override
	public List<ExperimentItems> selectExperimentItemsByProjectNo(Long projectNo) {
		
		return experimentItemsMapper.selectExperimentItemsByProjectNo(projectNo);	
		
	}

    /**
     * 根据experimentNo将实验置于归档状态
     * 
     * @param experimentNo 实验信息外键
     * @return 
     */
	@Override
	public int updateExperimentBack1ByNo(Long experimentNo) {
		
		return experimentItemsMapper.updateExperimentBack1ByNo(experimentNo);
		
	}

    /**
     * 根据experimentNo将实验置于未归档状态
     * 
     * @param experimentNo 实验信息外键
     * @return 
     */
	@Override
	public int updateExperimentBack1ByNo0(Long experimentNo) {
		
		return experimentItemsMapper.updateExperimentBack1ByNo0(experimentNo);
	}
}
