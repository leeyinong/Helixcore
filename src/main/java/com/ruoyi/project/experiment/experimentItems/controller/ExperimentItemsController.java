package com.ruoyi.project.experiment.experimentItems.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.ruoyi.project.experiment.experimentItems.domain.ExperimentItems;
import com.ruoyi.project.experiment.experimentItems.service.IExperimentItemsService;
import com.ruoyi.project.project.projectItems.domain.ProjectItems;
import com.ruoyi.project.project.projectItems.service.IProjectItemsService;
import com.ruoyi.project.sample.sampleItems.domain.ExperSampleItems;
import com.ruoyi.project.sample.sampleItems.service.ISampleItemsService;
import com.ruoyi.project.view.sample.domain.VProjectExperimentSample;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.utils.security.ShiroUtils;
import com.ruoyi.framework.web.page.TableDataInfo;

/**
 * 实验信息Controller
 * 
 * @author liyinong
 * @date 2024-07-26
 */
@Controller
@RequestMapping("/experiment/experimentItems")
public class ExperimentItemsController extends BaseController
{
    private String prefix = "experiment/experimentItems";

    @Autowired
    private IExperimentItemsService experimentItemsService;
    
    @Autowired
    private IProjectItemsService projectItemsService;
    
    @Autowired
    private ISampleItemsService sampleItemsService;

    @RequiresPermissions("experiment:experimentItems:view")
    @GetMapping()
    public String experimentItems()
    {
        return prefix + "/experimentItems";
    }

