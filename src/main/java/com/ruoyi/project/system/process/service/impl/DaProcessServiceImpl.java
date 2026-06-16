package com.ruoyi.project.system.process.service.impl;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.hibernate.service.spi.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.ruoyi.project.system.process.mapper.DaProcessMapper;
import com.ruoyi.project.experiment.experimentItems.domain.ExperimentItems;
import com.ruoyi.project.system.pipelines.domain.DaPipelines;
import com.ruoyi.project.system.pipelines.mapper.DaPipelinesMapper;
import com.ruoyi.project.system.process.domain.DaProcess;
import com.ruoyi.project.system.process.service.IDaProcessService;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.text.Convert;
import com.ruoyi.framework.web.domain.AjaxResult;

/**
 * 流程步骤Service业务层处理
 * 
 * @author liyinong
 * @date 2025-04-02
 */
@Service
public class DaProcessServiceImpl implements IDaProcessService 
{
    @Autowired
    private DaProcessMapper daProcessMapper;
    
    @Autowired
    private DaPipelinesMapper daPipelinesMapper;

    /**
     * 查询流程步骤
     * 
     * @param flowNo 流程步骤主键
     * @return 流程步骤
     */
    @Override
    public DaProcess selectDaProcessByFlowNo(Long flowNo)
    {
        return daProcessMapper.selectDaProcessByFlowNo(flowNo);
    }

    /**
     * 查询流程步骤列表
     * 
     * @param daProcess 流程步骤
     * @return 流程步骤
     */
    @Override
    public List<DaProcess> selectDaProcessList(DaProcess daProcess)
    {
        return daProcessMapper.selectDaProcessList(daProcess);
    }

    /**
     * 新增流程步骤
     * 
     * @param daProcess 流程步骤
     * @return 结果
     */
    @Override
    @Transactional
    public int insertDaProcess(DaProcess daProcess)
    {
        int result = daProcessMapper.insertDaProcess(daProcess);
        
        if (result > 0) {
            try {
                // 2. 获取关联的流水线目录（假设daProcess包含pipelineId字段）
                DaPipelines pipeline = daPipelinesMapper.selectDaPipelinesByTypeNo(daProcess.getTypeNo());
                if (pipeline == null || pipeline.getBack1() == null) {
                    throw new ServiceException("关联的流水线目录不存在");
                }
                
                // 3. 安全处理目录名称
                String sanitizedName = sanitizeDirectoryName(daProcess.getFlowName());
                
                // 4. 构建完整路径（跨平台兼容）
                Path basePath = Paths.get(pipeline.getBack1());
                Path processPath = basePath.resolve(sanitizedName);
                
                // 5. 创建主目录（支持多级创建）
                Files.createDirectories(processPath);
                
                // 6. 创建标准子目录
                Map<String, Path> dirPaths = new LinkedHashMap<>();
                dirPaths.put("config", processPath.resolve("config"));
                dirPaths.put("script", processPath.resolve("script"));
                dirPaths.put("view", processPath.resolve("view")); // 根据实际需要调整目录名

                for (Map.Entry<String, Path> entry : dirPaths.entrySet()) {
                    Files.createDirectories(entry.getValue());
                }
                
                // 7. 更新回写路径到数据库
                daProcess.setBack1(processPath.toAbsolutePath().toString());
                daProcess.setConfigPath(dirPaths.get("config").toAbsolutePath().toString());
                daProcess.setScriptPath(dirPaths.get("script").toAbsolutePath().toString());
                daProcess.setJsonPath(dirPaths.get("view").toAbsolutePath().toString());
                daProcessMapper.updateDaProcess(daProcess);
                
            } catch (IOException e) {
                // 触发事务回滚
                throw new ServiceException("目录结构创建失败: " + e.getMessage(), e);
            }
        }
        return result;
    }
    
    private String sanitizeDirectoryName(String name) {
        // 替换非法字符为下划线
        return name.replaceAll("[\\\\/:*?\"<>|\\.]", "_");
    }

    /**
     * 修改流程步骤
     * 
     * @param daProcess 流程步骤
     * @return 结果
     */
    @Override
    public int updateDaProcess(DaProcess daProcess)
    {
        return daProcessMapper.updateDaProcess(daProcess);
    }

    /**
     * 批量删除流程步骤
     * 
     * @param flowNos 需要删除的流程步骤主键
     * @return 结果
     */
    @Override
    public int deleteDaProcessByFlowNos(String flowNos)
    {
        return daProcessMapper.deleteDaProcessByFlowNos(Convert.toStrArray(flowNos));
    }

    /**
     * 删除流程步骤信息
     * 
     * @param flowNo 流程步骤主键
     * @return 结果
     */
    @Override
    public int deleteDaProcessByFlowNo(Long flowNo)
    {
        return daProcessMapper.deleteDaProcessByFlowNo(flowNo);
    }
    
    /**
     * 根据typeNo查询流程下的步骤信息
     */
	@Override
	public List<ExperimentItems> selectDaProcessByTypeNo(Long typeNo) {
		return daProcessMapper.selectDaProcessByTypeNo(typeNo);
	}
    /**
     * 上传流程文件
     */
	@Override
	@Transactional
	public AjaxResult uploadProcessFile(MultipartFile file, String flowNo, String dirType) {
        try {
            // 1. 获取基础路径
            DaProcess process = daProcessMapper.selectDaProcessByFlowNo(Long.parseLong(flowNo));
            Path basePath = Paths.get(process.getBack1()).resolve(dirType);

            // 2. 使用框架工具类上传
            String uploadPath = FileUploadUtils.uploadNo(basePath.toString(), file);
            return AjaxResult.success("上传成功").put("path", uploadPath);
        } catch (IOException e) {
            throw new ServiceException("文件上传失败：" + e.getMessage());
        }
	}
}
