package com.ruoyi.project.subAnalysis.subAnalysisItems.service.impl;

import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.core.io.Resource; // 资源抽象
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.JsonNode; // JSON节点解析
import com.fasterxml.jackson.databind.ObjectMapper; // JSON序列化/反序列化
import javax.annotation.PostConstruct; // 初始化方法注解
import java.io.IOException; // IO异常处理

//文件路径：/RuoYi-fast-master/src/main/java/com/ruoyi/project/subAnalysis/subAnalysisItems/service/impl/AbbreviationService.java
@Service
public class AbbreviationService {
 // 使用嵌套Map结构：dataTypeId -> processId -> abbreviation
 private Map<String, Map<String, String>> workflowAbbrMap = new ConcurrentHashMap<>();
 private Map<String, String> dataTypeAbbrMap = new ConcurrentHashMap<>();

 @Value("classpath:static/json/data.json") 
 private Resource jsonResource;

 @PostConstruct
 public void init() throws IOException {
     ObjectMapper mapper = new ObjectMapper();
     JsonNode root = mapper.readTree(jsonResource.getInputStream());

     Iterator<JsonNode> dataTypes = root.path("dataTypes").elements();
     while (dataTypes.hasNext()) {
         JsonNode dataType = dataTypes.next();
         String dataTypeId = dataType.path("id").asText();
         String dataTypeAbbr = dataType.path("abbreviation").asText("X");
         
         dataTypeAbbrMap.put(dataTypeId, dataTypeAbbr);
         
         Map<String, String> processMap = new ConcurrentHashMap<>();
         Iterator<JsonNode> workflows = dataType.path("workflows").elements();
         while (workflows.hasNext()) {
             JsonNode workflow = workflows.next();
             String processId = workflow.path("id").asText();
             String processAbbr = workflow.path("abbreviation").asText("X");
             processMap.put(processId, processAbbr);
         }
         workflowAbbrMap.put(dataTypeId, processMap);
     }
 }

 public String getAbbreviation(String dataTypeId, String processId) {
     String dataAbbr = dataTypeAbbrMap.getOrDefault(dataTypeId, "X");
     String processAbbr = workflowAbbrMap.getOrDefault(dataTypeId, Collections.emptyMap())
                                        .getOrDefault(processId, "X");
     return dataAbbr + processAbbr;
 }
}
