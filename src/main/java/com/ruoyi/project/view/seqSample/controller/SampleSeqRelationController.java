package com.ruoyi.project.view.seqSample.controller;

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
import com.ruoyi.project.view.seqSample.domain.SampleSeqRelation;
import com.ruoyi.project.view.seqSample.service.ISampleSeqRelationService;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.web.page.TableDataInfo;

/**
 * 测序实验样本信息Controller
 * 
 * @author liyinong
 * @date 2025-04-11
 */
@Controller
@RequestMapping("/view/seqSample")
public class SampleSeqRelationController extends BaseController
{
    private String prefix = "view/seqSample";

    @Autowired
    private ISampleSeqRelationService sampleSeqRelationService;

    @RequiresPermissions("view:seqSample:view")
    @GetMapping()
    public String seqSample()
    {
        return prefix + "/seqSample";
    }

    /**
     * 查询测序实验样本信息列表
     */
    @RequiresPermissions("view:seqSample:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(SampleSeqRelation sampleSeqRelation)
    {
        startPage();
        List<SampleSeqRelation> list = sampleSeqRelationService.selectSampleSeqRelationList(sampleSeqRelation);
        return getDataTable(list);
    }

    /**
     * 导出测序实验样本信息列表
     */
    @RequiresPermissions("view:seqSample:export")
    @Log(title = "测序实验样本信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(SampleSeqRelation sampleSeqRelation)
    {
        List<SampleSeqRelation> list = sampleSeqRelationService.selectSampleSeqRelationList(sampleSeqRelation);
        ExcelUtil<SampleSeqRelation> util = new ExcelUtil<SampleSeqRelation>(SampleSeqRelation.class);
        return util.exportExcel(list, "测序实验样本信息数据");
    }

    /**
     * 新增测序实验样本信息
     */
    @GetMapping("/add")
    public String add()
    {
        return prefix + "/add";
    }

    /**
     * 新增保存测序实验样本信息
     */
    @RequiresPermissions("view:seqSample:add")
    @Log(title = "测序实验样本信息", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(SampleSeqRelation sampleSeqRelation)
    {
        return toAjax(sampleSeqRelationService.insertSampleSeqRelation(sampleSeqRelation));
    }

    /**
     * 修改测序实验样本信息
     */
    @RequiresPermissions("view:seqSample:edit")
    @GetMapping("/edit/{sampleSeqNo}")
    public String edit(@PathVariable("sampleSeqNo") Long sampleSeqNo, ModelMap mmap)
    {
        SampleSeqRelation sampleSeqRelation = sampleSeqRelationService.selectSampleSeqRelationBySampleSeqNo(sampleSeqNo);
        mmap.put("sampleSeqRelation", sampleSeqRelation);
        return prefix + "/edit";
    }

    /**
     * 修改保存测序实验样本信息
     */
    @RequiresPermissions("view:seqSample:edit")
    @Log(title = "测序实验样本信息", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(SampleSeqRelation sampleSeqRelation)
    {
        return toAjax(sampleSeqRelationService.updateSampleSeqRelation(sampleSeqRelation));
    }

    /**
     * 删除测序实验样本信息
     */
    @RequiresPermissions("view:seqSample:remove")
    @Log(title = "测序实验样本信息", businessType = BusinessType.DELETE)
    @PostMapping( "/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        return toAjax(sampleSeqRelationService.deleteSampleSeqRelationBySampleSeqNos(ids));
    }
}
