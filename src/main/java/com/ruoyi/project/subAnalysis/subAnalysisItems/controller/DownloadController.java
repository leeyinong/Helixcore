package com.ruoyi.project.subAnalysis.subAnalysisItems.controller;


import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.project.analysis.analysisitems.mapper.AnalysisItemsMapper;
import com.ruoyi.project.subAnalysis.subAnalysisItems.domain.SubAnalysisItems;
import com.ruoyi.project.subAnalysis.subAnalysisItems.mapper.SubAnalysisItemsMapper;
import com.ruoyi.project.subAnalysis.subAnalysisItems.service.ISubAnalysisItemsService;
import com.ruoyi.project.subAnalysis.subAnalysisItems.service.impl.SubAnalysisItemsServiceImpl;
import com.ruoyi.project.view.taskSample.mapper.SampleTaskRelationMapper;

import java.io.*;
import java.net.MalformedURLException;
import java.net.URLEncoder;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@RestController
@RequestMapping("/subAnalysis/downLoad")
public class DownloadController {
    @Autowired
    private SubAnalysisItemsMapper subAnalysisItemsMapper;
    
    @Autowired
    private AnalysisItemsMapper analysisItemsMapper;
    
    @Autowired
    private SampleTaskRelationMapper sampleTaskRelationMapper;
    
    @Autowired
    private SubAnalysisItemsServiceImpl subAnalysisItemsService;

    private String getFilePathFromSubAnalysisNo(String subAnalysisNo) {
        // 确定文件路径
        String path = subAnalysisItemsMapper.selectSubAnalysisItemsBySubAnalysisNo(Long.parseLong(subAnalysisNo)).getSubAnsisPath();
        String fullPath = new File(path, "download").getPath();
        return fullPath;
    }
    
    private String getFileNameFromSubAnalysisNo(String subAnalysisNo) {
        // 确定文件路径
        String name = subAnalysisItemsMapper.selectSubAnalysisItemsBySubAnalysisNo(Long.parseLong(subAnalysisNo)).getBack3();
        return name;
    }

