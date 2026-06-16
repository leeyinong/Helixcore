package com.ruoyi.project.system.pipelines.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.framework.aspectj.lang.annotation.Excel;
import com.ruoyi.framework.web.domain.BaseEntity;

/**
 * 系统流程对象 da_pipelines
 * 
 * @author liyinong
 * @date 2025-04-02
 */
public class DaPipelines extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 数据类型id */
    private Long typeNo;

    /** 数据类型名称 */
    @Excel(name = "数据类型名称")
    private String typeName;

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

    /** 备用5 */
    @Excel(name = "备用5")
    private Long back5;

    public void setTypeNo(Long typeNo) 
    {
        this.typeNo = typeNo;
    }

    public Long getTypeNo() 
    {
        return typeNo;
    }

    public void setTypeName(String typeName) 
    {
        this.typeName = typeName;
    }

    public String getTypeName() 
    {
        return typeName;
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

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("typeNo", getTypeNo())
            .append("typeName", getTypeName())
            .append("back1", getBack1())
            .append("back2", getBack2())
            .append("back3", getBack3())
            .append("back4", getBack4())
            .append("back5", getBack5())
            .toString();
    }
}
