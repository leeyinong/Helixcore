package com.ruoyi.project.sample.sampleItems.controller;

import java.util.List;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.ruoyi.project.sample.sampleItems.domain.SampleItems;
import com.ruoyi.project.sample.sampleItems.service.ISampleItemsService;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.web.page.TableDataInfo;

/**
 * 样本信息Controller
 * 
 * @author liyinong
 * @date 2024-07-27
 */
@Controller
@RequestMapping("/sample/sampleItems")
public class SampleItemsController extends BaseController
{
    private String prefix = "sample/sampleItems";

    @Autowired
    private ISampleItemsService sampleItemsService;

    @RequiresPermissions("sample:sampleItems:view")
    @GetMapping()
    public String sampleItems()
    {
        return prefix + "/sampleItems";
    }

    /**
     * 查询样本信息列表
     */
    @RequiresPermissions("sample:sampleItems:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(SampleItems sampleItems)
    {
        startPage();
        List<SampleItems> list = sampleItemsService.selectSampleItemsList(sampleItems);
        return getDataTable(list);
    }

    /**
     * 导出样本信息列表
     */
    @RequiresPermissions("sample:sampleItems:export")
    @Log(title = "样本信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(SampleItems sampleItems)
    {
        List<SampleItems> list = sampleItemsService.selectSampleItemsList(sampleItems);
        ExcelUtil<SampleItems> util = new ExcelUtil<SampleItems>(SampleItems.class);
        return util.exportExcel(list, "样本信息数据");
    }

    /**
     * 新增样本信息
     */
    @GetMapping("/add")
    public String add()
    {
        return prefix + "/add";
    }

    /**
     * 新增保存样本信息
     */
    @RequiresPermissions("sample:sampleItems:add")
    @Log(title = "样本信息", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(SampleItems sampleItems)
    {
        return toAjax(sampleItemsService.insertSampleItems(sampleItems));
    }

    /**
     * 修改样本信息
     */
//    @RequiresPermissions("sample:sampleItems:edit")
    @GetMapping("/edit/{sampleNo}")
    public String edit(@PathVariable("sampleNo") Long sampleNo, ModelMap mmap)
    {
        SampleItems sampleItems = sampleItemsService.selectSampleItemsBySampleNo(sampleNo);
        mmap.put("sampleItems", sampleItems);
        return prefix + "/edit";
    }

    /**
     * 修改保存样本信息
     */
//    @RequiresPermissions("sample:sampleItems:edit")
    @Log(title = "样本信息", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(SampleItems sampleItems)
    {
        return toAjax(sampleItemsService.updateSampleItems(sampleItems));
    }

    /**
     * 删除样本信息
     */
//    @RequiresPermissions("sample:sampleItems:remove")
    @Log(title = "样本信息", businessType = BusinessType.DELETE)
    @PostMapping( "/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        return toAjax(sampleItemsService.deleteSampleItemsBySampleNos(ids));
    }
    
    /**
     * 导入excel表设计
     */
    @GetMapping("/importTemplate")
    @ResponseBody
    public AjaxResult importTemplate()
    {
        ExcelUtil<SampleItems> util = new ExcelUtil<SampleItems>(SampleItems.class);
        return util.importTemplateExcel("样本数据");
    }
    
    /**
     * 导入excel表
     */
    @Log(title = "样本信息Excel导入", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    @ResponseBody
    public AjaxResult importData(MultipartFile file, boolean updateSupport,@RequestParam Long experimentNo) throws Exception
    {
        ExcelUtil<SampleItems> util = new ExcelUtil<SampleItems>(SampleItems.class);
        List<SampleItems> sampleItems = util.importExcel(file.getInputStream());
        String message = sampleItemsService.importTestedSample(sampleItems, updateSupport,experimentNo);
        return AjaxResult.success(message);
    }
    
    /**
     * 根据sampleNo查询样本信息列表
     */
    @GetMapping("/listBySampleNo/{sampleNo}")
    public String listBySampleNo(@PathVariable("sampleNo") Long sampleNo, ModelMap mmap)
    {
        SampleItems sampleItems = sampleItemsService.selectSampleItemsBySampleNo(sampleNo);
        mmap.put("sampleItems", sampleItems);
        return prefix + "/listBySampleNo";
    }
}