    @GetMapping("/downLoad/{subAnalysisNo}")
    public ResponseEntity<?> downloadFile(@PathVariable String subAnalysisNo) {
        String filePath = getFilePathFromSubAnalysisNo(subAnalysisNo);
        String fileName = getFileNameFromSubAnalysisNo(subAnalysisNo);
        System.out.println("下载文件子项目号=====================" + subAnalysisNo + "======================下载文件路径====================" + 
        filePath +  "======================文件名====================" + fileName);
        File file = new File(filePath);

        if (file.exists()) {
            try {
                String zipFileName = fileName + ".zip";
                File zipFile = File.createTempFile("archive_", ".zip");
                createZipFile(file, zipFile, file.getName());
                String encodedFileName = URLEncoder.encode(zipFileName, "UTF-8").replaceAll("\\+", "%20");
                HttpHeaders headers = new HttpHeaders();
                headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFileName);
                return ResponseEntity.status(HttpStatus.OK)
                        .headers(headers)
                        .contentType(MediaType.APPLICATION_OCTET_STREAM)
                        .body(new UrlResource(zipFile.toURI()));
            } catch (IOException e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Error occurred while processing file.");
            }
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("File not found.");
        }
    }

    private void createZipFile(File source, File zipFile, String baseName) throws IOException {
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipFile))) {
            if (source.isDirectory()) {
                addFolderToZip(zos, source, baseName + "/");
            } else {
                addFileToZip(zos, source, baseName);
            }
        }
    }

    private void addFolderToZip(ZipOutputStream zos, File folder, String base) throws IOException {
        String[] entries = folder.list();
        if (entries != null) {
            for (String entry : entries) {
                File entryFile = new File(folder, entry);
                ZipEntry zipEntry = new ZipEntry(base + entry + (entryFile.isDirectory() ? "/" : ""));
                zos.putNextEntry(zipEntry);
                if (entryFile.isDirectory()) {
                    addFolderToZip(zos, entryFile, base + entry + "/");
                } else {
                    try (FileInputStream fis = new FileInputStream(entryFile)) {
                        byte[] bytes = new byte[1024];
                        int length;
                        while ((length = fis.read(bytes)) >= 0) {
                            zos.write(bytes, 0, length);
                        }
                    }
                    zos.closeEntry();
                }
            }
        }
    }

    private void addFileToZip(ZipOutputStream zos, File file, String baseName) throws IOException {
        ZipEntry zipEntry = new ZipEntry(baseName);
        zos.putNextEntry(zipEntry);
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] bytes = new byte[1024];
            int length;
            while ((length = fis.read(bytes)) >= 0) {
                zos.write(bytes, 0, length);
            }
        }
        zos.closeEntry();
    }

    @GetMapping("/deleteFile/{subAnalysisNo}")
    public ResponseEntity<String> deleteFile(@PathVariable String subAnalysisNo) throws IOException {
        SubAnalysisItems item = subAnalysisItemsMapper.selectSubAnalysisItemsBySubAnalysisNo(Long.parseLong(subAnalysisNo));
        if (item == null) {
            throw new RuntimeException("SubAnalysis item not found");
        }
        
        String filePath = item.getSubAnsisPath();
        Long analysisNo = item.getAnalysisNo();
        File file = new File(filePath);
        System.out.println("删除文件子项目号=====================" + subAnalysisNo + "======================删除文件路径====================" + filePath+"===============文件=========="+file);
        sampleTaskRelationMapper.deleteSampleTaskRelationByAnalysisNoSubAnalysisNo(analysisNo,Long.parseLong(subAnalysisNo));
        subAnalysisItemsMapper.deleteSubAnalysisItemsBySubAnalysisNo(Long.parseLong(subAnalysisNo));
        if (file.exists()) {
            boolean deletionSuccessful = deleteRecursive(file);
            if (deletionSuccessful) {
                return ResponseEntity.ok("File or folder deleted successfully.");
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Error occurred while deleting file or folder.");
            }
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("File or folder not found.");
        }        
    }
    
    private boolean deleteRecursive(File file) {
        if (file.isDirectory()) {
            String[] entries = file.list();
            if (entries != null) {
                for (String entry : entries) {
                    File childFile = new File(file, entry);
                    if (!deleteRecursive(childFile)) {
                        return false; // 如果有文件或文件夹删除失败，则返回false
                    }
                }
            }
        }
        return file.delete(); // 删除文件或空文件夹
    }
    
    
    @GetMapping("/downloadSample/{analysisNo}")
    public ResponseEntity<Resource> downloadSample(@PathVariable String analysisNo) throws UnsupportedEncodingException {
        // 1. 从数据库获取文件路径
        String filePath = analysisItemsMapper.selectAnalysisItemsByAnalysisNo(Long.parseLong(analysisNo)).getBack2();
        
        if (filePath == null || filePath.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ByteArrayResource("文件路径不存在".getBytes()));
        }

        // 2. 创建文件资源
        File file = new File(filePath);
        if (!file.exists()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ByteArrayResource("文件不存在".getBytes()));
        }

        // 3. 从路径提取原始文件名
        String fileName = extractFileName(filePath);

        // 4. 设置响应头
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, 
                   "attachment; filename=\"" + URLEncoder.encode(fileName, "UTF-8") + "\"");
        
        return ResponseEntity.ok()
                .headers(headers)
                .contentLength(file.length())
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(new FileSystemResource(file));
    }

    private String extractFileName(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            throw new IllegalArgumentException("文件路径不能为空");
        }
        try {
            Path path = Paths.get(filePath);
            return path.getFileName().toString(); // 自动处理系统路径分隔符
        } catch (InvalidPathException e) {
            throw new IllegalArgumentException("非法文件路径: " + filePath, e);
        }
    }  
    
    
    /**
     * 校验是否存在后续步骤
     * @param subAnalysisNo 任务号
     * @param currentScript 当前步骤编号（如"01"）
     */
    @GetMapping("/checkNextSteps/{subAnalysisNo}")
    public ResponseEntity<Map<String, Object>> checkNextSteps(@PathVariable String subAnalysisNo){

        // 查询是否存在后续步骤
        boolean hasNext = subAnalysisItemsService.checkNextStepsExist(subAnalysisNo);
        
        System.out.println("hasNext是否存在后续步骤"+hasNext);
        Map<String, Object> successResponse = new HashMap<>();
        successResponse.put("code", 200);
        successResponse.put("hasNextSteps", hasNext);
        successResponse.put("message", "校验成功");
        
        return ResponseEntity.ok(successResponse);
    }  
    
    
}