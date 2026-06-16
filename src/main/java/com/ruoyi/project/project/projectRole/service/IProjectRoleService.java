package com.ruoyi.project.project.projectRole.service;

import java.util.List;
import com.ruoyi.project.project.projectRole.domain.ProjectRole;

/**
 * 参与人员Service接口
 * 
 * @author liyinong
 * @date 2024-08-18
 */
public interface IProjectRoleService 
{
    /**
     * 查询参与人员
     * 
     * @param id 参与人员主键
     * @return 参与人员
     */
    public ProjectRole selectProjectRoleById(Long id);

    /**
     * 查询参与人员列表
     * 
     * @param projectRole 参与人员
     * @return 参与人员集合
     */
    public List<ProjectRole> selectProjectRoleList(ProjectRole projectRole);

    /**
     * 新增参与人员
     * 
     * @param projectRole 参与人员
     * @return 结果
     */
    public int insertProjectRole(ProjectRole projectRole);

    /**
     * 修改参与人员
     * 
     * @param projectRole 参与人员
     * @return 结果
     */
    public int updateProjectRole(ProjectRole projectRole);

    /**
     * 批量删除参与人员
     * 
     * @param ids 需要删除的参与人员主键集合
     * @return 结果
     */
    public int deleteProjectRoleByIds(String ids);

    /**
     * 删除参与人员信息
     * 
     * @param id 参与人员主键
     * @return 结果
     */
    public int deleteProjectRoleById(Long id);

    /**
     * 查询项目参与人姓名
     * 
     * @param projectNo 项目主键
     * @return 用户名
     */
	public String selectUserNameByProjectNo(Long projectNo);
}
