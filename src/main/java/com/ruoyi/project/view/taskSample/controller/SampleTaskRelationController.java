package com.ruoyi.project.view.taskSample.controller;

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
import com.ruoyi.project.view.taskSample.domain.SampleTaskRelation;
import com.ruoyi.project.view.taskSample.service.ISampleTaskRelationService;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.web.page.TableDataInfo;

/**
 * 分析任务样本信息Controller
 * 
 * @author liyinong
 * @date 2025-04-14
 */
@Controller
@RequestMapping("/view/taskSample")
public class SampleTaskRelationController extends BaseController
{
    private String prefix = "view/taskSample";

    @Autowired
    private ISampleTaskRelationService sampleTaskRelationService;

    @RequiresPermissions("view:taskSample:view")
    @GetMapping()
    public String taskSample()
    {
        return prefix + "/taskSample";
    }

    /**
     * 查询分析任务样本信息列表
     */
    @RequiresPermissions("view:taskSample:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(SampleTaskRelation sampleTaskRelation)
    {
        startPage();
        List<SampleTaskRelation> list = sampleTaskRelationService.selectSampleTaskRelationList(sampleTaskRelation);
        return getDataTable(list);
    }

    /**
     * 导出分析任务样本信息列表
     */
    @RequiresPermissions("view:taskSample:export")
    @Log(title = "分析任务样本信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(SampleTaskRelation sampleTaskRelation)
    {
        List<SampleTaskRelation> list = sampleTaskRelationService.selectSampleTaskRelationList(sampleTaskRelation);
        ExcelUtil<SampleTaskRelation> util = new ExcelUtil<SampleTaskRelation>(SampleTaskRelation.class);
        return util.exportExcel(list, "分析任务样本信息数据");
    }

    /**
     * 新增分析任务样本信息
     */
    @GetMapping("/add")
    public String add()
    {
        return prefix + "/add";
    }

    /**
     * 新增保存分析任务样本信息
     */
    @RequiresPermissions("view:taskSample:add")
    @Log(title = "分析任务样本信息", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(SampleTaskRelation sampleTaskRelation)
    {
        return toAjax(sampleTaskRelationService.insertSampleTaskRelation(sampleTaskRelation));
    }

    /**
     * 修改分析任务样本信息
     */
    @RequiresPermissions("view:taskSample:edit")
    @GetMapping("/edit/{sampleTaskNo}")
    public String edit(@PathVariable("sampleTaskNo") Long sampleTaskNo, ModelMap mmap)
    {
        SampleTaskRelation sampleTaskRelation = sampleTaskRelationService.selectSampleTaskRelationBySampleTaskNo(sampleTaskNo);
        mmap.put("sampleTaskRelation", sampleTaskRelation);
        return prefix + "/edit";
    }

    /**
     * 修改保存分析任务样本信息
     */
    @RequiresPermissions("view:taskSample:edit")
    @Log(title = "分析任务样本信息", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(SampleTaskRelation sampleTaskRelation)
    {
        return toAjax(sampleTaskRelationService.updateSampleTaskRelation(sampleTaskRelation));
    }

    /**
     * 删除分析任务样本信息
     */
    @RequiresPermissions("view:taskSample:remove")
    @Log(title = "分析任务样本信息", businessType = BusinessType.DELETE)
    @PostMapping( "/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        return toAjax(sampleTaskRelationService.deleteSampleTaskRelationBySampleTaskNos(ids));
    }
}
