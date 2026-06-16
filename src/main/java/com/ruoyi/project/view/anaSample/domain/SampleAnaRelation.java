package com.ruoyi.project.view.anaSample.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.framework.aspectj.lang.annotation.Excel;
import com.ruoyi.framework.web.domain.BaseEntity;

/**
 * 分析项目样本信息对象 sample_ana_relation
 * 
 * @author liyinong
 * @date 2025-03-29
 */
public class SampleAnaRelation extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 数据分析和样本关联No */
    private Long sampleAnaNo;

    /** 数据分析No */
    @Excel(name = "数据分析No")
    private Long analysisNo;

    /** 样本No */
    @Excel(name = "样本No")
    private Long sampleNo;
    
	/** 测序No */
    @Excel(name = "测序No")
    private Long sampleSeqNo;

	/** 样本状态 */
    @Excel(name = "样本状态")
    private String status;

    /** 样本重新编组 */
    @Excel(name = "样本重新编组")
    private String downGroup;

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

    public void setSampleAnaNo(Long sampleAnaNo) 
    {
        this.sampleAnaNo = sampleAnaNo;
    }

    public Long getSampleAnaNo() 
    {
        return sampleAnaNo;
    }

    public void setAnalysisNo(Long analysisNo) 
    {
        this.analysisNo = analysisNo;
    }

    public Long getAnalysisNo() 
    {
        return analysisNo;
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

    public void setStatus(String status) 
    {
        this.status = status;
    }

    public String getStatus() 
    {
        return status;
    }

    public void setDownGroup(String downGroup) 
    {
        this.downGroup = downGroup;
    }

    public String getDownGroup() 
    {
        return downGroup;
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

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("sampleAnaNo", getSampleAnaNo())
            .append("analysisNo", getAnalysisNo())
            .append("sampleNo", getSampleNo())
            .append("sampleSeqNo", getSampleSeqNo())
            .append("status", getStatus())
            .append("downGroup", getDownGroup())
            .append("back1", getBack1())
            .append("back2", getBack2())
            .append("back3", getBack3())
            .append("back4", getBack4())
            .toString();
    }
}
