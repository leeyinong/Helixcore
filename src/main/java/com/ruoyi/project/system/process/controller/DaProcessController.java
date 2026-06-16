package com.ruoyi.project.system.process.controller;

import java.util.List;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.ruoyi.project.experiment.experimentItems.domain.ExperimentItems;
import com.ruoyi.project.system.process.domain.DaProcess;
import com.ruoyi.project.system.process.service.IDaProcessService;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.web.page.TableDataInfo;

/**
 * 流程步骤Controller
 * 
 * @author liyinong
 * @date 2025-04-02
 */
@Controller
@RequestMapping("/system/process")
public class DaProcessController extends BaseController
{
    private String prefix = "system/process";

    @Autowired
    private IDaProcessService daProcessService;

    @RequiresPermissions("system:process:view")
    @GetMapping()
    public String process()
    {
        return prefix + "/process";
    }

    /**
     * 查询流程步骤列表
     */
    @RequiresPermissions("system:process:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(DaProcess daProcess)
    {
        startPage();
        List<DaProcess> list = daProcessService.selectDaProcessList(daProcess);
        return getDataTable(list);
    }

    /**
     * 导出流程步骤列表
     */
    @RequiresPermissions("system:process:export")
    @Log(title = "流程步骤", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(DaProcess daProcess)
    {
        List<DaProcess> list = daProcessService.selectDaProcessList(daProcess);
        ExcelUtil<DaProcess> util = new ExcelUtil<DaProcess>(DaProcess.class);
        return util.exportExcel(list, "流程步骤数据");
    }

    /**
     * 新增流程步骤
     */
    @GetMapping("/add")
    public String add()
    {
        return prefix + "/add";
    }

    /**
     * 新增保存流程步骤
     */
    @RequiresPermissions("system:process:add")
    @Log(title = "流程步骤", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(DaProcess daProcess)
    {
        return toAjax(daProcessService.insertDaProcess(daProcess));
    }

    /**
     * 修改流程步骤
     */
    @RequiresPermissions("system:process:edit")
    @GetMapping("/edit/{flowNo}")
    public String edit(@PathVariable("flowNo") Long flowNo, ModelMap mmap)
    {
        DaProcess daProcess = daProcessService.selectDaProcessByFlowNo(flowNo);
        mmap.put("daProcess", daProcess);
        return prefix + "/edit";
    }

    /**
     * 修改保存流程步骤
     */
    @RequiresPermissions("system:process:edit")
    @Log(title = "流程步骤", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(DaProcess daProcess)
    {
        return toAjax(daProcessService.updateDaProcess(daProcess));
    }

    /**
     * 删除流程步骤
     */
    @RequiresPermissions("system:process:remove")
    @Log(title = "流程步骤", businessType = BusinessType.DELETE)
    @PostMapping( "/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        return toAjax(daProcessService.deleteDaProcessByFlowNos(ids));
    }
    
    /**
     * 根据typeNo查询流程下的步骤信息
     */
    @GetMapping("/listNo/{typeNo}")
    @ResponseBody
    public TableDataInfo listNo(@PathVariable("typeNo") Long typeNo)
    {
    	List<ExperimentItems> listNo = daProcessService.selectDaProcessByTypeNo(typeNo);
    	return getDataTable(listNo);
    } 
    
    /**
     * 根据typeNo添加流程下的步骤信息
     */
    @RequiresPermissions("system:process:addByTypeNo")
    @GetMapping("/addByTypeNo/{typeNo}")
    public String addByTypeNo(@PathVariable("typeNo") Long typeNo, ModelMap mmap)
    {
    	mmap.put("typeNo", typeNo);
        return prefix + "/addByTypeNo";
    }
    
    /**
     * 上传流程文件
     */
    @RequiresPermissions("system:process:handleUpload")
    @ResponseBody
    @PostMapping("/upload")
    public AjaxResult upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam String flowNo,
            @RequestParam String dirType) {
        return daProcessService.uploadProcessFile(file, flowNo, dirType);
    }
}
