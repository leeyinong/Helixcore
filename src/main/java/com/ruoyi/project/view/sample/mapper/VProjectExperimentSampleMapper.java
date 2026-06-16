package com.ruoyi.project.view.sample.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.project.view.sample.domain.VProjectExperimentSample;

/**
 * 项目实验样本信息Mapper接口
 * 
 * @author liyinong
 * @date 2024-08-05
 */
public interface VProjectExperimentSampleMapper 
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
     * 删除项目实验样本信息
     * 
     * @param projectNo 项目实验样本信息主键
     * @return 结果
     */
    public int deleteVProjectExperimentSampleByProjectNo(Long projectNo);

    /**
     * 批量删除项目实验样本信息
     * 
     * @param projectNos 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteVProjectExperimentSampleByProjectNos(String[] projectNos);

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
     * @param projectNos 需要添加的项目实验样本信息主键集合
     * @param sequencingNo 需要添加的项目实验样本信息测序No
     * @return 结果
     */

	public int insertSequencingItems(@Param("sampleNos") String[] sampleNos,@Param("sequencingNo") String sequencingNo);
	
    /**
     * 移出样本出测序实验
     * @param sequencingNo 
     * @param projectNos 需要添加的项目实验样本信息主键集合
     * @param sequencingNo 需要添加的项目实验样本信息测序No
     * @return 结果
     */

	public int deleteSequencingItems(@Param("sampleNos") String[] sampleNos,@Param("sequencingNo") String sequencingNo);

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
     * 添加样本至分析项目
     * @param sampleSeqNoArray  需要添加的完成测序实验样本信息主键集合
     * @param analysisNo 需要添加的项目实验样本信息测序No
     * @param EXCLUDE 
     * @param STATUS 
     * @return 结果
     */
	public int insertAnalysisItems(@Param("sampleSeqNos") String[] sampleSeqNos, @Param("analysisNo") String analysisNo, @Param("exclude")String exclude);

    /**
     * 移出样本出数据分析
     * @param analysisNo 
     * @param projectNos 需要添加的项目实验样本信息主键集合
     * @param analysisNo 需要添加的项目实验样本信息测序No
     * @return 结果
     */
	public int deleteAnalysisItems(@Param("sampleSeqNos") String[] sampleSeqNos,@Param("analysisNo") String analysisNo);

    /**
     * 根据sampleSeqNos查询添加到分析项目的测序样本
     * param sampleSeqNos
     * 结果  List<VProjectExperimentSample>
     */
	public List<VProjectExperimentSample> getSamplesBySampleSeqNos(List<Long> sampleSeqNos);

    /**
     * 根据projectNo查询公共数据信息列表
     * param projectNo
     * 结果  List<VProjectExperimentSample>
     */
	public VProjectExperimentSample selectVProjectExperimentSampleSeqListByProjectNo(Long projectNo);

    /**
     * 根据projectNo查询公共数据样本信息
     */
	public List<VProjectExperimentSample> selectVProjectExperimentSampleSeqByProjectNo(Long projectNo);

    /**
     * 根据sampleNo查询样本SOP信息
     */
	public VProjectExperimentSample selectVProjectExperimentSampleBySampleNo(Long sampleNo);

    
}
