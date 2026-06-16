package com.ruoyi.project.upload.uploadFiles.controller;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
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
import com.ruoyi.project.upload.uploadFiles.domain.UploadedFiles;
import com.ruoyi.project.upload.uploadFiles.service.IUploadedFilesService;
import com.ruoyi.project.view.seqSample.domain.SampleSeqRelation;
import com.ruoyi.project.view.seqSample.service.ISampleSeqRelationService;

import reactor.core.publisher.Mono;

import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.web.page.TableDataInfo;

/**
 * 上传文件Controller
 * 
 * @author liyinong
 * @date 2024-08-11
 */
@Controller
@RequestMapping("/upload/uploadFiles")
public class UploadedFilesController extends BaseController
{
	// 设置文件上传目录
    @Value("${ruoyi.seqroot}")
    private String ROOT_UPLOAD_DIR;
	
	private static final ObjectMapper objectMapper = new ObjectMapper();
	
    private String prefix = "upload/uploadFiles";

    @Autowired
    private IUploadedFilesService uploadedFilesService;
    
    @Autowired
    private ISampleItemsService sampleItemsService;
    
    @Autowired
    private ISampleSeqRelationService sampleSeqRelationService;

    @RequiresPermissions("upload:uploadFiles:view")
    @GetMapping()
    public String uploadFiles()
    {
        return prefix + "/uploadFiles";
    }

