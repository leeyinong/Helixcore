package com.ruoyi.project.sequencing.sequencingItems.controller;

import java.util.List;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.ruoyi.project.sample.sampleItems.domain.ProExperSampleItems;
import com.ruoyi.project.sample.sampleItems.service.ISampleItemsService;
import com.ruoyi.project.sequencing.sequencingItems.domain.SequencingItems;
import com.ruoyi.project.sequencing.sequencingItems.service.ISequencingItemsService;
import com.ruoyi.project.system.user.service.IUserService;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.web.page.TableDataInfo;

/**
 * 测序实验信息Controller
 * 
 * @author liyinong
 * @date 2024-08-02
 */
@Controller
@RequestMapping("/sequencing/sequencingItems")
public class SequencingItemsController extends BaseController
{
    private String prefix = "sequencing/sequencingItems";

    @Value("${dept.deptId}")
    private String DEPTID;
    
    @Autowired
    private ISequencingItemsService sequencingItemsService;

    @Autowired
    private ISampleItemsService sampleItemsService;
    
    @Autowired
    private IUserService userService;

    @RequiresPermissions("sequencing:sequencingItems:view")
    @GetMapping()
    public String sequencingItems()
    {
        return prefix + "/sequencingItems";
    }

    /**
     * 查询测序实验信息列表
     */
    @RequiresPermissions("sequencing:sequencingItems:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(SequencingItems sequencingItems)
    {
        startPage();
        List<SequencingItems> list = sequencingItemsService.selectSequencingItemsList(sequencingItems);
        return getDataTable(list);
    }

    /**
     * 导出测序实验信息列表
     */
    @RequiresPermissions("sequencing:sequencingItems:export")
    @Log(title = "测序实验信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(SequencingItems sequencingItems)
    {
        List<SequencingItems> list = sequencingItemsService.selectSequencingItemsList(sequencingItems);
        ExcelUtil<SequencingItems> util = new ExcelUtil<SequencingItems>(SequencingItems.class);
        return util.exportExcel(list, "测序实验信息数据");
    }

    /**
     * 新增测序实验信息
     */
    @GetMapping("/add")
    public String add(ModelMap mmap)
    {
    	mmap.put("posts",userService.selectAllUserByDept(Long.parseLong(DEPTID)));
        return prefix + "/add";
    }

    /**
     * 新增保存测序实验信息
     */
    @RequiresPermissions("sequencing:sequencingItems:add")
    @Log(title = "测序实验信息", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(SequencingItems sequencingItems)
    {
    	sequencingItems.setUserId(getUserId());
    	sequencingItems.setDeptId(getDeptId());
    	sequencingItems.setBack1("FALSE");
        return toAjax(sequencingItemsService.insertSequencingItems(sequencingItems));
    }

    /**
     * 修改测序实验信息
     */
    @RequiresPermissions("sequencing:sequencingItems:edit")
    @GetMapping("/edit/{sequencingNo}")
    public String edit(@PathVariable("sequencingNo") Long sequencingNo, ModelMap mmap)
    {
        SequencingItems sequencingItems = sequencingItemsService.selectSequencingItemsBySequencingNo(sequencingNo);
        mmap.put("sequencingItems", sequencingItems);
        mmap.put("posts",userService.selectAllUserByDept(Long.parseLong(DEPTID)));
        return prefix + "/edit";
    }

    /**
     * 修改保存测序实验信息
     */
    @RequiresPermissions("sequencing:sequencingItems:edit")
    @Log(title = "测序实验信息", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(SequencingItems sequencingItems)
    {
        return toAjax(sequencingItemsService.updateSequencingItems(sequencingItems));
    }

    /**
     * 删除测序实验信息
     */
    @RequiresPermissions("sequencing:sequencingItems:remove")
    @Log(title = "测序实验信息", businessType = BusinessType.DELETE)
    @PostMapping( "/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        return toAjax(sequencingItemsService.deleteSequencingItemsBySequencingNos(ids));
    }
    
    /**
     * 根据测序实验No选择样本
     */
    @GetMapping("/sampleSelect/{sequencingNo}")
    public String sampleSelect(@PathVariable("sequencingNo") Long sequencingNo, ModelMap mmap)
    {
    	List<ProExperSampleItems> proExperSampleItems = sampleItemsService.selectProExperSampleItemsBySequencingNo(sequencingNo);
    	mmap.put("proExperSampleItems", proExperSampleItems);
    	System.out.println(proExperSampleItems);
    	return prefix + "/sampleSelect";
    }
    
    /**
     * 根据测序实验No展示样本
     */
//    @PostMapping("/sampleSelect")
//    @ResponseBody
//    public TableDataInfo sampleSelect(ProExperSampleItems proExperSampleItems)
//    {
//        startPage();
//        List<ProExperSampleItems> list1 = sampleItemsService.selectProExperSampleItemsList(proExperSampleItems);
//        return getDataTable(list1);
//    }
}
