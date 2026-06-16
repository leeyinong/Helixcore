package com.ruoyi.project.subAnalysis.subAnalysisItems.domain;

public class InvalidSample {
    private final String sampleNo;
    private final String currentStatus;
    private final String requiredCondition;

    public InvalidSample(String sampleNo, String currentStatus, String requiredCondition) {
        this.sampleNo = sampleNo;
        this.currentStatus = currentStatus;
        this.requiredCondition = requiredCondition;
    }

    // Getters
    public String getSampleNo() { return sampleNo; }
    public String getCurrentStatus() { return currentStatus; }
    public String getRequiredCondition() { return requiredCondition; }
}