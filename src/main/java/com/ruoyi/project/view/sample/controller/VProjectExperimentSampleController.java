package com.ruoyi.project.view.sample.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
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
import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.ruoyi.project.analysis.analysisitems.domain.AnalysisItems;
import com.ruoyi.project.analysis.analysisitems.service.IAnalysisItemsService;
import com.ruoyi.project.sample.sampleItems.domain.AnalysisRequestDTO;
import com.ruoyi.project.sample.sampleItems.domain.ExperSampleItems;
import com.ruoyi.project.sample.sampleItems.service.ISampleItemsService;
import com.ruoyi.project.sequencing.sequencingItems.service.ISequencingItemsService;
import com.ruoyi.project.subAnalysis.subAnalysisItems.domain.SubAnalysisItems;
import com.ruoyi.project.subAnalysis.subAnalysisItems.service.ISubAnalysisItemsService;
import com.ruoyi.project.view.sample.domain.VProjectExperimentSample;
import com.ruoyi.project.view.sample.service.IVProjectExperimentSampleService;
import com.ruoyi.project.view.seqSample.domain.SampleSeqRelation;
import com.ruoyi.project.view.seqSample.service.ISampleSeqRelationService;
import com.ruoyi.project.view.taskSample.service.ISampleTaskRelationService;
import com.ruoyi.project.view.taskSample.service.impl.SampleTaskRelationServiceImpl;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.utils.security.ShiroUtils;
import com.ruoyi.framework.web.page.TableDataInfo;

/**
 * 项目实验样本信息Controller
 * 
 * @author liyinong
 * @date 2024-08-05
 */
@Controller
@RequestMapping("/view/sample")
public class VProjectExperimentSampleController extends BaseController
{
    private String prefix = "view/sample";

    @Autowired
    private IVProjectExperimentSampleService vProjectExperimentSampleService;
    
    @Autowired
    private ISubAnalysisItemsService subAnalysisItemsService;
    
    @Autowired
    private IAnalysisItemsService analysisItemsService;
    
    @Autowired
    private ISampleTaskRelationService sampleTaskRelationService;
    
    @Autowired
    private ISequencingItemsService sequencingItemsService;
    
    @Autowired
    private ISampleSeqRelationService sampleSeqRelationService;
    
    @Autowired
    private ISampleItemsService sampleItemsService;
    
    @RequiresPermissions("view:sample:view")
    @GetMapping()
    public String sample()
    {
        return prefix + "/sample";
    }

    /**
     * 查询项目实验样本信息列表
     */
    @RequiresPermissions("view:sample:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(VProjectExperimentSample vProjectExperimentSample)
    {
        startPage();
        List<VProjectExperimentSample> list = vProjectExperimentSampleService.selectVProjectExperimentSampleList(vProjectExperimentSample);
        return getDataTable(list);
    }
    
    /**
     * 根据sequencingNo查询项目实验样本信息列表
     * param sequencingNo
     * 结果  List<VProjectExperimentSample>
     */
    @GetMapping("/list1")
    public String list1(    @RequestParam(defaultValue = "1") Integer pageNum,
    	                    @RequestParam(defaultValue = "10") Integer pageSize,
    	                    @RequestParam Long sequencingNo, 
    	                    ModelMap mmap)
    {
//        startPage();
//        VProjectExperimentSample sampleCriteria = new VProjectExperimentSample();
//        sampleCriteria.setSequencingNo(sequencingNo);
//        Long operId = ShiroUtils.getUserId();
//        sampleCriteria.setUserId(operId);
//        List<VProjectExperimentSample> list1 = vProjectExperimentSampleService.selectVProjectExperimentSampleList1(sampleCriteria);
//        mmap.put("list1", list1);
        mmap.put("sequencingNo", sequencingNo);
        return prefix + "/view1";
    }
    
    /**
     * 动态数据接口（返回JSON）
     */
    @GetMapping("/ajaxList")
    @ResponseBody
    public TableDataInfo ajaxList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam Long sequencingNo,
            VProjectExperimentSample sampleCriteria) { // 方法参数开始
        
        // 设置操作人ID
        sampleCriteria.setUserId(ShiroUtils.getUserId());
        
        // 设置测序编号
        sampleCriteria.setSequencingNo(sequencingNo);

        // 分页查询
        startPage(); // 若依分页工具
        List<VProjectExperimentSample> list = vProjectExperimentSampleService.selectVProjectExperimentSampleList1(sampleCriteria);
        
        return getDataTable(list); // 返回标准格式
    } // 方法结束
    

