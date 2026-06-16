package com.ruoyi.project.project.projectRole.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.project.project.projectRole.mapper.ProjectRoleMapper;
import com.ruoyi.project.project.projectRole.domain.ProjectRole;
import com.ruoyi.project.project.projectRole.service.IProjectRoleService;
import com.ruoyi.project.system.user.domain.User;
import com.ruoyi.project.system.user.mapper.UserMapper;
import com.ruoyi.common.utils.text.Convert;

/**
 * 参与人员Service业务层处理
 * 
 * @author liyinong
 * @date 2024-08-18
 */
@Service
public class ProjectRoleServiceImpl implements IProjectRoleService 
{
    @Autowired
    private ProjectRoleMapper projectRoleMapper;
    
    @Autowired
    private UserMapper userMapper;

    /**
     * 查询参与人员
     * 
     * @param id 参与人员主键
     * @return 参与人员
     */
    @Override
    public ProjectRole selectProjectRoleById(Long id)
    {
        return projectRoleMapper.selectProjectRoleById(id);
    }

    /**
     * 查询参与人员列表
     * 
     * @param projectRole 参与人员
     * @return 参与人员
     */
    @Override
    public List<ProjectRole> selectProjectRoleList(ProjectRole projectRole)
    {
        return projectRoleMapper.selectProjectRoleList(projectRole);
    }

    /**
     * 新增参与人员
     * 
     * @param projectRole 参与人员
     * @return 结果
     */
    @Override
    public int insertProjectRole(ProjectRole projectRole)
    {
        return projectRoleMapper.insertProjectRole(projectRole);
    }

    /**
     * 修改参与人员
     * 
     * @param projectRole 参与人员
     * @return 结果
     */
    @Override
    public int updateProjectRole(ProjectRole projectRole)
    {
        return projectRoleMapper.updateProjectRole(projectRole);
    }

    /**
     * 批量删除参与人员
     * 
     * @param ids 需要删除的参与人员主键
     * @return 结果
     */
    @Override
    public int deleteProjectRoleByIds(String ids)
    {
        return projectRoleMapper.deleteProjectRoleByIds(Convert.toStrArray(ids));
    }

    /**
     * 删除参与人员信息
     * 
     * @param id 参与人员主键
     * @return 结果
     */
    @Override
    public int deleteProjectRoleById(Long id)
    {
        return projectRoleMapper.deleteProjectRoleById(id);
    }

    /**
     * 查询项目参与人姓名
     * 
     * @param projectNo 项目主键
     * @return 用户名
     */
	@Override
	public String selectUserNameByProjectNo(Long projectNo) {
		// TODO Auto-generated method stub
		String name = null;
    	List<User> userPosts = userMapper.selectUserNamesByProjectNo(projectNo);
    	if(!userPosts.isEmpty()){
        	 name = userPosts.get(0).getUserName();
    	}
		return name;
	}
}
