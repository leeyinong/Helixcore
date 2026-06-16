package com.ruoyi.project.project.projectItems.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.framework.aspectj.lang.annotation.Excel;
import com.ruoyi.framework.web.domain.BaseEntity;

/**
 * 研究项目信息对象 project_items
 * 
 * @author liyinong
 * @date 2024-07-26
 */
public class ProjectItems extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 项目No */
    private Long projectNo;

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

    /** 用户ID */
    private Long userId;

    /** 部门ID */
    private Long deptId;
    
    /** 是否为公共数据 */
    private String ispublic;

	/** 查看权限人员 */
    private String haveRole;
    
    /** 查看权限人员关联信息组 */
    private Long[] postIds;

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

	public Long[] getPostIds() {
		return postIds;
	}

	public void setPostIds(Long[] postIds) {
		this.postIds = postIds;
	}

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("projectNo", getProjectNo())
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
            .append("userId", getUserId())
            .append("deptId", getDeptId())
            .append("ispublic", getIspublic())
            .append("haveRole", getHaveRole())
            .append("postIds", getPostIds())
            .toString();
    }
}
