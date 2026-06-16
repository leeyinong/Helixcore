package com.ruoyi.project.experiment.experimentItems.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.framework.aspectj.lang.annotation.Excel;
import com.ruoyi.framework.web.domain.BaseEntity;

/**
 * 实验信息对象 experiment_items
 * 
 * @author liyinong
 * @date 2024-07-26
 */
public class ExperimentItems extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 实验No */
    private Long experimentNo;

    /** 项目No */
    @Excel(name = "项目No")
    private Long projectNo;

    /** 实验名称 */
    @Excel(name = "实验名称")
    private String experimentName;

    /** 实验时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "实验时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date experimentDate;

    /** 贡献者 */
    @Excel(name = "贡献者")
    private String contributors;

    /** 实验总结 */
    @Excel(name = "实验总结")
    private String summary;

    /** SOP */
    @Excel(name = "SOP")
    private String SOP;

    /** 用户ID */
    @Excel(name = "用户ID")
    private Long userId;

    /** 部门ID */
    @Excel(name = "部门ID")
    private Long deptId;

    /** 备用 */
    @Excel(name = "备用")
    private String back;

    /** 备用1 */
    @Excel(name = "备用1")
    private String back1;

    public void setExperimentNo(Long experimentNo) 
    {
        this.experimentNo = experimentNo;
    }

    public Long getExperimentNo() 
    {
        return experimentNo;
    }

    public void setProjectNo(Long projectNo) 
    {
        this.projectNo = projectNo;
    }

    public Long getProjectNo() 
    {
        return projectNo;
    }

    public void setExperimentName(String experimentName) 
    {
        this.experimentName = experimentName;
    }

    public String getExperimentName() 
    {
        return experimentName;
    }

    public void setExperimentDate(Date experimentDate) 
    {
        this.experimentDate = experimentDate;
    }

    public Date getExperimentDate() 
    {
        return experimentDate;
    }

    public void setContributors(String contributors) 
    {
        this.contributors = contributors;
    }

    public String getContributors() 
    {
        return contributors;
    }

    public void setSummary(String summary) 
    {
        this.summary = summary;
    }

    public String getSummary() 
    {
        return summary;
    }

    public void setSOP(String SOP) 
    {
        this.SOP = SOP;
    }

    public String getSOP() 
    {
        return SOP;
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

    public void setBack(String back) 
    {
        this.back = back;
    }

    public String getBack() 
    {
        return back;
    }

    public void setBack1(String back1) 
    {
        this.back1 = back1;
    }

    public String getBack1() 
    {
        return back1;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("experimentNo", getExperimentNo())
            .append("projectNo", getProjectNo())
            .append("experimentName", getExperimentName())
            .append("experimentDate", getExperimentDate())
            .append("contributors", getContributors())
            .append("summary", getSummary())
            .append("SOP", getSOP())
            .append("userId", getUserId())
            .append("deptId", getDeptId())
            .append("back", getBack())
            .append("back1", getBack1())
            .toString();
    }
}
