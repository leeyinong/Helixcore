package com.ruoyi.project.system.pipelines.service.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.hibernate.service.spi.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ruoyi.project.system.pipelines.mapper.DaPipelinesMapper;
import com.ruoyi.project.analysis.analysisitems.domain.AnalysisItems;
import com.ruoyi.project.system.pipelines.domain.DaPipelines;
import com.ruoyi.project.system.pipelines.service.IDaPipelinesService;
import com.ruoyi.common.utils.text.Convert;

/**
 * 系统流程Service业务层处理
 * 
 * @author liyinong
 * @date 2025-04-02
 */
@Service
public class DaPipelinesServiceImpl implements IDaPipelinesService 
{
	// 设置分析脚本根目录
    @Value("${ruoyi.pipelinesroot}")
    private String ROOT_PIPLINES_DIR;
    
    @Autowired
    private DaPipelinesMapper daPipelinesMapper;

    /**
     * 查询系统流程
     * 
     * @param typeNo 系统流程主键
     * @return 系统流程
     */
    @Override
    public DaPipelines selectDaPipelinesByTypeNo(Long typeNo)
    {
        return daPipelinesMapper.selectDaPipelinesByTypeNo(typeNo);
    }

    /**
     * 查询系统流程列表
     * 
     * @param daPipelines 系统流程
     * @return 系统流程
     */
    @Override
    public List<DaPipelines> selectDaPipelinesList(DaPipelines daPipelines)
    {
        return daPipelinesMapper.selectDaPipelinesList(daPipelines);
    }

    /**
     * 新增系统流程
     * 
     * @param daPipelines 系统流程
     * @return 结果
     */
    @Override
    @Transactional
    public int insertDaPipelines(DaPipelines daPipelines)
    {
        int result = daPipelinesMapper.insertDaPipelines(daPipelines);
        if (result > 0) {
            try {
                // 使用NIO API处理跨平台路径
                Path rootPath = Paths.get(ROOT_PIPLINES_DIR);
                String typeName = sanitizeFilename(daPipelines.getTypeName());
                
                // 构建完整路径
                Path pipelinePath = rootPath.resolve(typeName);
                
                // 创建目录（自动处理多级目录）
                if (!Files.exists(pipelinePath)) {
                    Files.createDirectories(pipelinePath);
                }
                
                // 转换为平台标准绝对路径
                String absolutePath = pipelinePath.toAbsolutePath().toString();
                
                // 更新字段
                daPipelines.setBack1(absolutePath);
                daPipelinesMapper.updateDaPipelines(daPipelines);
                
            } catch (IOException e) {
                throw new ServiceException("目录创建失败: " + e.getMessage(), e);
            }
        }
        return result;
    }
    // 文件名合法性过滤（处理跨平台特殊字符）
    private String sanitizeFilename(String name) {
        // 过滤所有操作系统保留字符
        return name.replaceAll("[\\\\/:*?\"<>|]", "_");
    }

    /**
     * 修改系统流程
     * 
     * @param daPipelines 系统流程
     * @return 结果
     */
    @Override
    public int updateDaPipelines(DaPipelines daPipelines)
    {
        return daPipelinesMapper.updateDaPipelines(daPipelines);
    }

    /**
     * 批量删除系统流程
     * 
     * @param typeNos 需要删除的系统流程主键
     * @return 结果
     */
    @Override
    public int deleteDaPipelinesByTypeNos(String typeNos)
    {
        return daPipelinesMapper.deleteDaPipelinesByTypeNos(Convert.toStrArray(typeNos));
    }

    /**
     * 删除系统流程信息
     * 
     * @param typeNo 系统流程主键
     * @return 结果
     */
    @Override
    public int deleteDaPipelinesByTypeNo(Long typeNo)
    {
        return daPipelinesMapper.deleteDaPipelinesByTypeNo(typeNo);
    }
}
