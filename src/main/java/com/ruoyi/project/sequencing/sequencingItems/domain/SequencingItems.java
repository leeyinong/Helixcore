package com.ruoyi.project.sequencing.sequencingItems.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.framework.aspectj.lang.annotation.Excel;
import com.ruoyi.framework.web.domain.BaseEntity;

/**
 * 测序实验信息对象 sequencing_items
 * 
 * @author liyinong
 * @date 2024-08-02
 */
public class SequencingItems extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 测序No */
    private Long sequencingNo;

    /** 测序时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "测序时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date sequencingDate;

    /** 样本数量 */
    @Excel(name = "样本数量")
    private Long sampleNubmer;

    /** 送样人 */
    @Excel(name = "送样人")
    private String submitter;

    /** 测序平台 */
    @Excel(name = "测序平台")
    private String sequencingPlatform;
    
	/** 测序类型 */
    @Excel(name = "测序类型")
    private String sequencingType;
    
    /** 备用1 */
    @Excel(name = "测序类型")
    private String back1;
    
    /** 备用2 */
    @Excel(name = "测序类型")
    private String back2;
    
    /** 备用3 */
    @Excel(name = "测序类型")
    private String back3;

    /** 联系人 */
    @Excel(name = "联系人")
    private String contactName;

    /** 邮箱 */
    @Excel(name = "邮箱")
    private String email;

    /** 手机号码 */
    @Excel(name = "手机号码")
    private String phone;

    /** 组织机构 */
    @Excel(name = "组织机构")
    private String organization;

    /** 地址 */
    @Excel(name = "地址")
    private String address;
    
    /** 用户ID */
    private Long userId;

    /** 部门ID */
    private Long deptId;
    
    /** 联系人选择 */
    private Long[] postIds;

    public void setSequencingNo(Long sequencingNo) 
    {
        this.sequencingNo = sequencingNo;
    }

    public Long getSequencingNo() 
    {
        return sequencingNo;
    }

    public void setSequencingDate(Date sequencingDate) 
    {
        this.sequencingDate = sequencingDate;
    }

    public Date getSequencingDate() 
    {
        return sequencingDate;
    }

    public void setSampleNubmer(Long sampleNubmer) 
    {
        this.sampleNubmer = sampleNubmer;
    }

    public Long getSampleNubmer() 
    {
        return sampleNubmer;
    }

    public void setSubmitter(String submitter) 
    {
        this.submitter = submitter;
    }

    public String getSubmitter() 
    {
        return submitter;
    }

    public void setSequencingPlatform(String sequencingPlatform) 
    {
        this.sequencingPlatform = sequencingPlatform;
    }

    public String getSequencingPlatform() 
    {
        return sequencingPlatform;
    }

    public void setContactName(String contactName) 
    {
        this.contactName = contactName;
    }

    public String getContactName() 
    {
        return contactName;
    }

    public void setEmail(String email) 
    {
        this.email = email;
    }

    public String getEmail() 
    {
        return email;
    }

    public void setPhone(String phone) 
    {
        this.phone = phone;
    }

    public String getPhone() 
    {
        return phone;
    }

    public void setOrganization(String organization) 
    {
        this.organization = organization;
    }

    public String getOrganization() 
    {
        return organization;
    }

    public void setAddress(String address) 
    {
        this.address = address;
    }

    public String getAddress() 
    {
        return address;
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
    
	public Long[] getPostIds() {
		return postIds;
	}

	public void setPostIds(Long[] postIds) {
		this.postIds = postIds;
	}
	
    public String getSequencingType() {
		return sequencingType;
	}

	public void setSequencingType(String sequencingType) {
		this.sequencingType = sequencingType;
	}

	public String getBack1() {
		return back1;
	}

	public void setBack1(String back1) {
		this.back1 = back1;
	}

	public String getBack2() {
		return back2;
	}

	public void setBack2(String back2) {
		this.back2 = back2;
	}

	public String getBack3() {
		return back3;
	}

	public void setBack3(String back3) {
		this.back3 = back3;
	}

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("sequencingNo", getSequencingNo())
            .append("sequencingDate", getSequencingDate())
            .append("sampleNubmer", getSampleNubmer())
            .append("submitter", getSubmitter())
            .append("sequencingPlatform", getSequencingPlatform())
            .append("contactName", getContactName())
            .append("email", getEmail())
            .append("phone", getPhone())
            .append("organization", getOrganization())
            .append("address", getAddress())
            .append("userId", getUserId())
            .append("deptId", getDeptId())
            .append("sequencingType", getSequencingType())
            .append("back1", getBack1())
            .append("back2", getBack2())
            .append("back3", getBack3())
            .toString();
    }
}
