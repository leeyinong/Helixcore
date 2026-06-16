package com.ruoyi.project.subAnalysis.subAnalysisItems.service.impl;


import com.ruoyi.project.subAnalysis.subAnalysisItems.domain.InvalidSample;
import java.util.List;
/**
 * 校验异常捕获
 */
public class PreconditionException extends RuntimeException {
	private static final long serialVersionUID = 6249356026238084784L;
    private List<InvalidSample> invalidSamples;

    public PreconditionException(String message, List<InvalidSample> invalidSamples) {
        super(message);
        this.invalidSamples = invalidSamples;
    }

    public List<InvalidSample> getInvalidSamples() {
        return invalidSamples;
    }
}