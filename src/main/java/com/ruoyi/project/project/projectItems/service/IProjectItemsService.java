package com.ruoyi.project.project.projectItems.service;

import java.util.List;
import com.ruoyi.project.project.projectItems.domain.ProjectItems;

/**
 * 研究项目信息Service接口
 * 
 * @author liyinong
 * @date 2024-07-26
 */
public interface IProjectItemsService 
{
    /**
     * 查询研究项目信息
     * 
     * @param projectNo 研究项目信息主键
     * @return 研究项目信息
     */
    public ProjectItems selectProjectItemsByProjectNo(Long projectNo);

    /**
     * 查询研究项目信息列表
     * 
     * @param projectItems 研究项目信息
     * @return 研究项目信息集合
     */
    public List<ProjectItems> selectProjectItemsList(ProjectItems projectItems);

    /**
     * 新增研究项目信息
     * 
     * @param projectItems 研究项目信息
     * @return 结果
     */
    public int insertProjectItems(ProjectItems projectItems);

    /**
     * 修改研究项目信息
     * 
     * @param projectItems 研究项目信息
     * @return 结果
     */
    public int updateProjectItems(ProjectItems projectItems);

    /**
     * 批量删除研究项目信息
     * 
     * @param projectNos 需要删除的研究项目信息主键集合
     * @return 结果
     */
    public int deleteProjectItemsByProjectNos(String projectNos);

    /**
     * 删除研究项目信息信息
     * 
     * @param projectNo 研究项目信息主键
     * @return 结果
     */
    public int deleteProjectItemsByProjectNo(Long projectNo);
    
    /**
     * 根据projectNo查询研究项目信息
     * 
     * @param projectNo 研究项目信息主键
     * @return 研究项目信息
     */
	List<ProjectItems> selectProjectItemsByProjectNo1(Long projectNo);
}
