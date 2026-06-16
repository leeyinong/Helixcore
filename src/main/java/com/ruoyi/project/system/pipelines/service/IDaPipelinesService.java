package com.ruoyi.project.system.pipelines.service;

import java.util.List;
import com.ruoyi.project.system.pipelines.domain.DaPipelines;

/**
 * 系统流程Service接口
 * 
 * @author liyinong
 * @date 2025-04-02
 */
public interface IDaPipelinesService 
{
    /**
     * 查询系统流程
     * 
     * @param typeNo 系统流程主键
     * @return 系统流程
     */
    public DaPipelines selectDaPipelinesByTypeNo(Long typeNo);

    /**
     * 查询系统流程列表
     * 
     * @param daPipelines 系统流程
     * @return 系统流程集合
     */
    public List<DaPipelines> selectDaPipelinesList(DaPipelines daPipelines);

    /**
     * 新增系统流程
     * 
     * @param daPipelines 系统流程
     * @return 结果
     */
    public int insertDaPipelines(DaPipelines daPipelines);

    /**
     * 修改系统流程
     * 
     * @param daPipelines 系统流程
     * @return 结果
     */
    public int updateDaPipelines(DaPipelines daPipelines);

    /**
     * 批量删除系统流程
     * 
     * @param typeNos 需要删除的系统流程主键集合
     * @return 结果
     */
    public int deleteDaPipelinesByTypeNos(String typeNos);

    /**
     * 删除系统流程信息
     * 
     * @param typeNo 系统流程主键
     * @return 结果
     */
    public int deleteDaPipelinesByTypeNo(Long typeNo);
}
