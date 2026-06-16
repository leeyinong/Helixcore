package com.ruoyi.project.subAnalysis.subAnalysisItems.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.project.subAnalysis.subAnalysisItems.domain.SubAnalysisItems;

/**
 * 子分析任务Mapper接口
 * 
 * @author liyinong
 * @date 2024-09-05
 */
public interface SubAnalysisItemsMapper 
{
    /**
     * 查询子分析任务
     * 
     * @param subAnalysisNo 子分析任务主键
     * @return 子分析任务
     */
    public SubAnalysisItems selectSubAnalysisItemsBySubAnalysisNo(Long subAnalysisNo);

    /**
     * 查询子分析任务列表
     * 
     * @param subAnalysisItems 子分析任务
     * @return 子分析任务集合
     */
    public List<SubAnalysisItems> selectSubAnalysisItemsList(SubAnalysisItems subAnalysisItems);

    /**
     * 新增子分析任务
     * 
     * @param subAnalysisItems 子分析任务
     * @return 结果
     */
    public int insertSubAnalysisItems(SubAnalysisItems subAnalysisItems);

    /**
     * 修改子分析任务
     * 
     * @param subAnalysisItems 子分析任务
     * @return 结果
     */
    public int updateSubAnalysisItems(SubAnalysisItems subAnalysisItems);

    /**
     * 删除子分析任务
     * 
     * @param subAnalysisNo 子分析任务主键
     * @return 结果
     */
    public int deleteSubAnalysisItemsBySubAnalysisNo(Long subAnalysisNo);

    /**
     * 批量删除子分析任务
     * 
     * @param subAnalysisNos 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteSubAnalysisItemsBySubAnalysisNos(String[] subAnalysisNos);

    /**
     * 根据analysisNo查询子分析任务列表
     * param analysisNo
     * 结果  List<SubAnalysisItems>
     */
	public List<SubAnalysisItems> selectSubAnalysisItemsListByAnalysisNo(Long analysisNo);

    /**
     * 校验子任务是否在分析项目中已存在
     */
	public int checkMethodExists(@Param("flowNo") Long flowNo,@Param("analysisNo")Long analysisNo);

    /**
     * 根据flowNo analysisNo查询子分析任务列表
     * param analysisNo
     * 结果  List<SubAnalysisItems>
     */
	public SubAnalysisItems selectSubAnalysisItemsByFlowNoAnalysisNo(@Param("flowNo") String prevFlowNoStr, @Param("analysisNo") Long analysisNo);
}
