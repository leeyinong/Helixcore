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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.ruoyi.common.utils.security.ShiroUtils;
import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.framework.web.page.TableDataInfo;
import com.ruoyi.project.analysis.analysisitems.domain.AnalysisItems;
import com.ruoyi.project.experiment.experimentItems.domain.ExperimentItems;
import com.ruoyi.project.experiment.experimentItems.service.IExperimentItemsService;
import com.ruoyi.project.project.projectItems.domain.ProjectItems;
import com.ruoyi.project.project.projectItems.service.IProjectItemsService;
import com.ruoyi.project.sample.sampleItems.service.ISampleItemsService;
import com.ruoyi.project.view.sample.domain.VProjectExperimentSample;
import com.ruoyi.project.view.sample.service.IVProjectExperimentSampleService;
import com.ruoyi.project.view.seqSample.service.ISampleSeqRelationService;

/**
 * 公共数据Controller
 * 
 * @author liyinong
 * @date 2025-07-29
 */
@Controller
@RequestMapping("/project/publicData")
public class publicDataController extends BaseController
{
	private String prefix = "project/publicData";
	
    @Autowired
    private IProjectItemsService projectItemsService;
    
    @Autowired
    private IExperimentItemsService experimentItemsService;
    
    @Autowired
    private IVProjectExperimentSampleService vProjectExperimentSampleService;
    
    @Autowired
    private ISampleItemsService sampleItemsService;
    
    @Autowired
    private ISampleSeqRelationService sampleSeqRelationService;
    
    @GetMapping()
    public String publicData()
    {
        return prefix + "/publicData";
    }
    
    @GetMapping("/ajaxList")
    @ResponseBody
    public TableDataInfo ajaxList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            VProjectExperimentSample sampleCriteria) { 
        startPage();
        sampleCriteria.setIspublic("TRUE");
        List<VProjectExperimentSample> list = vProjectExperimentSampleService.selectVProjectExperimentSampleSeqList(sampleCriteria);
        return getDataTable(list);
    }
    
    
    /**
     * 新增公共数据
     */
    @GetMapping("/addPublic")
    public String add(ModelMap mmap)
    {
        return prefix + "/add";
    }
    
    /**
     * 新增保存公共数据
     */
    @Log(title = "公共数据", businessType = BusinessType.INSERT)
    @PostMapping("/addPublic")
    @ResponseBody
    public AjaxResult addSave(VProjectExperimentSample sampleCriteria)
    {
    	
    	sampleCriteria.setUserId(getUserId());
    	sampleCriteria.setDeptId(getDeptId());
    	sampleCriteria.setIspublic("TRUE");
        return toAjax(vProjectExperimentSampleService.insertPublicData(sampleCriteria));
    }
    
    /**
     * 修改公共数据信息
     */
    @GetMapping("/edit/{projectNo}")
    public String edit(@PathVariable("projectNo") Long projectNo, ModelMap mmap)
    {
    	VProjectExperimentSample publicData = vProjectExperimentSampleService.selectVProjectExperimentSampleSeqListByProjectNo(projectNo);
        mmap.put("publicData", publicData);
        return prefix + "/edit";
    }
    
    /**
     * 修改保存公共数据信息
     */
    @Log(title = "公共数据信息", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(VProjectExperimentSample publicData)
    {
        return toAjax(vProjectExperimentSampleService.updatePublicData(publicData));
    }
    
    /**
     * 根据projectNo查询公共数据样本信息
     */
    @GetMapping("/listNo/{projectNo}")
    @ResponseBody
    public TableDataInfo listNo(@PathVariable("projectNo") Long projectNo)
    {
    	List<VProjectExperimentSample> listNo = vProjectExperimentSampleService.selectVProjectExperimentSampleSeqByProjectNo(projectNo);
    	return getDataTable(listNo);
    } 
    
    /**
     * 根据projectNo删除公共数据信息
     */
    @Log(title = "公共数据样本信息", businessType = BusinessType.DELETE)
    @PostMapping("/remove")
    @ResponseBody
    public AjaxResult remove(@RequestParam("projectNo") Long projectNo)
    {
        return toAjax(vProjectExperimentSampleService.deleteVProjectExperimentSampleSeqByProjectNo(projectNo));
    }
    
}