    /**
     * 根据sequencingNo查询已添加项目实验样本信息列表
     * param sequencingNo
     * 结果  List<VProjectExperimentSample>
     */
    @GetMapping("/list2")
    public String list2(@RequestParam Long sequencingNo, ModelMap mmap)
    {
//        startPage();
//        VProjectExperimentSample sampleCriteria = new VProjectExperimentSample();
//        sampleCriteria.setSequencingNo(sequencingNo);
//        List<VProjectExperimentSample> list2 = vProjectExperimentSampleService.selectVProjectExperimentSampleList2(sampleCriteria);
//        mmap.put("list2", list2);
        mmap.put("sequencingNo", sequencingNo);
        String sequencingType = sequencingItemsService.selectSequencingItemsBySequencingNo(sequencingNo).getSequencingType();
        mmap.put("sequencingType", sequencingType);
        return prefix + "/view2";
    }
    
    /**
     * 动态数据接口（返回JSON）
     */
    @GetMapping("/ajaxList2")
    @ResponseBody
    public TableDataInfo ajaxList2(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam Long sequencingNo,
            VProjectExperimentSample sampleCriteria) { // 方法参数开始
        
        // 设置操作人ID
        sampleCriteria.setUserId(ShiroUtils.getUserId());
        
        // 设置测序编号
        sampleCriteria.setSequencingNo(sequencingNo);

        // 分页查询
        startPage(); // 若依分页工具
        List<VProjectExperimentSample> list = vProjectExperimentSampleService.selectVProjectExperimentSampleList2(sampleCriteria);
        return getDataTable(list); // 返回标准格式
    } // 方法结束
    
    
    /**
     * 根据sequencingNo查询已添加项目实验样本信息列表
     * param sequencingNo
     * 结果  List<VProjectExperimentSample>
     */
    @GetMapping("/list8")
    public String list8(@RequestParam Long sequencingNo, ModelMap mmap)
    {
        mmap.put("sequencingNo", sequencingNo);
        String sequencingType = sequencingItemsService.selectSequencingItemsBySequencingNo(sequencingNo).getSequencingType();
        mmap.put("sequencingType", sequencingType);
        return prefix + "/view8";
    }
    
    /**
     * 动态数据接口（返回JSON）
     */
    @GetMapping("/ajaxList8")
    @ResponseBody
    public TableDataInfo ajaxList8(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam Long sequencingNo,
            VProjectExperimentSample sampleCriteria) { // 方法参数开始
        
        // 设置操作人ID
        sampleCriteria.setUserId(ShiroUtils.getUserId());
        
        // 设置测序编号
        sampleCriteria.setSequencingNo(sequencingNo);

        // 分页查询
        startPage(); // 若依分页工具
        List<VProjectExperimentSample> list = vProjectExperimentSampleService.selectVProjectExperimentSampleList2(sampleCriteria);
        return getDataTable(list); // 返回标准格式
    } // 方法结束
    
    
    /**
     * 根据analysisNo查询项目实验样本信息列表
     * param analysisNo
     * 结果  List<VProjectExperimentSample>
     */
    @GetMapping("/list3")
    public String list3(    @RequestParam Long analysisNo, 
    	                    ModelMap mmap)
    {
//        startPage();
//        VProjectExperimentSample sampleCriteria = new VProjectExperimentSample();
//        sampleCriteria.setAnalysisNo(analysisNo);
//        Long operId = ShiroUtils.getUserId();
//        sampleCriteria.setUserId(operId);
//        List<VProjectExperimentSample> list3 = vProjectExperimentSampleService.selectVProjectExperimentSampleList3(sampleCriteria);
//        mmap.put("list3", list3);
        mmap.put("analysisNo", analysisNo);
        return prefix + "/view3";
    }
    
    /**
     * 动态加载表格数据接口（GET请求）
     */
    @GetMapping("/ajaxList3")
    @ResponseBody
    public TableDataInfo ajaxList3(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam Long analysisNo,
            VProjectExperimentSample sampleCriteria) { // 自动绑定查询参数
        
        // 设置操作人ID和analysisNo
        sampleCriteria.setUserId(ShiroUtils.getUserId());
        sampleCriteria.setAnalysisNo(analysisNo);

        // 分页查询
        startPage(); // 若依分页工具
        List<VProjectExperimentSample> list = vProjectExperimentSampleService.selectVProjectExperimentSampleList3(sampleCriteria);
        
        return getDataTable(list); // 返回标准分页格式
    }
    
    /**
     * 根据analysisNo查询已添加分析任务样本信息列表
     * param analysisNo
     * 结果  List<VProjectExperimentSample>
     */
    @GetMapping("/list4")
    public String list4(@RequestParam Long analysisNo, ModelMap mmap)
    {
//        startPage();
//        VProjectExperimentSample sampleCriteria = new VProjectExperimentSample();
//        sampleCriteria.setAnalysisNo(analysisNo);
//        List<VProjectExperimentSample> list4 = vProjectExperimentSampleService.selectVProjectExperimentSampleList4(sampleCriteria);
//        mmap.put("list4", list4);
        mmap.put("analysisNo", analysisNo);
        return prefix + "/view4";
    }
    
