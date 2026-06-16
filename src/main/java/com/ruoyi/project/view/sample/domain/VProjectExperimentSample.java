package com.ruoyi.project.view.sample.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.framework.aspectj.lang.annotation.Excel;
import com.ruoyi.framework.web.domain.BaseEntity;

/**
 * 项目实验样本信息对象 v_project_experiment_sample
 * 
 * @author liyinong
 * @date 2024-08-05
 */
public class VProjectExperimentSample extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 项目id */
    @Excel(name = "项目id")
    private Long projectNo;

    /** 项目名称 */
    @Excel(name = "项目名称")
    private String projectName;

    /** 负责人 */
    @Excel(name = "负责人")
    private String contactName;

    /** 开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "开始时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date startDate;

    /** 结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "结束时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date endDate;
    
    /** 总体设计 */
    @Excel(name = "总体设计")
    private String overallDesign;

    /** 用户ID */
    @Excel(name = "用户ID")
    private Long userId;

    /** 部门ID */
    @Excel(name = "部门ID")
    private Long deptId;
    
    /** 是否为公共数据 */
    private String ispublic;
    
	/** 查看权限人员 */
    private String haveRole;

    /** 实验No */
    @Excel(name = "实验No")
    private Long experimentNo;

    /** 实验名称 */
    @Excel(name = "实验名称")
    private String experimentName;

    /** 实验时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "实验时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date experimentDate;

    /** SOP */
    @Excel(name = "SOP")
    private String SOP;

    /** 实验类型 */
    @Excel(name = "实验类型")
    private String back;
    
    /** 实验总结 */
    @Excel(name = "实验总结")
    private String summary;

    /** id */
    @Excel(name = "id")
    private Long sampleNo;

    /** 原始样本名称 */
    @Excel(name = "原始样本名称")
    private String oldSampleName;
    
	/** 序号 */
	//  @Excel(name = "序号")
	private Long orderNum;    

    /** 样本简称 */
    @Excel(name = "样本简称")
    private String sampleName;

    /** 样本全称 */
    @Excel(name = "样本全称")
    private String sampleFullname;
    
    /** 样本描述 */
    @Excel(name = "样本描述")
    private String sampleDescription;

    /** 样本分组 */
    @Excel(name = "样本分组")
    private String sampleGroup;

    /** 样本种属 */
    @Excel(name = "样本种属")
    private String sampleGenus;

    /** 样本类型 */
    @Excel(name = "样本类型")
    private String sampleType;

    /** 样本量 */
    @Excel(name = "样本量")
    private String sampleNum;

    /** 对应文件 */
    @Excel(name = "对应文件")
    private String filename;

    /** 文件存放位置 */
    @Excel(name = "文件存放位置")
    private String fileLocation;

    /** 测序No */
    @Excel(name = "测序No")
    private Long sequencingNo;
    
    /** 数据分析No */
    @Excel(name = "数据分析No")
    private Long analysisNo;

    /** i7 INDEX NO */
    @Excel(name = "i7 INDEX NO")
    private String i7INDEXNO;

    /** i7 INDEX Sequences */
    @Excel(name = "i7 INDEX Sequences")
    private String i7INDEXSequences;

    /** i5 INDEX NO */
    @Excel(name = "i5 INDEX NO")
    private String i5INDEXNO;

    /** i5 INDEX Sequences */
    @Excel(name = "i5 INDEX Sequences")
    private String i5INDEXSequences;

	/** analysis sample status */
    @Excel(name = "status")
    private String status;
    
    /** analysis sample exclude */
    @Excel(name = "exclude")
    private String exclude;
    
    /** analysis sample group */
    @Excel(name = "downGroup")
    private String downGroup;

    /** 实验类型 */
    @Excel(name = "实验类型")
    private String experimentType;
    
	/** 测序平台 */
    @Excel(name = "测序平台")
    private String sequencingPlatform;
  
    /** 测序类型 */
    @Excel(name = "测序类型")
    private String sequencingType;
    
	/** R1SystemName */
    @JsonProperty("R1SystemName")
    @Excel(name = "R1SystemName")
    private String R1SystemName;
    
    /** R2SystemName */
    @JsonProperty("R2SystemName")
    @Excel(name = "R2SystemName")
    private String R2SystemName;
    
    /** R1RawName */
    @JsonProperty("R1RawName")
    @Excel(name = "R1RawName")
    private String R1RawName;
    
    /** R2RawName */
    @JsonProperty("R2RawName")
    @Excel(name = "R2RawName")
    private String R2RawName;
    
    /** 测序样本No */
    @JsonProperty("sampleSeqNo")
    @Excel(name = "sampleSeqNo")
    private Long sampleSeqNo;

	public void setProjectNo(Long projectNo) 
    {
        this.projectNo = projectNo;
    }

    public Long getProjectNo() 
    {
        return projectNo;
    }

    public void setProjectName(String projectName) 
    {
        this.projectName = projectName;
    }

    public String getProjectName() 
    {
        return projectName;
    }

    public void setContactName(String contactName) 
    {
        this.contactName = contactName;
    }

    public String getContactName() 
    {
        return contactName;
    }

    public void setStartDate(Date startDate) 
    {
        this.startDate = startDate;
    }

    public Date getStartDate() 
    {
        return startDate;
    }

    public void setEndDate(Date endDate) 
    {
        this.endDate = endDate;
    }

    public Date getEndDate() 
    {
        return endDate;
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
    
	public String getIspublic() {
		return ispublic;
	}

	public void setIspublic(String ispublic) {
		this.ispublic = ispublic;
	}
    
    public String getHaveRole() {
		return haveRole;
	}

	public void setHaveRole(String haveRole) {
		this.haveRole = haveRole;
	}

    public void setExperimentNo(Long experimentNo) 
    {
        this.experimentNo = experimentNo;
    }

    public Long getExperimentNo() 
    {
        return experimentNo;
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
    
    public void setOrderNum(Long orderNum) 
    {
        this.orderNum = orderNum;
    }

    public Long getOrderNum() 
    {
        return orderNum;
    }

    public Date getExperimentDate() 
    {
        return experimentDate;
    }

    public void setSOP(String SOP) 
    {
        this.SOP = SOP;
    }

    public String getSOP() 
    {
        return SOP;
    }

    public void setBack(String back) 
    {
        this.back = back;
    }

    public String getBack() 
    {
        return back;
    }

    public void setSampleNo(Long sampleNo) 
    {
        this.sampleNo = sampleNo;
    }

    public Long getSampleNo() 
    {
        return sampleNo;
    }

    public void setOldSampleName(String oldSampleName) 
    {
        this.oldSampleName = oldSampleName;
    }

    public String getOldSampleName() 
    {
        return oldSampleName;
    }

    public void setSampleName(String sampleName) 
    {
        this.sampleName = sampleName;
    }

    public String getSampleName() 
    {
        return sampleName;
    }

    public void setSampleFullname(String sampleFullname) 
    {
        this.sampleFullname = sampleFullname;
    }

    public String getSampleFullname() 
    {
        return sampleFullname;
    }
    
    public void setSampleDescription(String sampleDescription) 
    {
    	this.sampleDescription = sampleDescription;
    }
    
    public String getSampleDescription() 
    {
    	return sampleDescription;
    }

    public void setSampleGroup(String sampleGroup) 
    {
        this.sampleGroup = sampleGroup;
    }

    public String getSampleGroup() 
    {
        return sampleGroup;
    }

    public void setSampleGenus(String sampleGenus) 
    {
        this.sampleGenus = sampleGenus;
    }

    public String getSampleGenus() 
    {
        return sampleGenus;
    }

    public void setSampleType(String sampleType) 
    {
        this.sampleType = sampleType;
    }

    public String getSampleType() 
    {
        return sampleType;
    }

    public void setSampleNum(String sampleNum) 
    {
        this.sampleNum = sampleNum;
    }

    public String getSampleNum() 
    {
        return sampleNum;
    }

    public void setFilename(String filename) 
    {
        this.filename = filename;
    }

    public String getFilename() 
    {
        return filename;
    }

    public void setFileLocation(String fileLocation) 
    {
        this.fileLocation = fileLocation;
    }

    public String getFileLocation() 
    {
        return fileLocation;
    }

    public void setSequencingNo(Long sequencingNo) 
    {
        this.sequencingNo = sequencingNo;
    }

    public Long getSequencingNo() 
    {
        return sequencingNo;
    }
    
    public void setAnalysisNo(Long analysisNo) 
    {
        this.analysisNo = analysisNo;
    }

    public Long getAnalysisNo() 
    {
        return analysisNo;
    }

    public void setI7INDEXNO(String i7INDEXNO) 
    {
        this.i7INDEXNO = i7INDEXNO;
    }

    public String getI7INDEXNO() 
    {
        return i7INDEXNO;
    }

    public void setI7INDEXSequences(String i7INDEXSequences) 
    {
        this.i7INDEXSequences = i7INDEXSequences;
    }

    public String getI7INDEXSequences() 
    {
        return i7INDEXSequences;
    }

    public void setI5INDEXNO(String i5INDEXNO) 
    {
        this.i5INDEXNO = i5INDEXNO;
    }

    public String getI5INDEXNO() 
    {
        return i5INDEXNO;
    }

    public void setI5INDEXSequences(String i5INDEXSequences) 
    {
        this.i5INDEXSequences = i5INDEXSequences;
    }

    public String getI5INDEXSequences() 
    {
        return i5INDEXSequences;
    }

    public void setExperimentType(String experimentType) 
    {
        this.experimentType = experimentType;
    }

    public String getExperimentType() 
    {
        return experimentType;
    }
    
    
    public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getExclude() {
		return exclude;
	}

	public void setExclude(String exclude) {
		this.exclude = exclude;
	}

	public String getDownGroup() {
		return downGroup;
	}

	public void setDownGroup(String downGroup) {
		this.downGroup = downGroup;
	}
	
    public String getSequencingPlatform() {
		return sequencingPlatform;
	}

	public void setSequencingPlatform(String sequencingPlatform) {
		this.sequencingPlatform = sequencingPlatform;
	}

	public String getSequencingType() {
		return sequencingType;
	}

	public void setSequencingType(String sequencingType) {
		this.sequencingType = sequencingType;
	}
	
    public String getR1SystemName() {
		return R1SystemName;
	}

	public void setR1SystemName(String r1SystemName) {
		R1SystemName = r1SystemName;
	}

	public String getR2SystemName() {
		return R2SystemName;
	}

	public void setR2SystemName(String r2SystemName) {
		R2SystemName = r2SystemName;
	}

	public String getR1RawName() {
		return R1RawName;
	}

	public void setR1RawName(String r1RawName) {
		R1RawName = r1RawName;
	}

	public String getR2RawName() {
		return R2RawName;
	}

	public void setR2RawName(String r2RawName) {
		R2RawName = r2RawName;
	}
	
    public Long getSampleSeqNo() {
		return sampleSeqNo;
	}

	public void setSampleSeqNo(Long sampleSeqNo) {
		this.sampleSeqNo = sampleSeqNo;
	}
	
    public void setOverallDesign(String overallDesign) 
    {
        this.overallDesign = overallDesign;
    }

    public String getOverallDesign() 
    {
        return overallDesign;
    }
    
    public void setSummary(String summary) 
    {
        this.summary = summary;
    }

    public String getSummary() 
    {
        return summary;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("projectNo", getProjectNo())
            .append("projectName", getProjectName())
            .append("contactName", getContactName())
            .append("startDate", getStartDate())
            .append("endDate", getEndDate())
            .append("userId", getUserId())
            .append("deptId", getDeptId())
            .append("ispublic", getIspublic())
            .append("haveRole", getHaveRole())
            .append("experimentNo", getExperimentNo())
            .append("orderNum", getOrderNum())
            .append("experimentName", getExperimentName())
            .append("experimentDate", getExperimentDate())
            .append("SOP", getSOP())
            .append("back", getBack())
            .append("sampleNo", getSampleNo())
            .append("oldSampleName", getOldSampleName())
            .append("sampleName", getSampleName())
            .append("sampleFullname", getSampleFullname())
            .append("sampleDescription", getSampleDescription())
            .append("sampleGroup", getSampleGroup())
            .append("sampleGenus", getSampleGenus())
            .append("sampleType", getSampleType())
            .append("sampleNum", getSampleNum())
            .append("filename", getFilename())
            .append("remark", getRemark())
            .append("fileLocation", getFileLocation())
            .append("sequencingNo", getSequencingNo())
            .append("analysisNo", getAnalysisNo())
            .append("i7INDEXNO", getI7INDEXNO())
            .append("i7INDEXSequences", getI7INDEXSequences())
            .append("i5INDEXNO", getI5INDEXNO())
            .append("i5INDEXSequences", getI5INDEXSequences())
            .append("experimentType", getExperimentType())
            .append("status", getStatus())
            .append("exclude", getExclude())
            .append("downGroup", getDownGroup())
            .append("sequencingPlatform", getSequencingPlatform())
            .append("sequencingType", getSequencingType())
            .append("R1SystemName", getR1SystemName())
            .append("R2SystemName", getR2SystemName())
            .append("R1RawName", getR1RawName())
            .append("R2RawName", getR2RawName())
            .append("sampleSeqNo", getSampleSeqNo())
            .append("overallDesign", getOverallDesign())
            .append("summary", getSummary())
            .toString();
    }
}
