package com.ruoyi.project.analysis.analysisitems.controller;

import java.io.File;
import java.io.FileNotFoundException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.annotation.PostConstruct;
import javax.servlet.http.HttpServletRequest;

import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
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
import com.ruoyi.project.analysis.analysisitems.domain.AnalysisItems;
import com.ruoyi.project.analysis.analysisitems.service.IAnalysisItemsService;
import com.ruoyi.project.system.pipelines.domain.DaPipelines;
import com.ruoyi.project.system.pipelines.service.IDaPipelinesService;
import com.ruoyi.project.system.process.domain.DaProcess;
import com.ruoyi.project.system.process.service.IDaProcessService;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.web.page.TableDataInfo;
import org.springframework.http.MediaType;

import java.nio.charset.StandardCharsets;

/**
 * 数据分析任务Controller
 * 
 * @author liyinong
 * @date 2024-08-25
 */
@Controller
@RequestMapping("/analysis/analysisitems")
public class AnalysisItemsController extends BaseController
{
	
    @Value("${ruoyi.pipelinesroot}")
    private String baseDir;
    
    private Path BASE_DIR;
    
	private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
	
    private String prefix = "analysis/analysisitems";
    private String prefix1 = "view/sample";

    @Autowired
    private IAnalysisItemsService analysisItemsService;
    
    @Autowired
    private IDaProcessService daProcessService;
    
    @Autowired
    private IDaPipelinesService daPipelinesService;

    @RequiresPermissions("analysis:analysisitems:view")
    @GetMapping()
    public String analysisitems()
    {
        return prefix + "/analysisitems";
    }

