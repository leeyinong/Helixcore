package com.ruoyi.project.upload.uploadFiles.service;

import java.util.List;
import com.ruoyi.project.upload.uploadFiles.domain.UploadedFiles;

/**
 * 上传文件Service接口
 * 
 * @author liyinong
 * @date 2024-08-11
 */
public interface IUploadedFilesService 
{
    /**
     * 查询上传文件
     * 
     * @param id 上传文件主键
     * @return 上传文件
     */
    public UploadedFiles selectUploadedFilesById(Long id);

    /**
     * 查询上传文件列表
     * 
     * @param uploadedFiles 上传文件
     * @return 上传文件集合
     */
    public List<UploadedFiles> selectUploadedFilesList(UploadedFiles uploadedFiles);

    /**
     * 新增上传文件
     * 
     * @param uploadedFiles 上传文件
     * @return 结果
     */
    public int insertUploadedFiles(UploadedFiles uploadedFiles);

    /**
     * 修改上传文件
     * 
     * @param uploadedFiles 上传文件
     * @return 结果
     */
    public int updateUploadedFiles(UploadedFiles uploadedFiles);

    /**
     * 批量删除上传文件
     * 
     * @param ids 需要删除的上传文件主键集合
     * @return 结果
     */
    public int deleteUploadedFilesByIds(String ids);

    /**
     * 删除上传文件信息
     * 
     * @param id 上传文件主键
     * @return 结果
     */
    public int deleteUploadedFilesById(Long id);

    /**
     * 根据sampleNo、reads1删除上传文件信息
     * 
     * @param sampleNo、 reads1
     * @return 结果
     */
	public int deleteUploadedFilesBysampleNoR12(String sampleNo, String reads, String sequencingNo);

    /**
     * 根据sampleNo、reads1查询文件路径
     * @param sequencingNo 
     * 
     * @param sampleNo、 reads1
     * @return 结果
     */
	public String selectUploadedFilesBysampleNoR12(String sampleNo, String reads, String sequencingNo);
}
