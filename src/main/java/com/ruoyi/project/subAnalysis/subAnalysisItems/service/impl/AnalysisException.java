package com.ruoyi.project.subAnalysis.subAnalysisItems.service.impl;

import org.springframework.http.HttpStatus;

public class AnalysisException extends RuntimeException {
    private final HttpStatus httpStatus;
    
    public AnalysisException(String message, HttpStatus status) {
        super(message);
        this.httpStatus = status;
    }
    
    public HttpStatus getHttpStatus() { return httpStatus; }
}