    /**
     * 动态加载表格数据接口（GET请求）
     */
    @GetMapping("/ajaxList4")
    @ResponseBody
    public TableDataInfo ajaxList4(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String order,
            @RequestParam Long analysisNo,
            VProjectExperimentSample sampleCriteria) { // 自动绑定查询参数
        
        // 设置操作人ID和analysisNo
        sampleCriteria.setUserId(ShiroUtils.getUserId());
        sampleCriteria.setAnalysisNo(analysisNo);

        // 分页查询
        startPage();
        if (StringUtils.isNotBlank(sort) && StringUtils.isNotBlank(order)) {
            String orderBy = sort + " " + order;
            PageHelper.orderBy(orderBy); 
        }
        List<VProjectExperimentSample> list = vProjectExperimentSampleService.selectVProjectExperimentSampleList4(sampleCriteria);
        
        return getDataTable(list); // 返回标准分页格式
    }
    
    /**
     * 根据analysisNo查询子分析任务列表
     * param analysisNo
     * 结果  List<SubAnalysisItems>
     */
    @GetMapping("/list5")
    public String list5(@RequestParam Long analysisNo, ModelMap mmap)
    {
//        startPage();
    	VProjectExperimentSample sampleCriteria = new VProjectExperimentSample();
    	sampleCriteria.setAnalysisNo(analysisNo);
//    	List<SubAnalysisItems> list5 = subAnalysisItemsService.selectSubAnalysisItemsListByAnalysisNo(analysisNo);
    	List<AnalysisItems> list6 = analysisItemsService.selectAnalysisItemsListByAnalysisNo(analysisNo);
    	List<VProjectExperimentSample> list7 = vProjectExperimentSampleService.selectVProjectExperimentSampleList4(sampleCriteria);
//        mmap.put("list5", list5);
        mmap.put("list6", list6);
        mmap.put("list7", list7);
        mmap.put("analysisNo", analysisNo);
        return prefix + "/view5";
    }
    
    /**
     * 动态加载表格数据接口（GET请求）
     */
    @GetMapping("/ajaxList5")
    @ResponseBody
    public TableDataInfo ajaxList5(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam Long analysisNo,
            SubAnalysisItems subAnalysisItems) { // 自动绑定查询参数
        
        // 设置操作人ID和analysisNo
    	subAnalysisItems.setAnalysisNo(analysisNo);

        // 分页查询
        startPage(); // 若依分页工具
        List<SubAnalysisItems> list = subAnalysisItemsService.selectSubAnalysisItemsList(subAnalysisItems);
        
        return getDataTable(list); // 返回标准分页格式
    }