    /**
     * 查询上传文件列表
     */
    @RequiresPermissions("upload:uploadFiles:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(UploadedFiles uploadedFiles)
    {
        startPage();
        List<UploadedFiles> list = uploadedFilesService.selectUploadedFilesList(uploadedFiles);
        return getDataTable(list);
    }

    /**
     * 导出上传文件列表
     */
    @RequiresPermissions("upload:uploadFiles:export")
    @Log(title = "上传文件", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(UploadedFiles uploadedFiles)
    {
        List<UploadedFiles> list = uploadedFilesService.selectUploadedFilesList(uploadedFiles);
        ExcelUtil<UploadedFiles> util = new ExcelUtil<UploadedFiles>(UploadedFiles.class);
        return util.exportExcel(list, "上传文件数据");
    }

    /**
     * 新增上传文件
     */
    @GetMapping("/add")
    public String add()
    {
        return prefix + "/add";
    }

    /**
     * 新增保存上传文件
     */
    @RequiresPermissions("upload:uploadFiles:add")
    @Log(title = "上传文件", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(UploadedFiles uploadedFiles)
    {
        return toAjax(uploadedFilesService.insertUploadedFiles(uploadedFiles));
    }

    /**
     * 修改上传文件
     */
    @RequiresPermissions("upload:uploadFiles:edit")
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable("id") Long id, ModelMap mmap)
    {
        UploadedFiles uploadedFiles = uploadedFilesService.selectUploadedFilesById(id);
        mmap.put("uploadedFiles", uploadedFiles);
        return prefix + "/edit";
    }

    /**
     * 修改保存上传文件
     */
    @RequiresPermissions("upload:uploadFiles:edit")
    @Log(title = "上传文件", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(UploadedFiles uploadedFiles)
    {
        return toAjax(uploadedFilesService.updateUploadedFiles(uploadedFiles));
    }

    /**
     * 删除上传文件
     */
    @RequiresPermissions("upload:uploadFiles:remove")
    @Log(title = "上传文件", businessType = BusinessType.DELETE)
    @PostMapping( "/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        return toAjax(uploadedFilesService.deleteUploadedFilesByIds(ids));
    }
    
    /**
     * 删除上传文件R1
     */
    
    @PostMapping("/deleteR1/{sampleNo}/{sequencingNo}")
    public ResponseEntity<String> deleteR1(@PathVariable String sampleNo,@PathVariable String sequencingNo) {
    	String reads = "_R1";
    	try {
    	//删除样本表中信息
//    	SampleItems sampleItems1 = new SampleItems();
//    	sampleItems1.setSampleNo(Long.parseLong(sampleNo));
//    	sampleItems1.setFilename("");
//    	sampleItems1.setFileLocation("");
//    	sampleItemsService.updateSampleItems(sampleItems1);
    	
    	
        // 删除Linux路径下的文件
    	String path = uploadedFilesService.selectUploadedFilesBysampleNoR12(sampleNo,reads,sequencingNo);
        Path filePath = Paths.get(path);
        if (Files.exists(filePath)) {
            Files.delete(filePath);
        }
        
        SampleSeqRelation existingSampleSeqRelation = sampleSeqRelationService.selectSampleSeqRelationBySaSe(Long.parseLong(sampleNo),Long.parseLong(sequencingNo));
        if (existingSampleSeqRelation == null) {
            throw new RuntimeException("记录不存在");
        }else{
        	existingSampleSeqRelation.setR1RawName("");
        	existingSampleSeqRelation.setR1SystemName("");
        }
        sampleSeqRelationService.updateSampleSeqRelation(existingSampleSeqRelation);
    	
    	//删除文件表记录
    	uploadedFilesService.deleteUploadedFilesBysampleNoR12(sampleNo,reads,sequencingNo);
    	
        return ResponseEntity.ok("删除成功");
        } catch (Exception e) {
        // 如果在更新或删除过程中发生异常，返回错误响应
        return ResponseEntity.badRequest().body("删除失败");
    }
}
    
    
    /**
     * 删除上传文件R2
     */
    
    @PostMapping("/deleteR2/{sampleNo}/{sequencingNo}")
    public ResponseEntity<String> deleteR2(@PathVariable String sampleNo,@PathVariable String sequencingNo) {
    	String reads = "_R2";
    	try {
    	//删除样本表中信息
//    	SampleItems sampleItems2 = new SampleItems();
//    	sampleItems2.setSampleNo(Long.parseLong(sampleNo));
//    	sampleItems2.setSampleFullname("");
//    	sampleItems2.setOldSampleName("");
//    	sampleItemsService.updateSampleItems(sampleItems2);
    	
        // 删除Linux路径下的文件
    	String path = uploadedFilesService.selectUploadedFilesBysampleNoR12(sampleNo,reads,sequencingNo);
        Path filePath = Paths.get(path);
        if (Files.exists(filePath)) {
            Files.delete(filePath);
        }
        
        SampleSeqRelation existingSampleSeqRelation = sampleSeqRelationService.selectSampleSeqRelationBySaSe(Long.parseLong(sampleNo),Long.parseLong(sequencingNo));
        if (existingSampleSeqRelation == null) {
            throw new RuntimeException("记录不存在");
        }else{
        	existingSampleSeqRelation.setR2RawName("");
        	existingSampleSeqRelation.setR2SystemName("");
        }
        sampleSeqRelationService.updateSampleSeqRelation(existingSampleSeqRelation);
        
    	//删除文件表记录
    	uploadedFilesService.deleteUploadedFilesBysampleNoR12(sampleNo,reads,sequencingNo);
    	
        return ResponseEntity.ok("删除成功");
        } catch (Exception e) {
        // 如果在更新或删除过程中发生异常，返回错误响应
        return ResponseEntity.badRequest().body("删除失败");
    }
}
    
    
    @PostMapping("/upload")
    @ResponseBody
    public Mono<String> uploadFile(
            @RequestParam("sampleNo") String sampleNo,
            @RequestParam("sequencingNo") String sequencingNo,
            @RequestParam("fileType") String fileType,
            @RequestParam("file") MultipartFile file,
            @RequestParam("originalFilename") String originalFilename,
            @RequestParam("md5Code") String md5Code,
            @RequestParam(defaultValue = "0") int chunkIndex,
            @RequestParam(defaultValue = "1") int totalChunks) {
    	String extensionName = extractExtension(originalFilename);
        // 构建分片文件名和保存路径
    	
        // 获取当前日期并格式化为 yyyy-MM-dd
        LocalDate now = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String dateDir = now.format(formatter);
        // 构建日期目录的路径
        Path uploadDir = Paths.get(ROOT_UPLOAD_DIR, dateDir);
        
        // 检查目录是否存在，如果不存在则创建
        try {
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }
        } catch (IOException e) {
            return Mono.error(new RuntimeException("Failed to create upload directory.", e));
        }
        
        String chunkFileName = "chunk_" + chunkIndex;
        String fileName = sampleNo + "_" + fileType + "_" + chunkFileName;
        Path path = uploadDir.resolve(fileName);

        try {
            // 保存分片到指定目录
            if (Files.notExists(path.getParent())) {
                Files.createDirectories(path.getParent());
            }
            try (InputStream in = file.getInputStream();
                 OutputStream out = Files.newOutputStream(path)) {
                byte[] buffer = new byte[1024];
                int len;
                while ((len = in.read(buffer)) != -1) {
                    out.write(buffer, 0, len);
                }
            }

            // 检查是否所有分片都已上传
            if (chunkIndex == totalChunks - 1) {
                // 所有分片上传完毕，进行合并文件操作
                return mergeChunks(sampleNo, sequencingNo, fileType, totalChunks,dateDir,originalFilename,path,fileName,extensionName,md5Code)
                        ? Mono.just(createSuccessResponse("All chunks uploaded. File processing complete."))
                        : Mono.error(new RuntimeException("Failed to merge chunks."));
            } else {
                // 如果不是最后一个分片，返回继续上传消息
                return Mono.just(createContinueUploadResponse(chunkIndex, totalChunks));
            }
        } catch (IOException e) {
            return Mono.error(new RuntimeException("File upload failed due to an I/O error.", e));
        }
    }
    
    /**
     * 根据指定的逻辑提取文件名。
     *
     * @param fileName 原始文件名
     * @return 提取的文件名
     */
    public static String extractFileName(String filePath) {
        String fileNameWithExtension = new java.io.File(filePath).getName();
        int penultimateDotIndex = fileNameWithExtension.lastIndexOf('.');
        
        // 检查是否存在第二个'.'，如果存在，取第一个'.'之前的部分作为文件名
        if (penultimateDotIndex > 0 && fileNameWithExtension.lastIndexOf('.', penultimateDotIndex - 1) != -1) {
            return fileNameWithExtension.substring(0, fileNameWithExtension.lastIndexOf('.', penultimateDotIndex - 1));
        }
        // 否则，取最后一个'.'之前的部分作为文件名
        return fileNameWithExtension.substring(0, penultimateDotIndex);
    }
    
    /**
     * 根据指定的逻辑提取文件后缀名。
     *
     * @param fileName 原始文件名
     * @return 提取的文件后缀名
     */
    public static String extractExtension(String filePath) {
        String fileNameWithExtension = new java.io.File(filePath).getName();
        int lastDotIndex = fileNameWithExtension.lastIndexOf('.');
        
        // 检查是否存在第二个'.'，如果存在，取第二个'.'之后的部分作为后缀名
        if (lastDotIndex > 0 && fileNameWithExtension.lastIndexOf('.', lastDotIndex - 1) != -1) {
            return fileNameWithExtension.substring(fileNameWithExtension.lastIndexOf('.', lastDotIndex - 1));
        }
        // 否则，取最后一个'.'之后的部分作为后缀名
        return fileNameWithExtension.substring(lastDotIndex);
    }

    private boolean mergeChunks(String sampleNo, String sequencingNo,String fileType, int totalChunks,String dateDir, String originalFilename, Path path, String fileName, String extensionName, String md5Code) throws IOException {
    	String finalFileName = dateDir + "S" + sampleNo + "Q" + sequencingNo + fileType + extensionName;
        Path tempFile = Paths.get(ROOT_UPLOAD_DIR, dateDir, finalFileName);
        try (OutputStream out = Files.newOutputStream(tempFile, StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
            for (int i = 0; i < totalChunks; i++) {
                Path chunkPath = Paths.get(ROOT_UPLOAD_DIR, dateDir, sampleNo + "_" + fileType + "_" + "chunk_" + i);
                try (InputStream in = Files.newInputStream(chunkPath)) {
                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = in.read(buffer)) != -1) {
                        out.write(buffer, 0, len);
                    }
                }
            }
            // 清理分片文件
            for (int i = 0; i < totalChunks; i++) {
                Path chunkPath = Paths.get(ROOT_UPLOAD_DIR, dateDir, sampleNo + "_" + fileType + "_" + "chunk_" + i);
                Files.deleteIfExists(chunkPath);
            }
            
            // 计算合并后文件的MD5
            String calculatedMD5 = calculateMD5(tempFile);
            // 与前端传来的MD5进行比对
            if (!calculatedMD5.equalsIgnoreCase(md5Code)) {
                // MD5校验失败，抛出异常
                throw new RuntimeException("MD5 check failed. File integrity compromised.");
            }
	        // MD5校验成功
	        UploadedFiles uploadedFiles = new UploadedFiles();
	        Timestamp currentTimestamp = new Timestamp(System.currentTimeMillis());
	        Date currentDate = currentTimestamp;
	        uploadedFiles.setUploadTime(currentDate);
	        uploadedFiles.setSampleNo(Long.parseLong(sampleNo));
	        uploadedFiles.setSequencingNo(Long.parseLong(sequencingNo));;
	        uploadedFiles.setOriginalFilename(originalFilename);
	        uploadedFiles.setFileType(fileType);
	        uploadedFiles.setFilePath(tempFile.toString());
	        uploadedFiles.setFileName(finalFileName);
	        
	        uploadedFilesService.insertUploadedFiles(uploadedFiles);
//	        SampleItems sampleItems = new SampleItems();
//	        sampleItems.setSampleNo(Long.parseLong(sampleNo));
//	        if(fileType.equals("_R1")){
//	        	sampleItems.setFilename(originalFilename);
//	        	sampleItems.setFileLocation(finalFileName);
//	        }else{
//	        	sampleItems.setSampleFullname(originalFilename);
//	        	sampleItems.setOldSampleName(finalFileName);
//	        }
	        SampleSeqRelation existingSampleSeqRelation = sampleSeqRelationService.selectSampleSeqRelationBySaSe(Long.parseLong(sampleNo),Long.parseLong(sequencingNo));
	        if (existingSampleSeqRelation == null) {
	            throw new RuntimeException("记录不存在");
	        }
	        if(fileType.equals("_R1")){
	        	existingSampleSeqRelation.setR1RawName(originalFilename);
	        	existingSampleSeqRelation.setR1SystemName(finalFileName);
	        }else{
	        	existingSampleSeqRelation.setR2RawName(originalFilename);
	        	existingSampleSeqRelation.setR2SystemName(finalFileName);
	        }
	        sampleSeqRelationService.updateSampleSeqRelation(existingSampleSeqRelation);
	        return true; // 合并成功
        }
    }

    private String createSuccessResponse(String message) throws JsonProcessingException {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "upload_complete");
        response.put("message", message);
        return objectMapper.writeValueAsString(response);
    }

    private String createContinueUploadResponse(int currentChunk, int totalChunks) throws JsonProcessingException {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "continue_upload");
        response.put("currentChunk", currentChunk);
        response.put("totalChunks", totalChunks);
        response.put("message", "Chunk " + currentChunk + " received. Continue with the next chunk.");
        return objectMapper.writeValueAsString(response);
    }
    
    /**
     * 计算文件的MD5值
     *
     * @param file 要计算MD5的文件路径
     * @return 文件的MD5值
     * @throws IOException 如果文件读取出错
     */
    private String calculateMD5(Path file) throws IOException {
        MessageDigest md = null;
        try {
            md = MessageDigest.getInstance("MD5");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 algorithm not found", e);
        }

        try (InputStream is = Files.newInputStream(file)) {
            byte[] buffer = new byte[1024];
            int read;
            while ((read = is.read(buffer)) != -1) {
                md.update(buffer, 0, read);
            }
            byte[] digest = md.digest();
            BigInteger bigInt = new BigInteger(1, digest);
            String hashtext = bigInt.toString(16);
            while (hashtext.length() < 32) {
                hashtext = "0" + hashtext;
            }
            return hashtext;
        }
    }
}
