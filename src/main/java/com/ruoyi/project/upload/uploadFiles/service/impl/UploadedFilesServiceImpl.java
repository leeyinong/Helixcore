package com.ruoyi.project.upload.uploadFiles.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.project.upload.uploadFiles.mapper.UploadedFilesMapper;
import com.ruoyi.project.upload.uploadFiles.domain.UploadedFiles;
import com.ruoyi.project.upload.uploadFiles.service.IUploadedFilesService;
import com.ruoyi.common.utils.text.Convert;

/**
 * 上传文件Service业务层处理
 * 
 * @author liyinong
 * @date 2024-08-11
 */
@Service
public class UploadedFilesServiceImpl implements IUploadedFilesService 
{
    @Autowired
    private UploadedFilesMapper uploadedFilesMapper;

    /**
     * 查询上传文件
     * 
     * @param id 上传文件主键
     * @return 上传文件
     */
    @Override
    public UploadedFiles selectUploadedFilesById(Long id)
    {
        return uploadedFilesMapper.selectUploadedFilesById(id);
    }

    /**
     * 查询上传文件列表
     * 
     * @param uploadedFiles 上传文件
     * @return 上传文件
     */
    @Override
    public List<UploadedFiles> selectUploadedFilesList(UploadedFiles uploadedFiles)
    {
        return uploadedFilesMapper.selectUploadedFilesList(uploadedFiles);
    }

    /**
     * 新增上传文件
     * 
     * @param uploadedFiles 上传文件
     * @return 结果
     */
    @Override
    public int insertUploadedFiles(UploadedFiles uploadedFiles)
    {
        return uploadedFilesMapper.insertUploadedFiles(uploadedFiles);
    }

    /**
     * 修改上传文件
     * 
     * @param uploadedFiles 上传文件
     * @return 结果
     */
    @Override
    public int updateUploadedFiles(UploadedFiles uploadedFiles)
    {
        return uploadedFilesMapper.updateUploadedFiles(uploadedFiles);
    }

    /**
     * 批量删除上传文件
     * 
     * @param ids 需要删除的上传文件主键
     * @return 结果
     */
    @Override
    public int deleteUploadedFilesByIds(String ids)
    {
        return uploadedFilesMapper.deleteUploadedFilesByIds(Convert.toStrArray(ids));
    }

    /**
     * 删除上传文件信息
     * 
     * @param id 上传文件主键
     * @return 结果
     */
    @Override
    public int deleteUploadedFilesById(Long id)
    {
        return uploadedFilesMapper.deleteUploadedFilesById(id);
    }

    /**
     * 根据sampleNo、reads1删除上传文件信息
     * 
     * @param sampleNo、 reads1
     * @return 结果
     */
	@Override
	public int deleteUploadedFilesBysampleNoR12(String sampleNo, String reads,String sequencingNo) {
		return uploadedFilesMapper.deleteUploadedFilesBysampleNoR12(sampleNo,reads,sequencingNo);
	}

    /**
     * 根据sampleNo、reads1查询文件路径
     * 
     * @param sampleNo、 reads1
     * @return 结果
     */
	@Override
	public String selectUploadedFilesBysampleNoR12(String sampleNo, String reads,String sequencingNo) {
		return uploadedFilesMapper.selectUploadedFilesBysampleNoR12(sampleNo,reads,sequencingNo);
	}
}
