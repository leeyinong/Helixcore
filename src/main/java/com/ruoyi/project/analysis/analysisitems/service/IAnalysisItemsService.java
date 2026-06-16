package com.ruoyi.project.analysis.analysisitems.service;

import java.util.List;
import com.ruoyi.project.analysis.analysisitems.domain.AnalysisItems;

/**
 * 数据分析任务Service接口
 * 
 * @author liyinong
 * @date 2024-08-25
 */
public interface IAnalysisItemsService 
{
    /**
     * 查询数据分析任务
     * 
     * @param analysisNo 数据分析任务主键
     * @return 数据分析任务
     */
    public AnalysisItems selectAnalysisItemsByAnalysisNo(Long analysisNo);

    /**
     * 查询数据分析任务列表
     * 
     * @param analysisItems 数据分析任务
     * @return 数据分析任务集合
     */
    public List<AnalysisItems> selectAnalysisItemsList(AnalysisItems analysisItems);

    /**
     * 新增数据分析任务
     * 
     * @param analysisItems 数据分析任务
     * @return 结果
     */
    public int insertAnalysisItems(AnalysisItems analysisItems);

    /**
     * 修改数据分析任务
     * 
     * @param analysisItems 数据分析任务
     * @return 结果
     */
    public int updateAnalysisItems(AnalysisItems analysisItems);

    /**
     * 批量删除数据分析任务
     * 
     * @param analysisNos 需要删除的数据分析任务主键集合
     * @return 结果
     */
    public int deleteAnalysisItemsByAnalysisNos(String analysisNos);

    /**
     * 删除数据分析任务信息
     * 
     * @param analysisNo 数据分析任务主键
     * @return 结果
     */
    public int deleteAnalysisItemsByAnalysisNo(Long analysisNo);

    /**
     * 根据analysisNo查询子分析任务列表
     * param analysisNo
     * 结果  List<AnalysisItems>
     */
	public List<AnalysisItems> selectAnalysisItemsListByAnalysisNo(Long analysisNo);
}
