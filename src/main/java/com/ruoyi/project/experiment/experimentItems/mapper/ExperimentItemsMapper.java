package com.ruoyi.project.experiment.experimentItems.mapper;

import java.util.List;
import com.ruoyi.project.experiment.experimentItems.domain.ExperimentItems;

/**
 * 实验信息Mapper接口
 * 
 * @author liyinong
 * @date 2024-07-26
 */
public interface ExperimentItemsMapper 
{
    /**
     * 查询实验信息
     * 
     * @param experimentNo 实验信息主键
     * @return 实验信息
     */
    public ExperimentItems selectExperimentItemsByExperimentNo(Long experimentNo);

    /**
     * 查询实验信息列表
     * 
     * @param experimentItems 实验信息
     * @return 实验信息集合
     */
    public List<ExperimentItems> selectExperimentItemsList(ExperimentItems experimentItems);

    /**
     * 新增实验信息
     * 
     * @param experimentItems 实验信息
     * @return 结果
     */
    public int insertExperimentItems(ExperimentItems experimentItems);

    /**
     * 修改实验信息
     * 
     * @param experimentItems 实验信息
     * @return 结果
     */
    public int updateExperimentItems(ExperimentItems experimentItems);

    /**
     * 删除实验信息
     * 
     * @param experimentNo 实验信息主键
     * @return 结果
     */
    public int deleteExperimentItemsByExperimentNo(Long experimentNo);

    /**
     * 批量删除实验信息
     * 
     * @param experimentNos 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteExperimentItemsByExperimentNos(String[] experimentNos);

    /**
     * 根据projectNo查询实验信息
     * 
     * @param projectNo 实验信息外键
     * @return 实验信息
     */
	public List<ExperimentItems> selectExperimentItemsByProjectNo(Long projectNo);

    /**
     * 根据experimentNo将实验置于归档状态
     * 
     * @param experimentNo 实验信息外键
     * @return 
     */
	public int updateExperimentBack1ByNo(Long experimentNo);

    /**
     * 根据experimentNo将实验置于未归档状态
     * 
     * @param experimentNo 实验信息外键
     * @return 
     */
	public int updateExperimentBack1ByNo0(Long experimentNo);
}
