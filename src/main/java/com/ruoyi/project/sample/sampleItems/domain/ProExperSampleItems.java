package com.ruoyi.project.sample.sampleItems.domain;

import java.util.Date;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.framework.aspectj.lang.annotation.Excel;
import com.ruoyi.framework.web.domain.BaseEntity;

/**
 * 样本信息对象合并实验信息 ExperSampleItems
 * 
 * @author liyinong
 * @date 2024-07-27
 */
public class ProExperSampleItems extends BaseEntity
{
    private static final long serialVersionUID = 1L;
    
    /** 项目名称 */
    @Excel(name = "项目名称")
    private String projectName;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date createDate;

    /** 开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "开始时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date startDate;

    /** 结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "结束时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date endDate;

    /** 负责人 */
    @Excel(name = "负责人")
    private String contactName;

    /** 联系电话 */
    @Excel(name = "联系电话")
    private String phone;

    /** 邮箱 */
    @Excel(name = "邮箱")
    private String email;

    /** 组织机构 */
    @Excel(name = "组织机构")
    private String organization;

    /** 地址 */
    @Excel(name = "地址")
    private String adress;

    /** 总体设计 */
    @Excel(name = "总体设计")
    private String overallDesign;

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

    /** 备用 */
    @Excel(name = "备用")
    private String back;

    /** 备用1 */
    @Excel(name = "备用1")
    private String back1;
    /** id */
    private Long sampleNo;

    /** 项目No */
    @Excel(name = "项目No")
    private Long projectNo;

    /** 实验No */
    @Excel(name = "实验No")
    private Long experimentNo;

    /** 样本描述 */
    @Excel(name = "样本描述")
    private String sampleDescription;

    /** 样本分组 */
    @Excel(name = "样本分组")
    private String sampleGroup;

    /** 样本种属 */
    @Excel(name = "样本种属")
    private String sampleGenus;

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

    /** 实验类型 */
    @Excel(name = "实验类型")
    private String experimentType;

    /** 对应文件 */
    @Excel(name = "对应文件")
    private String filename;

    /** 文件存放位置 */
    @Excel(name = "文件存放位置")
    private String fileLocation;

    /** 用户ID */
    @Excel(name = "用户ID")
    private Long userId;

    /** 部门ID */
    @Excel(name = "部门ID")
    private Long deptId;

    /** 原始样本名称 */
    @Excel(name = "原始样本名称")
    private String oldSampleName;

    /** 序号 */
    @Excel(name = "序号")
    private Long orderNum;

    /** 样本简称 */
    @Excel(name = "样本简称")
    private String sampleName;

    /** 样本全称 */
    @Excel(name = "样本全称")
    private String sampleFullname;

    /** 样本类型 */
    @Excel(name = "样本类型")
    private String sampleType;

    /** 样本量 */
    @Excel(name = "样本量")
    private String sampleNum;

    /** 测序No */
    @Excel(name = "测序No")
    private Long sequencingNo;
    
    public void setProjectName(String projectName) 
    {
        this.projectName = projectName;
    }

    public String getProjectName() 
    {
        return projectName;
    }

    public void setCreateDate(Date createDate) 
    {
        this.createDate = createDate;
    }

    public Date getCreateDate() 
    {
        return createDate;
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

    public void setContactName(String contactName) 
    {
        this.contactName = contactName;
    }

    public String getContactName() 
    {
        return contactName;
    }

    public void setPhone(String phone) 
    {
        this.phone = phone;
    }

    public String getPhone() 
    {
        return phone;
    }

    public void setEmail(String email) 
    {
        this.email = email;
    }

    public String getEmail() 
    {
        return email;
    }

    public void setOrganization(String organization) 
    {
        this.organization = organization;
    }

    public String getOrganization() 
    {
        return organization;
    }

    public void setAdress(String adress) 
    {
        this.adress = adress;
    }

    public String getAdress() 
    {
        return adress;
    }

    public void setOverallDesign(String overallDesign) 
    {
        this.overallDesign = overallDesign;
    }

    public String getOverallDesign() 
    {
        return overallDesign;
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

    public void setSampleNo(Long sampleNo) 
    {
        this.sampleNo = sampleNo;
    }

    public Long getSampleNo() 
    {
        return sampleNo;
    }

    public void setProjectNo(Long projectNo) 
    {
        this.projectNo = projectNo;
    }

    public Long getProjectNo() 
    {
        return projectNo;
    }

    public void setExperimentNo(Long experimentNo) 
    {
        this.experimentNo = experimentNo;
    }

    public Long getExperimentNo() 
    {
        return experimentNo;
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

    public void setOldSampleName(String oldSampleName) 
    {
        this.oldSampleName = oldSampleName;
    }

    public String getOldSampleName() 
    {
        return oldSampleName;
    }

    public void setOrderNum(Long orderNum) 
    {
        this.orderNum = orderNum;
    }

    public Long getOrderNum() 
    {
        return orderNum;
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

    public void setSequencingNo(Long sequencingNo) 
    {
        this.sequencingNo = sequencingNo;
    }

    public Long getSequencingNo() 
    {
        return sequencingNo;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("projectName", getProjectName())
            .append("createDate", getCreateDate())
            .append("startDate", getStartDate())
            .append("endDate", getEndDate())
            .append("contactName", getContactName())
            .append("phone", getPhone())
            .append("email", getEmail())
            .append("organization", getOrganization())
            .append("adress", getAdress())
            .append("overallDesign", getOverallDesign())        	
        	.append("experimentName", getExperimentName())
            .append("experimentDate", getExperimentDate())
            .append("contributors", getContributors())
            .append("summary", getSummary())
            .append("SOP", getSOP())
            .append("back", getBack())
            .append("back1", getBack1())	
            .append("sampleNo", getSampleNo())
            .append("projectNo", getProjectNo())
            .append("experimentNo", getExperimentNo())
            .append("sampleDescription", getSampleDescription())
            .append("sampleGroup", getSampleGroup())
            .append("sampleGenus", getSampleGenus())
            .append("i7INDEXNO", getI7INDEXNO())
            .append("i7INDEXSequences", getI7INDEXSequences())
            .append("i5INDEXNO", getI5INDEXNO())
            .append("i5INDEXSequences", getI5INDEXSequences())
            .append("experimentType", getExperimentType())
            .append("filename", getFilename())
            .append("fileLocation", getFileLocation())
            .append("userId", getUserId())
            .append("deptId", getDeptId())
            .append("oldSampleName", getOldSampleName())
            .append("orderNum", getOrderNum())
            .append("sampleName", getSampleName())
            .append("sampleFullname", getSampleFullname())
            .append("sampleType", getSampleType())
            .append("sampleNum", getSampleNum())
            .append("remark", getRemark())
            .append("sequencingNo", getSequencingNo())
            .toString();
    }
}
