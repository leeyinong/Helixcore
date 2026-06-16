package com.ruoyi.project.project.projectRole.controller;

import java.util.List;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.ruoyi.project.project.projectRole.domain.ProjectRole;
import com.ruoyi.project.project.projectRole.service.IProjectRoleService;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.web.page.TableDataInfo;

/**
 * 参与人员Controller
 * 
 * @author liyinong
 * @date 2024-08-18
 */
@Controller
@RequestMapping("/projectRole/projectRole")
public class ProjectRoleController extends BaseController
{
    private String prefix = "projectRole/projectRole";

    @Autowired
    private IProjectRoleService projectRoleService;

    @RequiresPermissions("projectRole:projectRole:view")
    @GetMapping()
    public String projectRole()
    {
        return prefix + "/projectRole";
    }

    /**
     * 查询参与人员列表
     */
    @RequiresPermissions("projectRole:projectRole:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(ProjectRole projectRole)
    {
        startPage();
        List<ProjectRole> list = projectRoleService.selectProjectRoleList(projectRole);
        return getDataTable(list);
    }

    /**
     * 导出参与人员列表
     */
    @RequiresPermissions("projectRole:projectRole:export")
    @Log(title = "参与人员", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(ProjectRole projectRole)
    {
        List<ProjectRole> list = projectRoleService.selectProjectRoleList(projectRole);
        ExcelUtil<ProjectRole> util = new ExcelUtil<ProjectRole>(ProjectRole.class);
        return util.exportExcel(list, "参与人员数据");
    }

    /**
     * 新增参与人员
     */
    @GetMapping("/add")
    public String add()
    {
        return prefix + "/add";
    }

    /**
     * 新增保存参与人员
     */
    @RequiresPermissions("projectRole:projectRole:add")
    @Log(title = "参与人员", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(ProjectRole projectRole)
    {
        return toAjax(projectRoleService.insertProjectRole(projectRole));
    }

    /**
     * 修改参与人员
     */
    @RequiresPermissions("projectRole:projectRole:edit")
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable("id") Long id, ModelMap mmap)
    {
        ProjectRole projectRole = projectRoleService.selectProjectRoleById(id);
        mmap.put("projectRole", projectRole);
        return prefix + "/edit";
    }

    /**
     * 修改保存参与人员
     */
    @RequiresPermissions("projectRole:projectRole:edit")
    @Log(title = "参与人员", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(ProjectRole projectRole)
    {
        return toAjax(projectRoleService.updateProjectRole(projectRole));
    }

    /**
     * 删除参与人员
     */
    @RequiresPermissions("projectRole:projectRole:remove")
    @Log(title = "参与人员", businessType = BusinessType.DELETE)
    @PostMapping( "/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        return toAjax(projectRoleService.deleteProjectRoleByIds(ids));
    }
}
