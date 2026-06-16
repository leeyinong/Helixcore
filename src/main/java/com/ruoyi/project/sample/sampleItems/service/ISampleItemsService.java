package com.ruoyi.project.sample.sampleItems.service;

import java.util.List;

import com.ruoyi.project.sample.sampleItems.domain.ExperSampleItems;
import com.ruoyi.project.sample.sampleItems.domain.ProExperSampleItems;
import com.ruoyi.project.sample.sampleItems.domain.SampleItems;

/**
 * 样本信息Service接口
 * 
 * @author liyinong
 * @date 2024-07-27
 */
public interface ISampleItemsService 
{
    /**
     * 查询样本信息
     * 
     * @param sampleNo 样本信息主键
     * @return 样本信息
     */
    public SampleItems selectSampleItemsBySampleNo(Long sampleNo);

    /**
     * 查询样本信息列表
     * 
     * @param sampleItems 样本信息
     * @return 样本信息集合
     */
    public List<SampleItems> selectSampleItemsList(SampleItems sampleItems);

    /**
     * 新增样本信息
     * 
     * @param sampleItems 样本信息
     * @return 结果
     */
    public int insertSampleItems(SampleItems sampleItems);

    /**
     * 修改样本信息
     * 
     * @param sampleItems 样本信息
     * @return 结果
     */
    public int updateSampleItems(SampleItems sampleItems);

    /**
     * 批量删除样本信息
     * 
     * @param sampleNos 需要删除的样本信息主键集合
     * @return 结果
     */
    public int deleteSampleItemsBySampleNos(String sampleNos);

    /**
     * 删除样本信息信息
     * 
     * @param sampleNo 样本信息主键
     * @return 结果
     */
    public int deleteSampleItemsBySampleNo(Long sampleNo);

    /**
     * 根据projectId查询样本信息
     * 
     * @param sampleNo 样本信息主键
     * @return 样本信息
     */    
	public List<SampleItems> selectSampleItemsProjectNo(Long projectNo);

    /**
     * 根据projectNo查看项目+实验+样本详细信息
     */
	public List<ExperSampleItems> selectExperSampleItemsByProjectNo(Long projectNo);

    /**
     * 导入样本数据
     * 
     * @param SampleItems 用户数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @return 结果
     */
	public String importTestedSample(List<SampleItems> sampleItems, boolean updateSupport, Long experimentNo);

    /**
     * 根据experimentNo查看实验+样本详细信息
     */
	public List<ExperSampleItems> selectExperSampleItemsByExperimentNo(Long experimentNo);

    /**
     * 归档样本
     * @param experimentNo 实验信息外键experimentNo
     * @param sampleItemsService 
     * @return 成功信息
     * 
     */
	public int updateSampleItemsExperimentNo(Long experimentNo);

    /**
     * 解除归档样本
     * @param experimentNo 实验信息外键experimentNo
     * @param sampleItemsService 
     * @return 成功信息
     * 
     */
	public int updateSampleItemsExperimentNo0(Long experimentNo);
	
    /**
     * 根据测序实验No选择样本
     * @param sequencingNo 测序实验编号sequencingNo
     * @return ProExperSampleItems
     * 
     */

	public List<ProExperSampleItems> selectProExperSampleItemsBySequencingNo(Long sequencingNo);

    /**
     * 根据测序实验No展示样本
     * @param sequencingNo 测序实验编号sequencingNo
     * @return ProExperSampleItems
     * 
     */
	public List<ProExperSampleItems> selectProExperSampleItemsList(ProExperSampleItems proExperSampleItems);
}
