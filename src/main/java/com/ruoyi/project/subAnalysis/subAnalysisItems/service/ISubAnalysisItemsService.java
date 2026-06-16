package com.ruoyi.project.subAnalysis.subAnalysisItems.service;

import java.io.IOException;
import java.util.List;

import com.ruoyi.project.subAnalysis.subAnalysisItems.domain.InvalidSample;
import com.ruoyi.project.subAnalysis.subAnalysisItems.domain.SubAnalysisItems;
import com.ruoyi.project.subAnalysis.subAnalysisItems.domain.ValidationResult;

/**
 * 子分析任务Service接口
 * 
 * @author liyinong
 * @date 2024-09-05
 */
public interface ISubAnalysisItemsService 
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
     * 批量删除子分析任务
     * 
     * @param subAnalysisNos 需要删除的子分析任务主键集合
     * @return 结果
     */
    public int deleteSubAnalysisItemsBySubAnalysisNos(String subAnalysisNos);

    /**
     * 删除子分析任务信息
     * 
     * @param subAnalysisNo 子分析任务主键
     * @return 结果
     */
    public int deleteSubAnalysisItemsBySubAnalysisNo(Long subAnalysisNo);
    
    /**
     * 根据analysisNo查询子分析任务列表
     * param analysisNo
     * 结果  List<SubAnalysisItems>
     */
	public List<SubAnalysisItems> selectSubAnalysisItemsListByAnalysisNo(Long analysisNo);

    /**
     * 根据subAnalysisNo执行对应的脚本
     * param subAnalysisNo
     * 结果  List<SubAnalysisItems>
     * @param tmpFile 
     */
	public void performAnalysis(String subAnalysisNo, String tmpFile);

	ValidationResult validateBeforeExecution(String subAnalysisNo) throws IOException;
    /**
     * 校验是否存在后续步骤
     * @param subAnalysisNo 任务号
     * @param currentScript 当前步骤编号（如"01"）
     */
	public boolean checkNextStepsExist(String subAnalysisNo);

    /**
     * 校验子任务是否在分析项目中已存在
     */
	public boolean checkMethodExists(String flowNo,String analysisNo);
    /**
     * 同步样本数据到样本任务关联表
     */
	public void syncTaskSamples(String subAnalysisNo);
    /**
     * 生成临时文件执行
     * @throws IOException 
     */

	public String generateInputFile(List<InvalidSample> pendingSamples, String subAnalysisNo);

    /**
     * 根据当前步骤获取他的前置步骤的任务No
     *  
     */
	public String getPreviousSubAnalysisNo(String subAnalysisNo);

}