    /**
     * 查询实验信息列表
     */
    @RequiresPermissions("experiment:experimentItems:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(ExperimentItems experimentItems)
    {
        startPage();
        List<ExperimentItems> list = experimentItemsService.selectExperimentItemsList(experimentItems);
        return getDataTable(list);
    }

    /**
     * 导出实验信息列表
     */
    @RequiresPermissions("experiment:experimentItems:export")
    @Log(title = "实验信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(ExperimentItems experimentItems)
    {
        List<ExperimentItems> list = experimentItemsService.selectExperimentItemsList(experimentItems);
        ExcelUtil<ExperimentItems> util = new ExcelUtil<ExperimentItems>(ExperimentItems.class);
        return util.exportExcel(list, "实验信息数据");
    }

    /**
     * 新增实验信息
     */
    @GetMapping("/add")
    public String add()
    {
        return prefix + "/add";
    }

    /**
     * 新增保存实验信息
     */
//    @RequiresPermissions("experiment:experimentItems:add")
    @Log(title = "实验信息", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(ExperimentItems experimentItems)
    {
    	experimentItems.setUserId(getUserId());
    	experimentItems.setDeptId(getDeptId());
        return toAjax(experimentItemsService.insertExperimentItems(experimentItems));
    }

    /**
     * 修改实验信息
     */
//    @RequiresPermissions("experiment:experimentItems:edit")
    @GetMapping("/edit/{experimentNo}")
    public String edit(@PathVariable("experimentNo") Long experimentNo, ModelMap mmap)
    {
        ExperimentItems experimentItems = experimentItemsService.selectExperimentItemsByExperimentNo(experimentNo);
        mmap.put("experimentItems", experimentItems);
        return prefix + "/edit";
    }

    /**
     * 修改保存实验信息
     */
//    @RequiresPermissions("experiment:experimentItems:edit")
    @Log(title = "实验信息", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(ExperimentItems experimentItems)
    {
        return toAjax(experimentItemsService.updateExperimentItems(experimentItems));
    }

    /**
     * 删除实验信息
     */
//    @RequiresPermissions("experiment:experimentItems:remove")
    @Log(title = "实验信息", businessType = BusinessType.DELETE)
    @PostMapping( "/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        return toAjax(experimentItemsService.deleteExperimentItemsByExperimentNos(ids));
    }
    
    /**
     * 根据projectNo查询检测详细信息
     */
    @GetMapping("/listNo/{projectNo}")
    @ResponseBody
    public TableDataInfo listNo(@PathVariable("projectNo") Long projectNo)
    {
    	List<ExperimentItems> listNo = experimentItemsService.selectExperimentItemsByProjectNo(projectNo);
    	return getDataTable(listNo);
    } 
    
    /**
     * 根据projectNo新增检测详细信息
     */

    @GetMapping("/addByProjectNo/{projectNo}")
    public String addByProjectNo(@PathVariable("projectNo") Long projectNo, ModelMap mmap)
    {
    	mmap.put("projectNo", projectNo);
        return prefix + "/addByProjectNo";
    }
    
    /**
     * 根据projectNo查看项目+实验+样本详细信息
     */

//    @GetMapping("/preview/{projectNo}")
//    public String preview(@PathVariable("projectNo") Long projectNo, ModelMap mmap)
//    {
//    	List<ProjectItems> projectItems =  projectItemsService.selectProjectItemsByProjectNo1(projectNo);
////    	List<ExperimentItems> experimentItems = experimentItemsService.selectExperimentItemsByProjectNo(projectNo);
//    	List<ExperSampleItems> experSampleItems = sampleItemsService.selectExperSampleItemsByProjectNo(projectNo);
//    	mmap.put("projectItems", projectItems);
//    	mmap.put("experSampleItems", experSampleItems);
////    	System.out.println("=========================preview==============================="+mmap);
//    	return prefix + "/preview";
//    }
    @GetMapping("/preview/{projectNo}")
    public String preview(@PathVariable("projectNo") Long projectNo, ModelMap mmap)
    {
    	List<ProjectItems> projectItems =  projectItemsService.selectProjectItemsByProjectNo1(projectNo);
//    	List<ExperimentItems> experimentItems = experimentItemsService.selectExperimentItemsByProjectNo(projectNo);
//    	List<ExperSampleItems> experSampleItems = sampleItemsService.selectExperSampleItemsByProjectNo(projectNo);
    	mmap.put("projectItems", projectItems);
    	mmap.put("projectNo11", projectNo);
//    	mmap.put("experSampleItems", experSampleItems);
//    	System.out.println("=========================preview==============================="+mmap);
    	return prefix + "/preview";
    }
    
    @GetMapping("/previewPublic/{projectNo}")
    public String previewPublic(@PathVariable("projectNo") Long projectNo, ModelMap mmap)
    {
    	List<ProjectItems> projectItems =  projectItemsService.selectProjectItemsByProjectNo1(projectNo);
//    	List<ExperimentItems> experimentItems = experimentItemsService.selectExperimentItemsByProjectNo(projectNo);
//    	List<ExperSampleItems> experSampleItems = sampleItemsService.selectExperSampleItemsByProjectNo(projectNo);
    	mmap.put("projectItems", projectItems);
    	mmap.put("projectNo11", projectNo);
    	mmap.put("projectUserId", projectItems.get(0).getUserId());
//    	mmap.put("experSampleItems", experSampleItems);
//    	System.out.println("=========================preview==============================="+mmap);
    	return prefix + "/previewPublic";
    }
    
    /**
     * 动态加载表格数据接口（GET请求）
     */
    @GetMapping("/ajaxpreview")
    @ResponseBody
    public TableDataInfo ajaxpreview(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam Long projectNo) { // 自动绑定查询参数
        
        // 分页查询
        startPage(); // 若依分页工具
        List<ExperSampleItems> list = sampleItemsService.selectExperSampleItemsByProjectNo(projectNo);
        
        return getDataTable(list); // 返回标准分页格式
    }
    
    /**
     * 根据experimentNo查看实验+样本详细信息
     */

//    @GetMapping("/previewByExperimentNo/{experimentNo}")
//    public String previewByExperimentNo(@PathVariable("experimentNo") Long experimentNo, ModelMap mmap)
//    {
//    	List<ExperSampleItems> experSampleItemsByExperimentNo = sampleItemsService.selectExperSampleItemsByExperimentNo(experimentNo);
//    	mmap.put("experSampleItems", experSampleItemsByExperimentNo);
////    	System.out.println("=========================previewByExperimentNo==============================="+mmap);
//    	return prefix + "/previewByExperimentNo";
//    }
    
    @GetMapping("/previewByExperimentNo/{experimentNo}")
    public String previewByExperimentNo(@PathVariable("experimentNo") Long experimentNo, ModelMap mmap)
    {
//    	List<ExperSampleItems> experSampleItemsByExperimentNo = sampleItemsService.selectExperSampleItemsByExperimentNo(experimentNo);
//    	mmap.put("experSampleItems", experSampleItemsByExperimentNo);
//    	System.out.println("=========================previewByExperimentNo==============================="+mmap);
    	String back1 = experimentItemsService.selectExperimentItemsByExperimentNo(experimentNo).getBack1();
    	mmap.put("experimentNo11", experimentNo);
    	mmap.put("archivedBack1", back1);
    	
    	return prefix + "/previewByExperimentNo";
    }
    
    /**
     * 动态加载表格数据接口（GET请求）
     */
    @GetMapping("/ajaxpreviewByExperimentNo")
    @ResponseBody
    public TableDataInfo ajaxpreviewByExperimentNo(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam Long experimentNo) { // 自动绑定查询参数
        
        // 分页查询
        startPage(); // 若依分页工具
        List<ExperSampleItems> list = sampleItemsService.selectExperSampleItemsByExperimentNo(experimentNo);
        
        return getDataTable(list); // 返回标准分页格式
    }
    
    /**
     * 归档样本
     */
//    @RequiresPermissions("experiment:experimentItems:archived")
    @Log(title = "实验信息", businessType = BusinessType.UPDATE)
    @PostMapping("/archived/")
    public ResponseEntity<Map<String, Object>>  archived(@RequestParam Long experimentNo) throws Exception
    {
        sampleItemsService.updateSampleItemsExperimentNo(experimentNo);
        experimentItemsService.updateExperimentBack1ByNo(experimentNo);
        boolean isArchived = sampleItemsService.updateSampleItemsExperimentNo(experimentNo)+experimentItemsService.updateExperimentBack1ByNo(experimentNo)>0;
        Map<String, Object> response = new HashMap<>();
        if (isArchived) {
            response.put("code", "SUCCESS");
            response.put("msg", "归档成功");
            return ResponseEntity.ok(response); // 使用 HttpStatus.OK 默认的 200 状态码
        } else {
            response.put("code", "ERROR");
            response.put("msg", "归档失败，请稍后重试");
            return ResponseEntity.status(400).body(response); // 返回 400 错误状态码
        }
      }
    
    /**
     * 解除归档样本
     */
//    @RequiresPermissions("experiment:experimentItems:dearchived")
    @Log(title = "实验信息", businessType = BusinessType.UPDATE)
    @PostMapping("/dearchived/")
    public ResponseEntity<Map<String, Object>>  dearchived(@RequestParam Long experimentNo) throws Exception
    {
        sampleItemsService.updateSampleItemsExperimentNo0(experimentNo);
        experimentItemsService.updateExperimentBack1ByNo0(experimentNo);
        boolean isArchived = sampleItemsService.updateSampleItemsExperimentNo0(experimentNo)+experimentItemsService.updateExperimentBack1ByNo0(experimentNo)>0;
        Map<String, Object> response = new HashMap<>();
        if (isArchived) {
            response.put("code", "SUCCESS");
            response.put("msg", "归档成功");
            return ResponseEntity.ok(response); // 使用 HttpStatus.OK 默认的 200 状态码
        } else {
            response.put("code", "ERROR");
            response.put("msg", "归档失败，请稍后重试");
            return ResponseEntity.status(400).body(response); // 返回 400 错误状态码
        }
      }
}
