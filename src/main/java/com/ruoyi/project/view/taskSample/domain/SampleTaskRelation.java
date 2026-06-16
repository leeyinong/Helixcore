package com.ruoyi.project.view.taskSample.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.framework.aspectj.lang.annotation.Excel;
import com.ruoyi.framework.web.domain.BaseEntity;

/**
 * 分析任务样本信息对象 sample_task_relation
 * 
 * @author liyinong
 * @date 2025-04-14
 */
public class SampleTaskRelation extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 任务和样本关联No */
    private Long sampleTaskNo;

    /** 子分析任务No */
    @Excel(name = "子分析任务No")
    private Long subAnalysisNo;

    /** 样本No */
    @Excel(name = "样本No")
    private Long sampleNo;
    
    /** 样本No */
    @Excel(name = "样本No")
    private Long sampleSeqNo;

	/** 分析项目No */
    @Excel(name = "分析项目No")
    private Long analysisNo;

    /** 样本执行状态 */
    @Excel(name = "样本执行状态")
    private String status;

    /** 步骤 */
    @Excel(name = "步骤")
    private String flowName;

    /** 流程 */
    @Excel(name = "流程")
    private String typeName;

    /** 步骤No */
    @Excel(name = "步骤No")
    private Long flowNo;

    /** 流程No */
    @Excel(name = "流程No")
    private Long typeNo;

    /** 备用1 */
    @Excel(name = "备用1")
    private String back1;

    /** 备用2 */
    @Excel(name = "备用2")
    private String back2;

    /** 备用3 */
    @Excel(name = "备用3")
    private String back3;

    /** 步骤编码 */
    @Excel(name = "步骤编码")
    private String flowCode;

    /** 流程编码 */
    @Excel(name = "流程编码")
    private String typeCode;

	public void setSampleTaskNo(Long sampleTaskNo) 
    {
        this.sampleTaskNo = sampleTaskNo;
    }

    public Long getSampleTaskNo() 
    {
        return sampleTaskNo;
    }

    public void setSubAnalysisNo(Long subAnalysisNo) 
    {
        this.subAnalysisNo = subAnalysisNo;
    }

    public Long getSubAnalysisNo() 
    {
        return subAnalysisNo;
    }

    public void setSampleNo(Long sampleNo) 
    {
        this.sampleNo = sampleNo;
    }

    public Long getSampleNo() 
    {
        return sampleNo;
    }
    
    public Long getSampleSeqNo() {
		return sampleSeqNo;
	}

	public void setSampleSeqNo(Long sampleSeqNo) {
		this.sampleSeqNo = sampleSeqNo;
	}

    public void setAnalysisNo(Long analysisNo) 
    {
        this.analysisNo = analysisNo;
    }

    public Long getAnalysisNo() 
    {
        return analysisNo;
    }

    public void setStatus(String status) 
    {
        this.status = status;
    }

    public String getStatus() 
    {
        return status;
    }

    public void setFlowName(String flowName) 
    {
        this.flowName = flowName;
    }

    public String getFlowName() 
    {
        return flowName;
    }

    public void setTypeName(String typeName) 
    {
        this.typeName = typeName;
    }

    public String getTypeName() 
    {
        return typeName;
    }

    public void setFlowNo(Long flowNo) 
    {
        this.flowNo = flowNo;
    }

    public Long getFlowNo() 
    {
        return flowNo;
    }

    public void setTypeNo(Long typeNo) 
    {
        this.typeNo = typeNo;
    }

    public Long getTypeNo() 
    {
        return typeNo;
    }

    public void setBack1(String back1) 
    {
        this.back1 = back1;
    }

    public String getBack1() 
    {
        return back1;
    }

    public void setBack2(String back2) 
    {
        this.back2 = back2;
    }

    public String getBack2() 
    {
        return back2;
    }

    public void setBack3(String back3) 
    {
        this.back3 = back3;
    }

    public String getBack3() 
    {
        return back3;
    }

    public void setFlowCode(String flowCode) 
    {
        this.flowCode = flowCode;
    }

    public String getFlowCode() 
    {
        return flowCode;
    }

    public void setTypeCode(String typeCode) 
    {
        this.typeCode = typeCode;
    }

    public String getTypeCode() 
    {
        return typeCode;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("sampleTaskNo", getSampleTaskNo())
            .append("subAnalysisNo", getSubAnalysisNo())
            .append("sampleNo", getSampleNo())
            .append("sampleSeqNo", getSampleSeqNo())
            .append("analysisNo", getAnalysisNo())
            .append("status", getStatus())
            .append("flowName", getFlowName())
            .append("typeName", getTypeName())
            .append("flowNo", getFlowNo())
            .append("typeNo", getTypeNo())
            .append("back1", getBack1())
            .append("back2", getBack2())
            .append("back3", getBack3())
            .append("flowCode", getFlowCode())
            .append("typeCode", getTypeCode())
            .toString();
    }
}
