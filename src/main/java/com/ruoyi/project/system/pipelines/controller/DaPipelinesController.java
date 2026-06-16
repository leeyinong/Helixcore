package com.ruoyi.project.system.pipelines.controller;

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
import com.ruoyi.project.system.pipelines.domain.DaPipelines;
import com.ruoyi.project.system.pipelines.service.IDaPipelinesService;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.web.page.TableDataInfo;

/**
 * 系统流程Controller
 * 
 * @author liyinong
 * @date 2025-04-02
 */
@Controller
@RequestMapping("/system/pipelines")
public class DaPipelinesController extends BaseController
{
    private String prefix = "system/pipelines";

    @Autowired
    private IDaPipelinesService daPipelinesService;

    @RequiresPermissions("system:pipelines:view")
    @GetMapping()
    public String pipelines()
    {
        return prefix + "/pipelines";
    }

    /**
     * 查询系统流程列表
     */
    @RequiresPermissions("system:pipelines:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(DaPipelines daPipelines)
    {
        startPage();
        List<DaPipelines> list = daPipelinesService.selectDaPipelinesList(daPipelines);
        return getDataTable(list);
    }

    /**
     * 导出系统流程列表
     */
    @RequiresPermissions("system:pipelines:export")
    @Log(title = "系统流程", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(DaPipelines daPipelines)
    {
        List<DaPipelines> list = daPipelinesService.selectDaPipelinesList(daPipelines);
        ExcelUtil<DaPipelines> util = new ExcelUtil<DaPipelines>(DaPipelines.class);
        return util.exportExcel(list, "系统流程数据");
    }

    /**
     * 新增系统流程
     */
    @GetMapping("/add")
    public String add()
    {
        return prefix + "/add";
    }

    /**
     * 新增保存系统流程
     */
    @RequiresPermissions("system:pipelines:add")
    @Log(title = "系统流程", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(DaPipelines daPipelines)
    {
        return toAjax(daPipelinesService.insertDaPipelines(daPipelines));
    }

    /**
     * 修改系统流程
     */
    @RequiresPermissions("system:pipelines:edit")
    @GetMapping("/edit/{typeNo}")
    public String edit(@PathVariable("typeNo") Long typeNo, ModelMap mmap)
    {
        DaPipelines daPipelines = daPipelinesService.selectDaPipelinesByTypeNo(typeNo);
        mmap.put("daPipelines", daPipelines);
        return prefix + "/edit";
    }

    /**
     * 修改保存系统流程
     */
    @RequiresPermissions("system:pipelines:edit")
    @Log(title = "系统流程", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(DaPipelines daPipelines)
    {
        return toAjax(daPipelinesService.updateDaPipelines(daPipelines));
    }

    /**
     * 删除系统流程
     */
    @RequiresPermissions("system:pipelines:remove")
    @Log(title = "系统流程", businessType = BusinessType.DELETE)
    @PostMapping( "/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        return toAjax(daPipelinesService.deleteDaPipelinesByTypeNos(ids));
    }
}
