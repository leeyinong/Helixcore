package com.ruoyi.project.subAnalysis.subAnalysisItems.service.impl;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

import org.springframework.stereotype.Service;

@Service
public class ScriptExecutor {

    public void executeScript(String scriptName) {
        // 使用ProcessBuilder执行Python脚本
        ProcessBuilder processBuilder = new ProcessBuilder("python", scriptName);
        processBuilder.redirectErrorStream(true);
        try {
            Process process = processBuilder.start();

            // 读取脚本输出
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }

            int exitCode = process.waitFor();
            if (exitCode == 0) {
                System.out.println(scriptName + " executed successfully");
            } else {
                System.out.println(scriptName + " failed with exit code " + exitCode);
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            // 处理执行错误
        }
    }
}