    /**
     * 导出项目实验样本信息列表
     */
    @RequiresPermissions("view:sample:export")
    @Log(title = "项目实验样本信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(VProjectExperimentSample vProjectExperimentSample)
    {
        List<VProjectExperimentSample> list = vProjectExperimentSampleService.selectVProjectExperimentSampleList(vProjectExperimentSample);
        ExcelUtil<VProjectExperimentSample> util = new ExcelUtil<VProjectExperimentSample>(VProjectExperimentSample.class);
        return util.exportExcel(list, "项目实验样本信息数据");
    }

    /**
     * 新增项目实验样本信息
     */
    @GetMapping("/add")
    public String add()
    {
        return prefix + "/add";
    }

    /**
     * 新增保存项目实验样本信息
     */
    @RequiresPermissions("view:sample:add")
    @Log(title = "项目实验样本信息", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(VProjectExperimentSample vProjectExperimentSample)
    {
        return toAjax(vProjectExperimentSampleService.insertVProjectExperimentSample(vProjectExperimentSample));
    }

    /**
     * 修改项目实验样本信息
     */
    @RequiresPermissions("view:sample:edit")
    @GetMapping("/edit/{projectNo}")
    public String edit(@PathVariable("projectNo") Long projectNo, ModelMap mmap)
    {
        VProjectExperimentSample vProjectExperimentSample = vProjectExperimentSampleService.selectVProjectExperimentSampleByProjectNo(projectNo);
        mmap.put("vProjectExperimentSample", vProjectExperimentSample);
        return prefix + "/edit";
    }

    /**
     * 修改保存项目实验样本信息
     */
    @RequiresPermissions("view:sample:edit")
    @Log(title = "项目实验样本信息", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(VProjectExperimentSample vProjectExperimentSample)
    {
        return toAjax(vProjectExperimentSampleService.updateVProjectExperimentSample(vProjectExperimentSample));
    }

    /**
     * 删除项目实验样本信息
     */
    @RequiresPermissions("view:sample:remove")
    @Log(title = "项目实验样本信息", businessType = BusinessType.DELETE)
    @PostMapping( "/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        return toAjax(vProjectExperimentSampleService.deleteVProjectExperimentSampleByProjectNos(ids));
    }
    
    /**
     * 添加样本至测序实验
     */
    @PostMapping( "/selectAll")
    @ResponseBody
    public AjaxResult selectAll(String sampleNos,String sequencingNo)
    {
        return toAjax(vProjectExperimentSampleService.insertSequencingItems(sampleNos,sequencingNo));
    }
    
    /**
     * 添加公共数据样本至测序实验
     */
    @PostMapping("/selectAllPublic")
    @ResponseBody
    public AjaxResult selectAllPublic(
        @RequestParam("experimentNo") String experimentNo,  
        @RequestParam("sequencingNo") String sequencingNo
    ) {
    	List<ExperSampleItems> experSampleItems = sampleItemsService.selectExperSampleItemsByExperimentNo(Long.parseLong(experimentNo));
        if (experSampleItems == null || experSampleItems.isEmpty()) {
            return AjaxResult.error("无可用样本数据");
        }
        String sampleNos = experSampleItems.stream()
                .map(ExperSampleItems::getSampleNo)
                .filter(Objects::nonNull) 
                .map(String::valueOf)
                .filter(sampleNo -> {
                    // 校验是否已存在：不存在才保留
                    return sampleSeqRelationService.selectSampleSeqRelationBySaSe(Long.parseLong(sampleNo), Long.parseLong(sequencingNo)) == null;
                })
                .collect(Collectors.joining(",")); 
        // 如果所有样本都已存在，sampleNos 可能为空字符串
        if (sampleNos.isEmpty()) {
            return AjaxResult.error("所有样本均已与该测序编号关联");
        }
        return toAjax(vProjectExperimentSampleService.insertSequencingItems(sampleNos, sequencingNo));
    }
    
    /**
     * 添加样本至数据分析
     */
    @PostMapping( "/selectAllAna")
    @ResponseBody
    public AjaxResult selectAllAna(String sampleSeqs,String analysisNo)
    {
        return toAjax(vProjectExperimentSampleService.insertAnalysisItems(sampleSeqs,analysisNo));
    }
    
    
    /**
     * 移除样本出测序实验
     */
    @PostMapping( "/removeSamples")
    @ResponseBody
    public AjaxResult removeSamples(String sampleNos,String sequencingNo)
    {
        return toAjax(vProjectExperimentSampleService.deleteSequencingItems(sampleNos,sequencingNo));
    }
    
    /**
     * 删除样本出数据分析
     */
    @PostMapping( "/removeSamplesAna")
    @ResponseBody
    public AjaxResult removeSamplesAna(String sampleSeqNos,String analysisNo)
    {
        return toAjax(vProjectExperimentSampleService.deleteAnalysisItems(sampleSeqNos,analysisNo));
    }
    
    /**
     * 移除样本出数据分析
     */
    @PostMapping( "/exclude")
    @ResponseBody
    public AjaxResult exclude(String sampleSeqNos,String analysisNo)
    {
        return toAjax(vProjectExperimentSampleService.excludeAnalysisItems(sampleSeqNos,analysisNo));
    }
    
    /**
     * 解除移除样本出数据分析
     */
    @PostMapping( "/include")
    @ResponseBody
    public AjaxResult include(String sampleSeqNos,String analysisNo)
    {
        return toAjax(vProjectExperimentSampleService.includeAnalysisItems(sampleSeqNos,analysisNo));
    }
    
    /**
     * 下游分析重新编组
     */
    @PostMapping( "/editGroup")
    @ResponseBody
    public AjaxResult editGroup(String sampleSeqNos,String analysisNo,String groupName)
    {
        return toAjax(vProjectExperimentSampleService.updateDownGroup(sampleSeqNos,analysisNo,groupName));
    }
    
    /**
     * 校验样本是否还在分析任务中
     */
    @PostMapping("/checkSamplesUsage")
    @ResponseBody
    public AjaxResult checkSamplesUsage(
        @RequestParam String sampleSeqNos, 
        @RequestParam Long analysisNo) {
        
        List<Long> sampleSeqNoList = Arrays.stream(sampleSeqNos.split(","))
            .map(Long::parseLong)
            .collect(Collectors.toList());

        boolean hasUsage = sampleTaskRelationService.checkSamplesUsage(sampleSeqNoList, analysisNo);
        System.out.println("检测是否有样本在分析任务中hasUsage===================="+hasUsage);
        return AjaxResult.success().put("hasUsage", hasUsage);
    }
    
}
