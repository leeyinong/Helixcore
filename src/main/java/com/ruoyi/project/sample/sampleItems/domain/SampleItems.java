package com.ruoyi.project.sample.sampleItems.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.framework.aspectj.lang.annotation.Excel;
import com.ruoyi.framework.aspectj.lang.annotation.Excel.Type;
import com.ruoyi.framework.web.domain.BaseEntity;

/**
 * 样本信息对象 sample_items
 * 
 * @author liyinong
 * @date 2024-07-27
 */
public class SampleItems extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private Long sampleNo;

    /** 项目No */
//    @Excel(name = "项目No",type = Type.IMPORT)
    private Long projectNo;

    /** 实验No */
//    @Excel(name = "实验No")
    private Long experimentNo;

    /** 样本描述 */
    @Excel(name = "Sample Description",sort = 8)
    private String sampleDescription;

    /** 样本分组 */
    @Excel(name = "Sample Groups",sort = 2)
    private String sampleGroup;

    /** 样本种属 */
    @Excel(name = "Organism",sort = 3)
    private String sampleGenus;

    /** i7 INDEX NO */
    @Excel(name = "i7 INDEX NO",sort = 4)
    private String i7INDEXNO;

    /** i7 INDEX Sequences */
    @Excel(name = "i7 INDEX Sequences",sort = 5)
    private String i7INDEXSequences;

    /** i5 INDEX NO */
    @Excel(name = "i5 INDEX NO",sort = 6)
    private String i5INDEXNO;

    /** i5 INDEX Sequences */
    @Excel(name = "i5 INDEX Sequences",sort = 7)
    private String i5INDEXSequences;

    /** 实验类型 */
    @Excel(name = "实验类型",type = Type.EXPORT)
    private String experimentType;

    /** 对应文件 */
    @Excel(name = "对应文件",type = Type.EXPORT)
    private String filename;

    /** 文件存放位置 */
    @Excel(name = "文件存放位置",type = Type.EXPORT)
    private String fileLocation;

    /** 用户ID */
//    @Excel(name = "用户ID")
    private Long userId;

    /** 部门ID */
//    @Excel(name = "部门ID")
    private Long deptId;

    /** 原始样本名称 */
//    @Excel(name = "原始样本名称")
    private String oldSampleName;

    /** 序号 */
//    @Excel(name = "序号")
    private Long orderNum;

    /** 样本简称 */
    @Excel(name = "Sample Name",sort = 1)
    private String sampleName;

    /** 样本全称 */
//    @Excel(name = "样本全称")
    private String sampleFullname;

    /** 样本类型 */
//    @Excel(name = "样本类型")
    private String sampleType;

    /** 样本量 */
//    @Excel(name = "样本量")
    private String sampleNum;

    /** 测序No */
//    @Excel(name = "测序No")
    private Long sequencingNo;
    
    /** 测序No */
//    @Excel(name = "测序No")
    private Long analysisNo;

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
    
    public void setAnalysisNo(Long analysisNo) 
    {
        this.analysisNo = analysisNo;
    }

    public Long getAnalysisNo() 
    {
        return analysisNo;
    }
    
    

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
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
            .append("analysisNo", getAnalysisNo())
            .toString();
    }
}
