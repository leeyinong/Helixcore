package com.ruoyi.project.subAnalysis.subAnalysisItems.domain;

public class ExecutionInfo {
 private String tmpFilePath;
 private int pendingCount;

 // 必须有无参构造函数（JSON序列化需要）
 public ExecutionInfo() {}

 public ExecutionInfo(String tmpFilePath, int pendingCount) {
     this.tmpFilePath = tmpFilePath;
     this.pendingCount = pendingCount;
 }

 // Getter 方法
 public String getTmpFilePath() {
     return tmpFilePath;
 }

 public int getPendingCount() {
     return pendingCount;
 }
}