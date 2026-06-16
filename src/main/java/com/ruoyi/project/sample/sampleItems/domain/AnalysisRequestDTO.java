package com.ruoyi.project.sample.sampleItems.domain;

import java.util.List;

public class AnalysisRequestDTO {
    private List<SampleDTO> samples;
    private String analysisNo;

    public List<SampleDTO> getSamples() { return samples; }
    public void setSamples(List<SampleDTO> samples) { this.samples = samples; }
    public String getAnalysisNo() { return analysisNo; }
    public void setAnalysisNo(String analysisNo) { this.analysisNo = analysisNo; }

    public static class SampleDTO {
        private Long sampleNo;       // 必须为 Long 类型
        private String sequencingNo; 

        public Long getSampleNo() { return sampleNo; }
        public void setSampleNo(Long sampleNo) { this.sampleNo = sampleNo; }
        public String getSequencingNo() { return sequencingNo; }
        public void setSequencingNo(String sequencingNo) { this.sequencingNo = sequencingNo; }
    }
}