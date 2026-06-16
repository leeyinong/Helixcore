package com.ruoyi.project.subAnalysis.subAnalysisItems.service.impl;
public class AnalysisResultException extends RuntimeException {
    private final String errorCode;
    private final String taskId;

    public AnalysisResultException(String errorCode, String message, String taskId, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.taskId = taskId;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getTaskId() {
        return taskId;
    }
}