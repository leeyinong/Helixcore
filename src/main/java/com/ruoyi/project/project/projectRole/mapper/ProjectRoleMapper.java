package com.ruoyi.project.project.projectRole.mapper;

import java.util.List;
import com.ruoyi.project.project.projectRole.domain.ProjectRole;

/**
 * 参与人员Mapper接口
 * 
 * @author liyinong
 * @date 2024-08-18
 */
public interface ProjectRoleMapper 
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
     * 删除参与人员
     * 
     * @param id 参与人员主键
     * @return 结果
     */
    public int deleteProjectRoleById(Long id);

    /**
     * 批量删除参与人员
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteProjectRoleByIds(String[] ids);

    /**
     * 批量新增检测人员信息
     * 
     * @param SubjectLeaderRelation 用户角色列表
     * @return 结果
     */
	public int batchProjectHaveRoleRelation(List<ProjectRole> list);

    /**
     * 删除项目参与人
     * 
     * @param projectNo 项目No
     * @return 结果
     */
	public void deleteHaveRoleUser(Long projectNo);

}
