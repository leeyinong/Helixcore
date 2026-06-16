package com.ruoyi.project.subAnalysis.subAnalysisItems.controller;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.ruoyi.project.subAnalysis.subAnalysisItems.domain.InvalidSample;
import com.ruoyi.project.subAnalysis.subAnalysisItems.domain.SubAnalysisItems;
import com.ruoyi.project.subAnalysis.subAnalysisItems.domain.ValidationResult;
import com.ruoyi.project.subAnalysis.subAnalysisItems.service.ISubAnalysisItemsService;
import com.ruoyi.project.subAnalysis.subAnalysisItems.service.impl.AnalysisException;
import com.ruoyi.project.subAnalysis.subAnalysisItems.service.impl.AnalysisValidator;
import com.ruoyi.project.subAnalysis.subAnalysisItems.service.impl.PreconditionException;
import com.ruoyi.project.subAnalysis.subAnalysisItems.service.impl.SseEventManager;
import com.ruoyi.project.system.pipelines.service.IDaPipelinesService;
import com.ruoyi.project.system.process.domain.DaProcess;
import com.ruoyi.project.system.process.service.IDaProcessService;
import com.ruoyi.project.view.sample.domain.VProjectExperimentSample;

import lombok.extern.slf4j.Slf4j;

import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.web.page.TableDataInfo;

/**
 * 子分析任务Controller
 * 
 * @author liyinong
 * @date 2024-09-05
 */
@Slf4j
@Controller
@RequestMapping("/subAnalysis/subAnalysisItems")
public class SubAnalysisItemsController extends BaseController
{
    private String prefix = "subAnalysis/subAnalysisItems";
    
    private static final String STATUS_VALIDATION_FAILED = "3";

    @Autowired
    private ISubAnalysisItemsService subAnalysisItemsService;
    
    @Autowired
    private SseEventManager sseEventManager;
    
    @Autowired
    private IDaProcessService daProcessService;
    
    @Autowired
    private AnalysisValidator validator;

//    @RequiresPermissions("subAnalysis:subAnalysisItems:view")
    @GetMapping()
    public String subAnalysisItems()
    {
        return prefix + "/subAnalysisItems";
    }

    /**
     * 查询子分析任务列表
     */
//    @RequiresPermissions("subAnalysis:subAnalysisItems:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(SubAnalysisItems subAnalysisItems)
    {
        startPage();
        List<SubAnalysisItems> list = subAnalysisItemsService.selectSubAnalysisItemsList(subAnalysisItems);
        return getDataTable(list);
    }