    /**
     * 查询数据分析任务列表
     */
    @RequiresPermissions("analysis:analysisitems:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(AnalysisItems analysisItems)
    {
        startPage();
        List<AnalysisItems> list = analysisItemsService.selectAnalysisItemsList(analysisItems);
        return getDataTable(list);
    }

    /**
     * 导出数据分析任务列表
     */
    @RequiresPermissions("analysis:analysisitems:export")
    @Log(title = "数据分析任务", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(AnalysisItems analysisItems)
    {
        List<AnalysisItems> list = analysisItemsService.selectAnalysisItemsList(analysisItems);
        ExcelUtil<AnalysisItems> util = new ExcelUtil<AnalysisItems>(AnalysisItems.class);
        return util.exportExcel(list, "数据分析任务数据");
    }

    /**
     * 新增数据分析任务
     */
    @GetMapping("/add")
    public String add()
    {
        return prefix + "/add";
    }

    /**
     * 新增保存数据分析任务
     */
    @RequiresPermissions("analysis:analysisitems:add")
    @Log(title = "数据分析任务", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(AnalysisItems analysisItems)
    {
//    	Date now = new Date(); // 获取当前时间
    	analysisItems.setUserId(getUserId());
    	analysisItems.setDeptId(getDeptId());
//    	//生成分析项目编号
//    	analysisItems.setBack1(generateProjectId());
//    	analysisItems.setAnalysisDate(now);
        return toAjax(analysisItemsService.insertAnalysisItems(analysisItems));
    }

    /**
     * 修改数据分析任务
     */
    @RequiresPermissions("analysis:analysisitems:edit")
    @GetMapping("/edit/{analysisNo}")
    public String edit(@PathVariable("analysisNo") Long analysisNo, ModelMap mmap)
    {
        AnalysisItems analysisItems = analysisItemsService.selectAnalysisItemsByAnalysisNo(analysisNo);
        mmap.put("analysisItems", analysisItems);
        return prefix + "/edit";
    }

    /**
     * 修改保存数据分析任务
     */
    @RequiresPermissions("analysis:analysisitems:edit")
    @Log(title = "数据分析任务", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(AnalysisItems analysisItems)
    {
        return toAjax(analysisItemsService.updateAnalysisItems(analysisItems));
    }

    /**
     * 删除数据分析任务
     */
    @RequiresPermissions("analysis:analysisitems:remove")
    @Log(title = "数据分析任务", businessType = BusinessType.DELETE)
    @PostMapping( "/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        return toAjax(analysisItemsService.deleteAnalysisItemsByAnalysisNos(ids));
    }
    
    /**
     * 项目序列号自动生成
     */
//    private static final AtomicInteger sequence = new AtomicInteger(1);
//
//    public static synchronized String generateProjectId() {
//        String datePart = dateFormat.format(new Date());
//        int serialNumber = sequence.getAndIncrement();
//        return datePart +  "P" + formatSerialNumber(serialNumber);
//    }
//
//    private static String formatSerialNumber(int number) {
//        // 确保序列号是3位数，不足的前面补0
//        return String.format("%03d", number);
//    }
    
    
    @PostConstruct
    public void init() {
        // 初始化时标准化基础路径
        this.BASE_DIR = Paths.get(baseDir)
                .toAbsolutePath()
                .normalize();
        System.out.println("[INIT] 安全基础路径：" + BASE_DIR);
    }
    
    /**
     * 展示软件及参数列表
     * @throws Exception 
     */
    @GetMapping("/redirectToSoftwarePage")
    public String redirectToSoftwarePage(@RequestParam("typeNo") String typeNo, @RequestParam("flowNo") String flowNo, @RequestParam("analysisNum") String analysisNum,  @RequestParam("analysisNo") String analysisNo,ModelMap mmap) throws Exception
    {
        // 1.从数据库获取流程信息
    	System.out.println("typeNo"+typeNo+"flowNo"+flowNo);
        DaProcess process = daProcessService.selectDaProcessByFlowNo(Long.parseLong(flowNo));
        String jsonDir = process.getJsonPath();
        String processName = process.getFlowName();
        System.out.println("processName==============="+processName+"==================jsonDir==================="+jsonDir);
        DaPipelines pipeline = daPipelinesService.selectDaPipelinesByTypeNo(Long.parseLong(typeNo));
        String typeName = pipeline.getTypeName();
        
        // 2. 处理路径格式
        String rawPath = process.getJsonPath();
        String unifiedPath = rawPath.replace('\\', '/'); // 统一正斜杠
        System.out.println("原始路径：" + rawPath + " → 统一格式：" + unifiedPath);
        
        // 3. URL编码路径
        String encodedPath = URLEncoder.encode(unifiedPath, StandardCharsets.UTF_8.name());
        String jsonUrl = "/analysis/analysisitems/jsonFile?path=" + encodedPath;
        System.out.println("生成API地址：" + jsonUrl);
        
        // 4.添加模型数据
        mmap.put("jsonUrl", jsonUrl);
        mmap.put("typeNo", typeNo);
        mmap.put("typeName", typeName);
        mmap.put("flowNo", flowNo);
        mmap.put("processName", processName);
        mmap.put("analysisNum", analysisNum);
        mmap.put("analysisNo", analysisNo);
        System.out.println(mmap);
        return prefix1 + "/softwareParameters";
    }
    
    /**
     * JSON文件读取接口
     */
    @GetMapping("/jsonFile")
    public ResponseEntity<String> getJsonFile(
            @RequestParam String path,
            HttpServletRequest request) {

        try {
            // 1. 路径解码与标准化
            String decodedPath = URLDecoder.decode(path, StandardCharsets.UTF_8.name());
            Path requestPath = convertToSystemPath(decodedPath);
            System.out.println("请求路径解码后：" + requestPath);

            // 2. 安全校验
            if (!isSafePath(requestPath)) {
                System.err.println("[SECURITY] 非法路径访问：" + requestPath);
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Path access denied");
            }

            // 3. 查找并读取文件
            File jsonFile = findJsonFile(requestPath);
            String content = new String(Files.readAllBytes(jsonFile.toPath()), StandardCharsets.UTF_8);
            
            System.out.println("成功读取文件：" + jsonFile.getAbsolutePath());
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(content);

        } catch (FileNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("JSON file not found");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body("Server error: " + e.getMessage());
        }
    }

    // 跨平台路径转换（核心方法）
    private Path convertToSystemPath(String inputPath) {
        // 统一处理为当前系统路径格式
        return Paths.get(inputPath.replace('\\', '/'))
                .normalize()
                .toAbsolutePath();
    }

    // 安全路径校验
    private boolean isSafePath(Path targetPath) {
        return targetPath.startsWith(BASE_DIR);
    }

    // 查找目录下第一个JSON文件
    private File findJsonFile(Path dir) throws FileNotFoundException {
        File[] files = dir.toFile().listFiles((d, name) -> 
            name.toLowerCase().endsWith(".json")
        );

        if (files == null || files.length == 0) {
            throw new FileNotFoundException("No JSON files in directory: " + dir);
        }
        return files[0]; // 返回第一个找到的文件
    }
    


}
