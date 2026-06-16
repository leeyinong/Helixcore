package com.ruoyi.project.system.process.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.framework.aspectj.lang.annotation.Excel;
import com.ruoyi.framework.web.domain.BaseEntity;

/**
 * 流程步骤对象 da_process
 * 
 * @author liyinong
 * @date 2025-04-02
 */
public class DaProcess extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 流程No */
    private Long flowNo;

    /** 流程名称 */
    @Excel(name = "流程名称")
    private String flowName;

    /** 外键关联数据类型 */
    @Excel(name = "外键关联数据类型")
    private Long typeNo;

    /** 脚本文件路径 */
    @Excel(name = "脚本文件路径")
    private String scriptPath;

    /** JSON文件路径 */
    @Excel(name = "JSON文件路径")
    private String jsonPath;

    /** 参数文件路径 */
    @Excel(name = "参数文件路径")
    private String configPath;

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

    public void setFlowNo(Long flowNo) 
    {
        this.flowNo = flowNo;
    }

    public Long getFlowNo() 
    {
        return flowNo;
    }

    public void setFlowName(String flowName) 
    {
        this.flowName = flowName;
    }

    public String getFlowName() 
    {
        return flowName;
    }

    public void setTypeNo(Long typeNo) 
    {
        this.typeNo = typeNo;
    }

    public Long getTypeNo() 
    {
        return typeNo;
    }

    public void setScriptPath(String scriptPath) 
    {
        this.scriptPath = scriptPath;
    }

    public String getScriptPath() 
    {
        return scriptPath;
    }

    public void setJsonPath(String jsonPath) 
    {
        this.jsonPath = jsonPath;
    }

    public String getJsonPath() 
    {
        return jsonPath;
    }

    public void setConfigPath(String configPath) 
    {
        this.configPath = configPath;
    }

    public String getConfigPath() 
    {
        return configPath;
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
            .append("flowNo", getFlowNo())
            .append("flowName", getFlowName())
            .append("typeNo", getTypeNo())
            .append("scriptPath", getScriptPath())
            .append("jsonPath", getJsonPath())
            .append("configPath", getConfigPath())
            .append("back1", getBack1())
            .append("back2", getBack2())
            .append("back3", getBack3())
            .append("back4", getBack4())
            .append("back5", getBack5())
            .toString();
    }
}
