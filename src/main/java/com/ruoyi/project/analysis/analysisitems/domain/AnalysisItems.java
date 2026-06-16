package com.ruoyi.project.analysis.analysisitems.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.framework.aspectj.lang.annotation.Excel;
import com.ruoyi.framework.web.domain.BaseEntity;

/**
 * 数据分析任务对象 analysis_items
 * 
 * @author liyinong
 * @date 2024-08-25
 */
public class AnalysisItems extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private Long analysisNo;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date analysisDate;

    /** 开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "开始时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date startDate;

    /** 结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "结束时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date endTime;

    /** 分析内容 */
    @Excel(name = "分析内容")
    private String analysisContent;

    /** 笔记 */
    @Excel(name = "笔记")
    private String note;

    /** 备用字段1 */
    @Excel(name = "备用字段1")
    private String back1;

    /** 备用字段2 */
    @Excel(name = "备用字段2")
    private String back2;

    /** 备用字段3 */
    @Excel(name = "备用字段3")
    private String back3;

    /** 备用字段4 */
    @Excel(name = "备用字段4")
    private String back4;

    /** 备用字段5 */
    @Excel(name = "备用字段5")
    private Long back5;

    /** 用户ID */
    @Excel(name = "用户ID")
    private Long userId;

    /** 部门ID */
    @Excel(name = "部门ID")
    private Long deptId;

    public void setAnalysisNo(Long analysisNo) 
    {
        this.analysisNo = analysisNo;
    }

    public Long getAnalysisNo() 
    {
        return analysisNo;
    }

    public void setAnalysisDate(Date analysisDate) 
    {
        this.analysisDate = analysisDate;
    }

    public Date getAnalysisDate() 
    {
        return analysisDate;
    }

    public void setStartDate(Date startDate) 
    {
        this.startDate = startDate;
    }

    public Date getStartDate() 
    {
        return startDate;
    }

    public void setEndTime(Date endTime) 
    {
        this.endTime = endTime;
    }

    public Date getEndTime() 
    {
        return endTime;
    }

    public void setAnalysisContent(String analysisContent) 
    {
        this.analysisContent = analysisContent;
    }

    public String getAnalysisContent() 
    {
        return analysisContent;
    }

    public void setNote(String note) 
    {
        this.note = note;
    }

    public String getNote() 
    {
        return note;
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

    public void setBack5(Long back5) 
    {
        this.back5 = back5;
    }

    public Long getBack5() 
    {
        return back5;
    }

    public void setUserId(Long userId) 
    {
        this.userId = userId;
    }

    public Long getUserId() 
    {
        return userId;
    }

    public void setDeptId(Long deptId) 
    {
        this.deptId = deptId;
    }

    public Long getDeptId() 
    {
        return deptId;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("analysisNo", getAnalysisNo())
            .append("analysisDate", getAnalysisDate())
            .append("startDate", getStartDate())
            .append("endTime", getEndTime())
            .append("analysisContent", getAnalysisContent())
            .append("note", getNote())
            .append("back1", getBack1())
            .append("back2", getBack2())
            .append("back3", getBack3())
            .append("back4", getBack4())
            .append("back5", getBack5())
            .append("userId", getUserId())
            .append("deptId", getDeptId())
            .toString();
    }
}
