package com.ruoyi.project.upload.uploadFiles.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.framework.aspectj.lang.annotation.Excel;
import com.ruoyi.framework.web.domain.BaseEntity;

/**
 * 上传文件对象 sys_uploaded_files
 * 
 * @author liyinong
 * @date 2024-08-11
 */
public class UploadedFiles extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 文件id */
    private Long id;

    /** 文件名称 */
    @Excel(name = "文件名称")
    private String fileName;
    
    /** 文件名称 */
    @Excel(name = "文件名称")
    private String originalFilename;

    /** 文件存储路径 */
    @Excel(name = "文件存储路径")
    private String filePath;

    /** 上传时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "上传时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date uploadTime;

    /** 文件类型 */
    @Excel(name = "文件类型")
    private String fileType;

    /** 样本No */
    @Excel(name = "样本No")
    private Long sampleNo;

	/** 测序No */
    @Excel(name = "测序No")
    private Long sequencingNo;

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setFileName(String fileName) 
    {
        this.fileName = fileName;
    }

    public String getFileName() 
    {
        return fileName;
    }
    
    public void setOriginalFilename(String originalFilename) 
    {
        this.originalFilename = originalFilename;
    }

    public String getOriginalFilename() 
    {
        return originalFilename;
    }

    public void setFilePath(String filePath) 
    {
        this.filePath = filePath;
    }

    public String getFilePath() 
    {
        return filePath;
    }

    public void setUploadTime(Date uploadTime) 
    {
        this.uploadTime = uploadTime;
    }

    public Date getUploadTime() 
    {
        return uploadTime;
    }

    public void setFileType(String fileType) 
    {
        this.fileType = fileType;
    }

    public String getFileType() 
    {
        return fileType;
    }

    public void setSampleNo(Long sampleNo) 
    {
        this.sampleNo = sampleNo;
    }

    public Long getSampleNo() 
    {
        return sampleNo;
    }
    
    public Long getSequencingNo() {
		return sequencingNo;
	}

	public void setSequencingNo(Long sequencingNo) {
		this.sequencingNo = sequencingNo;
	}
    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("fileName", getFileName())
            .append("originalFilename", getOriginalFilename())
            .append("filePath", getFilePath())
            .append("uploadTime", getUploadTime())
            .append("fileType", getFileType())
            .append("sampleNo", getSampleNo())
            .append("sequencingNo", getSequencingNo())
            .toString();
    }
}
