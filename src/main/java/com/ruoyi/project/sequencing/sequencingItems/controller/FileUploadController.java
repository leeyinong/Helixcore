package com.ruoyi.project.sequencing.sequencingItems.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.ruoyi.project.sequencing.sequencingItems.service.ISequencingItemsService;

import reactor.core.publisher.Mono;
import java.nio.file.*;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

@Controller
@RequestMapping("/sequencing/upload")
public class FileUploadController {

    private static final String UPLOAD_DIR = "D:/upload"; // 设置文件上传目录
    
    @Autowired
    private ISequencingItemsService sequencingItemsService;

    @PostMapping("/upload")
    public Mono<String> uploadFile(@RequestParam("sampleNo") String sampleNo,
                                   @RequestParam("fileType") String fileType,
                                   @RequestParam("file") MultipartFile file,
                                   @RequestParam(defaultValue = "0") int chunkIndex,
                                   @RequestParam(defaultValue = "1") int totalChunks) {
        System.out.println("+++++++++++++++++++++++++++++++++++++++++++++++++进入上传");
        System.out.println("+++++++++++++++++++++++++++++++++++++++++++++++++chunkIndex"+chunkIndex);
        System.out.println("+++++++++++++++++++++++++++++++++++++++++++++++++chunkIndex"+totalChunks);
        
        // 构建分片文件名
        String chunkFileName = "chunk_" + chunkIndex; // 只包含分片索引
        String fileName = sampleNo + "_" + fileType + "_" + chunkFileName; // 文件名包含 sampleNo, fileType 和 chunkIndex

        try {
            // 保存分片到指定目录
            Path path = Paths.get(UPLOAD_DIR, fileName);
            System.out.println("path========================================================" + path);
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
            if (chunkIndex == totalChunks - 1) { // chunkIndex 从 0 开始，所以这里是 totalChunks - 1
                // 所有分片上传完毕，进行合并文件操作
                Path tempFile = Paths.get(UPLOAD_DIR, sampleNo + "_" + fileType);
                try (OutputStream out = Files.newOutputStream(tempFile, StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
                    for (int i = 0; i < totalChunks; i++) {
                        Path chunkPath = Paths.get(UPLOAD_DIR, sampleNo + "_" + fileType + "_" + "chunk_" + i);
                        System.out.println("chunkPath================================" + chunkPath);
                        try (InputStream in = Files.newInputStream(chunkPath)) {
                            byte[] buffer = new byte[1024];
                            int len;
                            while ((len = in.read(buffer)) != -1) {
                                out.write(buffer, 0, len);
                            }
                        }
                    }
                }

                // 清理分片文件
                for (int i = 0; i < totalChunks; i++) {
                    Path chunkPath = Paths.get(UPLOAD_DIR, sampleNo + "_" + fileType + "_" + "chunk_" + i);
                    Files.deleteIfExists(chunkPath);
                }

                // 返回成功消息
                return Mono.just("success");
            }

            // 如果不是最后一个分片，返回接收消息
            return Mono.just("chunk_received");
        } catch (IOException e) {
            e.printStackTrace();
            return Mono.error(new RuntimeException("文件上传失败", e));
        }
    }
}