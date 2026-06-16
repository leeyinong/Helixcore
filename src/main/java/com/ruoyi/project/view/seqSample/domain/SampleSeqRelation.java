package com.ruoyi.project.view.seqSample.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.framework.aspectj.lang.annotation.Excel;
import com.ruoyi.framework.web.domain.BaseEntity;

/**
 * 测序实验样本信息对象 sample_seq_relation
 * 
 * @author liyinong
 * @date 2025-04-11
 */
public class SampleSeqRelation extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 测序实验和样本关联No */
    private Long sampleSeqNo;

    /** 测序实验No */
    @Excel(name = "测序实验No")
    private Long sequencingNo;

    /** 样本No */
    @Excel(name = "样本No")
    private Long sampleNo;

    /** R1系统保存名 */
    @Excel(name = "R1系统保存名")
    private String R1SystemName;

    /** R1原始文件名 */
    @Excel(name = "R1原始文件名")
    private String R1RawName;

    /** R2系统保存名 */
    @Excel(name = "R2系统保存名")
    private String R2SystemName;

    /** R2原始文件名 */
    @Excel(name = "R2原始文件名")
    private String R2RawName;

    /** 备用1 */
    @Excel(name = "备用1")
    private String back1;

    /** 备用2 */
    @Excel(name = "备用2")
    private String back2;

    public void setSampleSeqNo(Long sampleSeqNo) 
    {
        this.sampleSeqNo = sampleSeqNo;
    }

    public Long getSampleSeqNo() 
    {
        return sampleSeqNo;
    }

    public void setSequencingNo(Long sequencingNo) 
    {
        this.sequencingNo = sequencingNo;
    }

    public Long getSequencingNo() 
    {
        return sequencingNo;
    }

    public void setSampleNo(Long sampleNo) 
    {
        this.sampleNo = sampleNo;
    }

    public Long getSampleNo() 
    {
        return sampleNo;
    }

    public void setR1SystemName(String R1SystemName) 
    {
        this.R1SystemName = R1SystemName;
    }

    public String getR1SystemName() 
    {
        return R1SystemName;
    }

    public void setR1RawName(String R1RawName) 
    {
        this.R1RawName = R1RawName;
    }

    public String getR1RawName() 
    {
        return R1RawName;
    }

    public void setR2SystemName(String R2SystemName) 
    {
        this.R2SystemName = R2SystemName;
    }

    public String getR2SystemName() 
    {
        return R2SystemName;
    }

    public void setR2RawName(String R2RawName) 
    {
        this.R2RawName = R2RawName;
    }

    public String getR2RawName() 
    {
        return R2RawName;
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

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("sampleSeqNo", getSampleSeqNo())
            .append("sequencingNo", getSequencingNo())
            .append("sampleNo", getSampleNo())
            .append("R1SystemName", getR1SystemName())
            .append("R1RawName", getR1RawName())
            .append("R2SystemName", getR2SystemName())
            .append("R2RawName", getR2RawName())
            .append("back1", getBack1())
            .append("back2", getBack2())
            .toString();
    }
}
