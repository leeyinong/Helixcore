package com.ruoyi.project.system.process.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.project.experiment.experimentItems.domain.ExperimentItems;
import com.ruoyi.project.system.process.domain.DaProcess;

/**
 * 流程步骤Service接口
 * 
 * @author liyinong
 * @date 2025-04-02
 */
public interface IDaProcessService 
{
    /**
     * 查询流程步骤
     * 
     * @param flowNo 流程步骤主键
     * @return 流程步骤
     */
    public DaProcess selectDaProcessByFlowNo(Long flowNo);

    /**
     * 查询流程步骤列表
     * 
     * @param daProcess 流程步骤
     * @return 流程步骤集合
     */
    public List<DaProcess> selectDaProcessList(DaProcess daProcess);

    /**
     * 新增流程步骤
     * 
     * @param daProcess 流程步骤
     * @return 结果
     */
    public int insertDaProcess(DaProcess daProcess);

    /**
     * 修改流程步骤
     * 
     * @param daProcess 流程步骤
     * @return 结果
     */
    public int updateDaProcess(DaProcess daProcess);

    /**
     * 批量删除流程步骤
     * 
     * @param flowNos 需要删除的流程步骤主键集合
     * @return 结果
     */
    public int deleteDaProcessByFlowNos(String flowNos);

    /**
     * 删除流程步骤信息
     * 
     * @param flowNo 流程步骤主键
     * @return 结果
     */
    public int deleteDaProcessByFlowNo(Long flowNo);

    /**
     * 根据typeNo查询流程下的步骤信息
     */
	public List<ExperimentItems> selectDaProcessByTypeNo(Long typeNo);

    /**
     * 上传流程文件
     */
	public AjaxResult uploadProcessFile(MultipartFile file, String flowNo, String dirType);


}
