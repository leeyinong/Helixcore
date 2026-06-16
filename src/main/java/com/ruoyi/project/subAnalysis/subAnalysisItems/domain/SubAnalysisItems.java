package com.ruoyi.project.subAnalysis.subAnalysisItems.domain;

import java.util.Date;

import javax.persistence.Column;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.framework.aspectj.lang.annotation.Excel;
import com.ruoyi.framework.web.domain.BaseEntity;

/**
 * 子分析任务对象 sub_analysis_items
 * 
 * @author liyinong
 * @date 2024-09-05
 */
public class SubAnalysisItems extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 子分析任务No */
    private Long subAnalysisNo;

    /** 分析任务No */
    @Excel(name = "分析任务No")
    private Long analysisNo;
    
	/** 步骤No */
    @Excel(name = "步骤No")
    private Long flowNo;

    /** 分析脚本 */
    @Column(columnDefinition = "TEXT")
    @Excel(name = "分析脚本")
    private String script;

    /** 执行时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @Excel(name = "执行时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date runTime;
    
    /** 结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @Excel(name = "结束时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;    

	/** 执行状态 */
    @Excel(name = "执行状态")
    private String runStatus;

    /** 备用1 */
    @Excel(name = "备用1")
    private String back1;

    /** 备用2 */
    @Excel(name = "备用2")
    private String back2;

    /** 备用3 */
    @Excel(name = "备用3")
    private String back3;
    
    /** 备用4 */
    @Excel(name = "备用4")
    private String back4;
    
	/** 备用4 */
    @Excel(name = "分析项目编号")
    private String analysisProName;
    
    /** 备用4 */
    @Excel(name = "分析任务路径")
    private String subAnsisPath;
    
    /** 状态统计 */
    @Excel(name = "状态统计")
    private String statusSummary; 

    public void setSubAnalysisNo(Long subAnalysisNo) 
    {
        this.subAnalysisNo = subAnalysisNo;
    }

    public Long getSubAnalysisNo() 
    {
        return subAnalysisNo;
    }

    public void setAnalysisNo(Long analysisNo) 
    {
        this.analysisNo = analysisNo;
    }

    public Long getAnalysisNo() 
    {
        return analysisNo;
    }
    
    public Long getFlowNo() {
		return flowNo;
	}

	public void setFlowNo(Long flowNo) {
		this.flowNo = flowNo;
	}

    public void setScript(String script) 
    {
        this.script = script;
    }

    public String getScript() 
    {
        return script;
    }

    public void setRunTime(Date runTime) 
    {
        this.runTime = runTime;
    }

    public Date getRunTime() 
    {
        return runTime;
    }
    
    public Date getEndTime() {
		return endTime;
	}

	public void setEndTime(Date endTime) {
		this.endTime = endTime;
	}

    public void setRunStatus(String runStatus) 
    {
        this.runStatus = runStatus;
    }

    public String getRunStatus() 
    {
        return runStatus;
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
    
    public void setBack4(String back4) 
    {
        this.back4 = back4;
    }

    public String getBack4() 
    {
        return back4;
    }
    
    public String getAnalysisProName() {
		return analysisProName;
	}

	public void setAnalysisProName(String analysisProName) {
		this.analysisProName = analysisProName;
	}

	public String getSubAnsisPath() {
		return subAnsisPath;
	}

	public void setSubAnsisPath(String subAnsisPath) {
		this.subAnsisPath = subAnsisPath;
	}
	
    public String getStatusSummary() {
        return statusSummary;
    }
    public void setStatusSummary(String statusSummary) {
        this.statusSummary = statusSummary;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("subAnalysisNo", getSubAnalysisNo())
            .append("analysisNo", getAnalysisNo())
            .append("flowNo", getFlowNo())
            .append("script", getScript())
            .append("runTime", getRunTime())
            .append("endTime", getEndTime())
            .append("runStatus", getRunStatus())
            .append("back1", getBack1())
            .append("back2", getBack2())
            .append("back3", getBack3())
            .append("back4", getBack4())
            .append("analysisProName", getAnalysisProName())
            .append("subAnsisPath", getSubAnsisPath())
            .append("statusSummary", getStatusSummary())
            .toString();
    }
}
