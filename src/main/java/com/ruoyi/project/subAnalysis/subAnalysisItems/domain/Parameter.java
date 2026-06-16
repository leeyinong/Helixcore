package com.ruoyi.project.subAnalysis.subAnalysisItems.domain;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Parameter {
    private String param;
    private String type;
    private Boolean required;
    @JsonProperty("default")
    private Object defaultValue;
    private String description;
    private List<String> options;
    private String example;

    // Getters/Setters
    public String getParam() { return param; }
    public void setParam(String param) { this.param = param; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Boolean getRequired() { return required; }
    public void setRequired(Boolean required) { this.required = required; }
    public Object getDefault() { return defaultValue; }
    public void setDefault(Object defaultValue) { this.defaultValue = defaultValue; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public List<String> getOptions() { return options; }
    public void setOptions(List<String> options) { this.options = options; }
    public String getExample() { return example; }
    public void setExample(String example) { this.example = example; }
}