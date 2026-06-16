package com.ruoyi.project.subAnalysis.subAnalysisItems.service.impl;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Component
public class SseEventManager {
    private static final Logger log = LoggerFactory.getLogger(SseEventManager.class);
    private static final String EVENT_TYPE = "STATUS_UPDATE";
    private static final String KEY_TYPE = "type";
    private static final String KEY_SUB_ANALYSIS_NO = "subAnalysisNo";
    private static final String KEY_STATUS = "status";

    private final Map<String, SseEmitter> emitters = new ConcurrentHashMap<>();

    private Map<String, Object> buildEventData(String subAnalysisNo, String status) {
        Map<String, Object> eventData = new HashMap<>(3);
        eventData.put(KEY_TYPE, EVENT_TYPE);
        eventData.put(KEY_SUB_ANALYSIS_NO, subAnalysisNo);
        eventData.put(KEY_STATUS, status);
        return eventData;
    }

    @Async
    public void sendUpdate(String subAnalysisNo, String status) {
        SseEmitter emitter = emitters.get(subAnalysisNo);
        if (emitter == null) return;

        try {
            emitter.send(SseEmitter.event()
                .data(buildEventData(subAnalysisNo, status)));
        } catch (IOException e) {
            log.warn("SSE连接异常: {}", e.getMessage());
            emitters.remove(subAnalysisNo);
        } catch (Exception e) {
            log.error("SSE发送未知错误: {}", e.getMessage());
            emitters.remove(subAnalysisNo);
        }
    }
    
    public SseEmitter subscribe(String subAnalysisNo) {
        SseEmitter emitter = new SseEmitter(86400_000L); // 24小时超时
        emitters.put(subAnalysisNo, emitter);
        
        emitter.onCompletion(() -> emitters.remove(subAnalysisNo));
        emitter.onTimeout(() -> emitters.remove(subAnalysisNo));
        return emitter;
    }
}