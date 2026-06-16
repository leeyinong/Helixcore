package com.ruoyi.project.project.projectItems.controller;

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
import com.ruoyi.project.project.projectItems.domain.ProjectItems;
import com.ruoyi.project.project.projectItems.service.IProjectItemsService;
import com.ruoyi.project.project.projectRole.service.IProjectRoleService;
import com.ruoyi.project.system.user.service.IUserService;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.utils.security.ShiroUtils;
import com.ruoyi.framework.web.page.TableDataInfo;

/**
 * 研究项目信息Controller
 * 
 * @author liyinong
 * @date 2024-07-26
 */
@Controller
@RequestMapping("/project/projectItems")
public class ProjectItemsController extends BaseController
{
    private String prefix = "project/projectItems";

    @Autowired
    private IProjectItemsService projectItemsService;
    
    @Autowired
    private IUserService userService;
    
    @Autowired
    private IProjectRoleService projectRoleService;
    
    @RequiresPermissions("project:projectItems:view")
    @GetMapping()
    public String projectItems()
    {
        return prefix + "/projectItems";
    }

    /**
     * 查询研究项目信息列表
     */
    @RequiresPermissions("project:projectItems:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(ProjectItems projectItems)
    {
        startPage();
        Long operId = ShiroUtils.getUserId();
        projectItems.setUserId(operId);
        List<ProjectItems> list = projectItemsService.selectProjectItemsList(projectItems);
        for (int i = 0; i < list.size(); i++) {
		String haveRole = projectRoleService.selectUserNameByProjectNo(list.get(i).getProjectNo());
		list.get(i).setHaveRole(haveRole);
        }
        return getDataTable(list);
    }

    /**
     * 导出研究项目信息列表
     */
    @RequiresPermissions("project:projectItems:export")
    @Log(title = "研究项目信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(ProjectItems projectItems)
    {
        List<ProjectItems> list = projectItemsService.selectProjectItemsList(projectItems);
        ExcelUtil<ProjectItems> util = new ExcelUtil<ProjectItems>(ProjectItems.class);
        return util.exportExcel(list, "研究项目信息数据");
    }

    /**
     * 新增研究项目信息
     */
    @GetMapping("/add")
    public String add(ModelMap mmap)
    {
        Long operId = ShiroUtils.getUserId();
        Long deptId = userService.selectUserById(operId).getDeptId();
    	mmap.put("posts",userService.selectAllUserDept(deptId));
        return prefix + "/add";
    }

    /**
     * 新增保存研究项目信息
     */
    @RequiresPermissions("project:projectItems:add")
    @Log(title = "研究项目信息", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(ProjectItems projectItems)
    {
    	
    	projectItems.setUserId(getUserId());
    	projectItems.setDeptId(getDeptId());
    	projectItems.setIspublic("FALSE");
        return toAjax(projectItemsService.insertProjectItems(projectItems));
    }

    /**
     * 修改研究项目信息
     */
    @RequiresPermissions("project:projectItems:edit")
    @GetMapping("/edit/{projectNo}")
    public String edit(@PathVariable("projectNo") Long projectNo, ModelMap mmap)
    {
        ProjectItems projectItems = projectItemsService.selectProjectItemsByProjectNo(projectNo);
        Long operId = ShiroUtils.getUserId();
        Long deptId = userService.selectUserById(operId).getDeptId();
        mmap.put("projectItems", projectItems);
        mmap.put("posts",userService.selectProjectUserByNo(projectNo,deptId));
        return prefix + "/edit";
    }

    /**
     * 修改保存研究项目信息
     */
    @RequiresPermissions("project:projectItems:edit")
    @Log(title = "研究项目信息", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(ProjectItems projectItems)
    {
        return toAjax(projectItemsService.updateProjectItems(projectItems));
    }

    /**
     * 删除研究项目信息
     */
    @RequiresPermissions("project:projectItems:remove")
    @Log(title = "研究项目信息", businessType = BusinessType.DELETE)
    @PostMapping( "/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        return toAjax(projectItemsService.deleteProjectItemsByProjectNos(ids));
    }

}