    /**
     * 导出子分析任务列表
     */
//    @RequiresPermissions("subAnalysis:subAnalysisItems:export")
    @Log(title = "子分析任务", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(SubAnalysisItems subAnalysisItems)
    {
        List<SubAnalysisItems> list = subAnalysisItemsService.selectSubAnalysisItemsList(subAnalysisItems);
        ExcelUtil<SubAnalysisItems> util = new ExcelUtil<SubAnalysisItems>(SubAnalysisItems.class);
        return util.exportExcel(list, "子分析任务数据");
    }

    /**
     * 新增子分析任务
     */
    @GetMapping("/add")
    public String add()
    {
        return prefix + "/add";
    }

    /**
     * 新增保存子分析任务
     */
//    @RequiresPermissions("subAnalysis:subAnalysisItems:add")
    @Log(title = "子分析任务", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(SubAnalysisItems subAnalysisItems)
    {
        return toAjax(subAnalysisItemsService.insertSubAnalysisItems(subAnalysisItems));
    }

    /**
     * 修改子分析任务
     */
//    @RequiresPermissions("subAnalysis:subAnalysisItems:edit")
    @GetMapping("/edit/{subAnalysisNo}")
    public String edit(@PathVariable("subAnalysisNo") Long subAnalysisNo, ModelMap mmap)
    {
        SubAnalysisItems subAnalysisItems = subAnalysisItemsService.selectSubAnalysisItemsBySubAnalysisNo(subAnalysisNo);
        mmap.put("subAnalysisItems", subAnalysisItems);
        return prefix + "/edit";
    }

    /**
     * 修改保存子分析任务
     */
//    @RequiresPermissions("subAnalysis:subAnalysisItems:edit")
    @Log(title = "子分析任务", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(SubAnalysisItems subAnalysisItems)
    {
        return toAjax(subAnalysisItemsService.updateSubAnalysisItems(subAnalysisItems));
    }

    /**
     * 删除子分析任务
     */
//    @RequiresPermissions("subAnalysis:subAnalysisItems:remove")
    @Log(title = "子分析任务", businessType = BusinessType.DELETE)
    @PostMapping( "/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        return toAjax(subAnalysisItemsService.deleteSubAnalysisItemsBySubAnalysisNos(ids));
    }
    
    /**
     * 校验子任务是否在分析项目中已存在
     */
    @PostMapping("/checkMethodExists")
    @ResponseBody
    public Map<String, Boolean> checkMethodExists(
        @RequestParam String flowNo,
        @RequestParam String analysisNo) {

        boolean exists = subAnalysisItemsService.checkMethodExists(
            flowNo,
            analysisNo
        );
        return Collections.singletonMap("exists", exists);
    }    
    
    /**
     * 提交分析任务选择，新建子分析任务
     */
    @PostMapping("/submitSelection")
    @ResponseBody
    public AjaxResult submitSelection(@RequestBody Map<String, Object> params)
    {
    	SubAnalysisItems subAnalysisItems = new SubAnalysisItems();
        String analysisNum = (String) params.get("analysisNum");
        String analysisNo = (String) params.get("analysisNo");
        String typeName = (String) params.get("typeName");
        String processName = (String) params.get("processName");
        String flowNo = (String) params.get("flowNo");
        DaProcess process = daProcessService.selectDaProcessByFlowNo(Long.parseLong(flowNo));
        
        subAnalysisItems.setAnalysisNo(Long.parseLong(analysisNo));
        subAnalysisItems.setBack1(typeName);
        subAnalysisItems.setBack2(processName);
        subAnalysisItems.setAnalysisProName(analysisNum);
        subAnalysisItems.setScript(process.getBack2());
//        subAnalysisItems.setBack4(flowNo);
        subAnalysisItems.setFlowNo(Long.parseLong(flowNo));
        
        return toAjax(subAnalysisItemsService.insertSubAnalysisItems(subAnalysisItems));
    }
    
    // 添加订阅端点，前端收到状态刷新
    @GetMapping("/status/{subAnalysisNo}")
    public SseEmitter subscribe(@PathVariable String subAnalysisNo) {
        return sseEventManager.subscribe(subAnalysisNo);
    }
    
    /**
     * 运行子分析任务
     * 1.先判断任务是哪种类型（解析json数据）
     * 2.调用执行python脚本（使用conda环境）
     */
    @PostMapping("/runScript/{subAnalysisNo}")
    public ResponseEntity<?> executeAnalysis(@PathVariable String subAnalysisNo) {
        System.out.println("[请求接收] POST /runScript/" + subAnalysisNo);
        try {
            // 1. 数据同步,同步当前步骤和前置步骤的任务样本数据
//        	String preSubAnalysisNo =  subAnalysisItemsService.getPreviousSubAnalysisNo(subAnalysisNo);
//        	System.out.println("[数据同步] 检查上一步骤的数据同步，上一步骤任务No: " + preSubAnalysisNo);
//            // 1.1 同步前置步骤（如果存在）
//            if (preSubAnalysisNo != null && !preSubAnalysisNo.isEmpty()) {
//                System.out.println("[数据同步] 发现前置步骤，开始同步: " + preSubAnalysisNo);
//                subAnalysisItemsService.syncTaskSamples(preSubAnalysisNo);
//            } else {
//                System.out.println("[数据同步] 无前置步骤，跳过同步");
//            }
            // 1. 同步当前步骤
        	System.out.println("[数据同步] 开始同步样本数据: " + subAnalysisNo);
            subAnalysisItemsService.syncTaskSamples(subAnalysisNo);

            // 2. 执行校验
            System.out.println("[前置校验] 启动步骤依赖校验: " + subAnalysisNo);
            ValidationResult result = subAnalysisItemsService.validateBeforeExecution(subAnalysisNo);

            // 3. 处理不同结果
            if (!result.isValidatePassed()) {
                // 前置步骤未完成（412状态码）
                return ResponseEntity.status(HttpStatus.PRECONDITION_FAILED)
                    .body(AjaxResult.error(result.getMessage(), result.getPendingSamples()));
            }

            if (result.isAllCompleted()) {
                // 所有样本已完成（200成功）
                return ResponseEntity.ok(AjaxResult.success(result.getMessage()));
            } else {
                String tmpFile = subAnalysisItemsService.generateInputFile(result.getPendingSamples(),subAnalysisNo);
                subAnalysisItemsService.performAnalysis(subAnalysisNo,tmpFile);
                return ResponseEntity.ok(AjaxResult.success("任务已完成", tmpFile));
            }

        } catch (NumberFormatException e) {
            // 参数格式错误（400状态码）
            return ResponseEntity.badRequest()
                .body(AjaxResult.error("子分析编号格式错误"));  
        } catch (AnalysisException e) {
            System.err.println("[业务异常] " + e.getMessage());
            return ResponseEntity.status(e.getHttpStatus())
                .body(AjaxResult.error(e.getMessage()));
        } catch (PreconditionException e) {
            // 全局异常处理器已处理
            throw e;
        } catch (Exception e) {
            System.err.println("[系统异常] 任务处理失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                .body(AjaxResult.error("系统繁忙，请稍后再试"));
        }
    }
}
