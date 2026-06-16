package com.ruoyi.project.system.process.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.project.experiment.experimentItems.domain.ExperimentItems;
import com.ruoyi.project.system.process.domain.DaProcess;

/**
 * 流程步骤Mapper接口
 * 
 * @author liyinong
 * @date 2025-04-02
 */
public interface DaProcessMapper 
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
     * 删除流程步骤
     * 
     * @param flowNo 流程步骤主键
     * @return 结果
     */
    public int deleteDaProcessByFlowNo(Long flowNo);

    /**
     * 批量删除流程步骤
     * 
     * @param flowNos 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteDaProcessByFlowNos(String[] flowNos);

    /**
     * 根据typeNo查询流程下的步骤信息
     */
	public List<ExperimentItems> selectDaProcessByTypeNo(Long typeNo);
	
    /**
     * 获取所有前置步骤
     */
	public List<Long> selectDependenciesByflowNo(@Param("flowNo") Long flowNo);
}
