package com.ruoyi.project.project.projectItems.service.impl;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.project.project.projectItems.mapper.ProjectItemsMapper;
import com.ruoyi.project.project.projectItems.domain.ProjectItems;
import com.ruoyi.project.project.projectItems.service.IProjectItemsService;
import com.ruoyi.project.project.projectRole.domain.ProjectRole;
import com.ruoyi.project.project.projectRole.mapper.ProjectRoleMapper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.text.Convert;
import com.ruoyi.framework.aspectj.lang.annotation.DataScope;

/**
 * 研究项目信息Service业务层处理
 * 
 * @author liyinong
 * @date 2024-07-26
 */
@Service
public class ProjectItemsServiceImpl implements IProjectItemsService 
{
    @Autowired
    private ProjectItemsMapper projectItemsMapper;
    
    @Autowired
    private ProjectRoleMapper projectRoleMapper;

    /**
     * 查询研究项目信息
     * 
     * @param projectNo 研究项目信息主键
     * @return 研究项目信息
     */
    @Override
    public ProjectItems selectProjectItemsByProjectNo(Long projectNo)
    {
        return projectItemsMapper.selectProjectItemsByProjectNo(projectNo);
    }
    

    /**
     * 查询研究项目信息列表
     * 
     * @param projectItems 研究项目信息
     * @return 研究项目信息
     */
    @Override
    @DataScope(deptAlias = "t", userAlias = "t")
    public List<ProjectItems> selectProjectItemsList(ProjectItems projectItems)
    {
        return projectItemsMapper.selectProjectItemsList(projectItems);
    }

    /**
     * 新增研究项目信息
     * 
     * @param projectItems 研究项目信息
     * @return 结果
     */
    @Override
    public int insertProjectItems(ProjectItems projectItems)
    {
    	int rows = projectItemsMapper.insertProjectItems(projectItems);
    	//新增检测信息与用户的关联
    	insertHaveRoleUser(projectItems);
        return rows;
    }

	/**
     * 修改研究项目信息
     * 
     * @param projectItems 研究项目信息
     * @return 结果
     */
    @Override
    public int updateProjectItems(ProjectItems projectItems)
    {
    	Long projectNo = projectItems.getProjectNo();
    	// 删除人员权限
    	projectRoleMapper.deleteHaveRoleUser(projectNo);
    	// 新增人员权限
    	insertHaveRoleUser(projectItems);
        return projectItemsMapper.updateProjectItems(projectItems);
    }

    /**
     * 批量删除研究项目信息
     * 
     * @param projectNos 需要删除的研究项目信息主键
     * @return 结果
     */
    @Override
    public int deleteProjectItemsByProjectNos(String projectNos)
    {
        return projectItemsMapper.deleteProjectItemsByProjectNos(Convert.toStrArray(projectNos));
    }

    /**
     * 删除研究项目信息信息
     * 
     * @param projectNo 研究项目信息主键
     * @return 结果
     */
    @Override
    public int deleteProjectItemsByProjectNo(Long projectNo)
    {
        return projectItemsMapper.deleteProjectItemsByProjectNo(projectNo);
    }
    
    /**
     * 根据projectNo查询研究项目信息
     * 
     * @param projectNo 研究项目信息主键
     * @return 研究项目信息
     */
    @Override
    public List<ProjectItems> selectProjectItemsByProjectNo1(Long projectNo)
    {
        return projectItemsMapper.selectProjectItemsByProjectNo1(projectNo);
    }
    
    /**
     * 新增项目参与人员
     * 
     * @param  
     */
    public void insertHaveRoleUser(ProjectItems projectItems){
    	Long[] posts = projectItems.getPostIds();
        if (StringUtils.isNotNull(posts))
        {
            // 新增项目参与人员
            List<ProjectRole> list = new ArrayList<ProjectRole>();
            for (Long userId : projectItems.getPostIds())
            {
            	ProjectRole pr = new ProjectRole();
            	pr.setProjectId(projectItems.getProjectNo());
            	pr.setUserId(userId);
                list.add(pr);
            }
            if (list.size() > 0)
            {
            	projectRoleMapper.batchProjectHaveRoleRelation(list);
            }
        }
    }
}
