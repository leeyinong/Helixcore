package com.ruoyi.project.upload.uploadFiles.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.project.upload.uploadFiles.domain.UploadedFiles;

/**
 * 上传文件Mapper接口
 * 
 * @author liyinong
 * @date 2024-08-11
 */
public interface UploadedFilesMapper 
{
    /**
     * 查询上传文件
     * 
     * @param id 上传文件主键
     * @return 上传文件
     */
    public UploadedFiles selectUploadedFilesById(Long id);
    
    /**
     * 查询文件位置
     * 
     * @param fileName 文件名称
     * @return 文件位置
     */
    public String selectFileLocationByName(Long fileName);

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
     * 删除上传文件
     * 
     * @param id 上传文件主键
     * @return 结果
     */
    public int deleteUploadedFilesById(Long id);

    /**
     * 批量删除上传文件
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteUploadedFilesByIds(String[] ids);

    /**
     * 根据sampleNo、reads1删除上传文件信息
     * 
     * @param sampleNo、 reads1
     * @return 结果
     */
	public int deleteUploadedFilesBysampleNoR12(@Param("sampleNo") String sampleNo, @Param("fileType") String reads,@Param("sequencingNo") String sequencingNo);

    /**
     * 根据sampleNo、reads1查询文件路径
     * 
     * @param sampleNo、 reads1
     * @return 结果
     */
	public String selectUploadedFilesBysampleNoR12(@Param("sampleNo") String sampleNo, @Param("fileType") String reads,@Param("sequencingNo") String sequencingNo);
}
