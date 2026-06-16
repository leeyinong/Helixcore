package com.ruoyi.project.project.projectItems.mapper;

import java.util.List;
import com.ruoyi.project.project.projectItems.domain.ProjectItems;

/**
 * 研究项目信息Mapper接口
 * 
 * @author liyinong
 * @date 2024-07-26
 */
public interface ProjectItemsMapper 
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
     * 删除研究项目信息
     * 
     * @param projectNo 研究项目信息主键
     * @return 结果
     */
    public int deleteProjectItemsByProjectNo(Long projectNo);

    /**
     * 批量删除研究项目信息
     * 
     * @param projectNos 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteProjectItemsByProjectNos(String[] projectNos);

    /**
     * 根据projectNo查询研究项目信息
     * 
     * @param projectNo 研究项目信息主键
     * @return 研究项目信息
     */
	public List<ProjectItems> selectProjectItemsByProjectNo1(Long projectNo);
}
