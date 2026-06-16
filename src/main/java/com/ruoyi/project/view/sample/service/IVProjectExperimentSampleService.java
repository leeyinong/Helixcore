package com.ruoyi.project.view.sample.service;

import java.util.List;

import com.ruoyi.project.sample.sampleItems.domain.AnalysisRequestDTO;
import com.ruoyi.project.view.sample.domain.VProjectExperimentSample;

/**
 * 项目实验样本信息Service接口
 * 
 * @author liyinong
 * @date 2024-08-05
 */
public interface IVProjectExperimentSampleService 
{
    /**
     * 查询项目实验样本信息
     * 
     * @param projectNo 项目实验样本信息主键
     * @return 项目实验样本信息
     */
    public VProjectExperimentSample selectVProjectExperimentSampleByProjectNo(Long projectNo);

    /**
     * 查询项目实验样本信息列表
     * 
     * @param vProjectExperimentSample 项目实验样本信息
     * @return 项目实验样本信息集合
     */
    public List<VProjectExperimentSample> selectVProjectExperimentSampleList(VProjectExperimentSample vProjectExperimentSample);

    /**
     * 新增项目实验样本信息
     * 
     * @param vProjectExperimentSample 项目实验样本信息
     * @return 结果
     */
    public int insertVProjectExperimentSample(VProjectExperimentSample vProjectExperimentSample);

    /**
     * 修改项目实验样本信息
     * 
     * @param vProjectExperimentSample 项目实验样本信息
     * @return 结果
     */
    public int updateVProjectExperimentSample(VProjectExperimentSample vProjectExperimentSample);

    /**
     * 批量删除项目实验样本信息
     * 
     * @param projectNos 需要删除的项目实验样本信息主键集合
     * @return 结果
     */
    public int deleteVProjectExperimentSampleByProjectNos(String projectNos);

    /**
     * 删除项目实验样本信息信息
     * 
     * @param projectNo 项目实验样本信息主键
     * @return 结果
     */
    public int deleteVProjectExperimentSampleByProjectNo(Long projectNo);

    /**
     * 根据sequencingNo查询项目实验样本信息列表
     * param sequencingNo
     * 结果  List<VProjectExperimentSample>
     */
	public List<VProjectExperimentSample> selectVProjectExperimentSampleList1(String sequencingNo);
	
    /**
     * 根据sequencingNo查询项目实验样本信息列表
     * param sequencingNo
     * 结果  List<VProjectExperimentSample>
     */

	public List<VProjectExperimentSample> selectVProjectExperimentSampleList1(VProjectExperimentSample sampleCriteria);

	
    /**
     * 根据是否为公共数据查询项目实验样本信息视图列表
     * param ispublic
     * 结果  List<VProjectExperimentSample>
     */

	public List<VProjectExperimentSample> selectVProjectExperimentSampleSeqList(VProjectExperimentSample sampleCriteria);
	
    /**
     * 根据sequencingNo查询已添加项目实验样本信息列表
     * param sequencingNo
     * 结果  List<VProjectExperimentSample>
     */

	public List<VProjectExperimentSample> selectVProjectExperimentSampleList2(VProjectExperimentSample sampleCriteria);
	
    /**
     * 添加样本至测序实验
     * @param sequencingNo 
     * @param projectNos 需要添加的项目实验样本信息主键集合
     * @param sequencingNo 需要添加的项目实验样本信息测序No
     * @return 结果
     */

	public int insertSequencingItems(String sampleNos, String sequencingNo);

    /**
     * 移出样本出测序实验
     * @param sequencingNo 
     * @param projectNos 需要添加的项目实验样本信息主键集合
     * @param sequencingNo 需要添加的项目实验样本信息测序No
     * @return 结果
     */
	public int deleteSequencingItems(String sampleNos, String sequencingNo);

    /**
     * 根据analysisNo查询已添加项目实验样本信息列表
     * param analysisNo
     * 结果  List<VProjectExperimentSample>
     */
	public List<VProjectExperimentSample> selectVProjectExperimentSampleList3(VProjectExperimentSample sampleCriteria);
	
    /**
     * 根据sequencingNo查询已添加项目实验样本信息列表
     * param sequencingNo
     * 结果  List<VProjectExperimentSample>
     */

	public List<VProjectExperimentSample> selectVProjectExperimentSampleList4(VProjectExperimentSample sampleCriteria);

    /**
     * 添加样本至 数据分析
     * @param analysisNo 
     * @param projectNos 需要添加的项目实验样本信息主键集合
     * @param analysisNo 需要添加的项目实验样本信息测序No
     * @return 结果
     */
	public int insertAnalysisItems(String sampleSeqs, String analysisNo);

    /**
     * 删除样本出数据分析
     * @param analysisNo 
     * @param projectNos 需要添加的项目实验样本信息主键集合
     * @param analysisNo 需要添加的项目实验样本信息测序No
     * @return 结果
     */
	public int deleteAnalysisItems(String sampleSeqNos, String analysisNo);
	
    /**
     * 下游分析重新编组
     */
	public int updateDownGroup(String sampleSeqNos, String analysisNo,String groupName);
	
    /**
     * 移出样本出数据分析
     * @param analysisNo 
     * @param projectNos 需要添加的项目实验样本信息主键集合
     * @param analysisNo 需要添加的项目实验样本信息测序No
     * @return 结果
     */
	public int excludeAnalysisItems(String sampleSeqNos, String analysisNo);
	
    /**
     * 解除移除样本出测序分析
     */
	public int includeAnalysisItems(String sampleSeqNos, String analysisNo);

    /**
     * 新增保存公共数据
     */
	public int insertPublicData(VProjectExperimentSample sampleCriteria);

    /**
     * 修改公共数据信息
     */
	public VProjectExperimentSample selectVProjectExperimentSampleSeqListByProjectNo(Long projectNo);
	
    /**
     * 修改保存公共数据信息
     */
	public int updatePublicData(VProjectExperimentSample publicData);

    /**
     * 根据projectNo查询公共数据样本信息
     */
	public List<VProjectExperimentSample> selectVProjectExperimentSampleSeqByProjectNo(Long projectNo);

    /**
     * 根据projectNo删除公共数据样本信息
     */
	public int deleteVProjectExperimentSampleSeqByProjectNo(Long projectNo);

}
