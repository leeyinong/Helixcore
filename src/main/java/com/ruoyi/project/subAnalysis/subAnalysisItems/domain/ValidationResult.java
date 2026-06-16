package com.ruoyi.project.subAnalysis.subAnalysisItems.domain;

import java.util.Collections;
import java.util.List;

public class ValidationResult {
    private final boolean validatePassed; // 是否通过检查
    private final boolean allCompleted;   // 是否全部完成（新增字段）
    private final String message;
    private final List<InvalidSample> pendingSamples;

    // ============== 构造方法私有化 ==============
    private ValidationResult(boolean validatePassed, boolean allCompleted, 
                            String message, List<InvalidSample> pendingSamples) {
        this.validatePassed = validatePassed;
        this.allCompleted = allCompleted;
        this.message = message;
        this.pendingSamples = pendingSamples != null ? pendingSamples : Collections.emptyList();
    }

    // ============== 工厂方法 ==============
    //校验失败（无样本数据）
    public static ValidationResult fail(String message) {
        return new ValidationResult(false, false, message, null);
    }
	//校验失败（前置步骤错误，有未执行样本）
    public static ValidationResult fail(String message, List<InvalidSample> errors) {
        return new ValidationResult(false, false, message, errors);
    }

	//成功：所有样本完成
    public static ValidationResult success(String message) {
        return new ValidationResult(true, true, message, null);
    }

    //成功：存在待处理样本
    public static ValidationResult successWithPending(String message, List<InvalidSample> pending) {
        return new ValidationResult(true, false, message, pending);
    }

    // ============== Getters ==============
    public boolean isValidatePassed() {
        return validatePassed;
    }

    public boolean isAllCompleted() {
        return allCompleted;
    }

    public String getMessage() {
        return message;
    }

    public List<InvalidSample> getPendingSamples() {
        return Collections.unmodifiableList(pendingSamples);
    }
}