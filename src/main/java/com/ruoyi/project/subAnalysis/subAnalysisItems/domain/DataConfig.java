package com.ruoyi.project.subAnalysis.subAnalysisItems.domain;

import java.util.List;

public class DataConfig {
    private List<DataType> dataTypes;
    private Metadata metadata;

    // Getters/Setters
    public List<DataType> getDataTypes() { return dataTypes; }
    public void setDataTypes(List<DataType> dataTypes) { this.dataTypes = dataTypes; }
    public Metadata getMetadata() { return metadata; }
    public void setMetadata(Metadata metadata) { this.metadata = metadata; }
}