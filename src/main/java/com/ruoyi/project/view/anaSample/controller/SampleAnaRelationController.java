package com.ruoyi.project.view.anaSample.controller;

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
import com.ruoyi.project.view.anaSample.domain.SampleAnaRelation;
import com.ruoyi.project.view.anaSample.service.ISampleAnaRelationService;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.web.page.TableDataInfo;

/**
 * 分析项目样本信息Controller
 * 
 * @author liyinong
 * @date 2025-03-29
 */
@Controller
@RequestMapping("/view/anaSample")
public class SampleAnaRelationController extends BaseController
{
    private String prefix = "view/anaSample";

    @Autowired
    private ISampleAnaRelationService sampleAnaRelationService;

    @RequiresPermissions("view:anaSample:view")
    @GetMapping()
    public String anaSample()
    {
        return prefix + "/anaSample";
    }

    /**
     * 查询分析项目样本信息列表
     */
    @RequiresPermissions("view:anaSample:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(SampleAnaRelation sampleAnaRelation)
    {
        startPage();
        List<SampleAnaRelation> list = sampleAnaRelationService.selectSampleAnaRelationList(sampleAnaRelation);
        return getDataTable(list);
    }

    /**
     * 导出分析项目样本信息列表
     */
    @RequiresPermissions("view:anaSample:export")
    @Log(title = "分析项目样本信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(SampleAnaRelation sampleAnaRelation)
    {
        List<SampleAnaRelation> list = sampleAnaRelationService.selectSampleAnaRelationList(sampleAnaRelation);
        ExcelUtil<SampleAnaRelation> util = new ExcelUtil<SampleAnaRelation>(SampleAnaRelation.class);
        return util.exportExcel(list, "分析项目样本信息数据");
    }

    /**
     * 新增分析项目样本信息
     */
    @GetMapping("/add")
    public String add()
    {
        return prefix + "/add";
    }

    /**
     * 新增保存分析项目样本信息
     */
    @RequiresPermissions("view:anaSample:add")
    @Log(title = "分析项目样本信息", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(SampleAnaRelation sampleAnaRelation)
    {
        return toAjax(sampleAnaRelationService.insertSampleAnaRelation(sampleAnaRelation));
    }

    /**
     * 修改分析项目样本信息
     */
    @RequiresPermissions("view:anaSample:edit")
    @GetMapping("/edit/{sampleAnaNo}")
    public String edit(@PathVariable("sampleAnaNo") Long sampleAnaNo, ModelMap mmap)
    {
        SampleAnaRelation sampleAnaRelation = sampleAnaRelationService.selectSampleAnaRelationBySampleAnaNo(sampleAnaNo);
        mmap.put("sampleAnaRelation", sampleAnaRelation);
        return prefix + "/edit";
    }

    /**
     * 修改保存分析项目样本信息
     */
    @RequiresPermissions("view:anaSample:edit")
    @Log(title = "分析项目样本信息", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(SampleAnaRelation sampleAnaRelation)
    {
        return toAjax(sampleAnaRelationService.updateSampleAnaRelation(sampleAnaRelation));
    }

    /**
     * 删除分析项目样本信息
     */
    @RequiresPermissions("view:anaSample:remove")
    @Log(title = "分析项目样本信息", businessType = BusinessType.DELETE)
    @PostMapping( "/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        return toAjax(sampleAnaRelationService.deleteSampleAnaRelationBySampleAnaNos(ids));
    }
}
