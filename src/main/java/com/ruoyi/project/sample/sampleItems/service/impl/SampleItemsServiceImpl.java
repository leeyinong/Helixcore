package com.ruoyi.project.sample.sampleItems.service.impl;

import java.util.List;

import javax.validation.Validator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.project.sample.sampleItems.mapper.SampleItemsMapper;
import com.ruoyi.project.experiment.experimentItems.mapper.ExperimentItemsMapper;
import com.ruoyi.project.sample.sampleItems.domain.ExperSampleItems;
import com.ruoyi.project.sample.sampleItems.domain.ProExperSampleItems;
import com.ruoyi.project.sample.sampleItems.domain.SampleItems;
import com.ruoyi.project.sample.sampleItems.service.ISampleItemsService;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.bean.BeanValidators;
import com.ruoyi.common.utils.text.Convert;

/**
 * 样本信息Service业务层处理
 * 
 * @author liyinong
 * @date 2024-07-27
 */
@Service
public class SampleItemsServiceImpl implements ISampleItemsService 
{
	private static final Logger log = LoggerFactory.getLogger(SampleItemsServiceImpl.class);
    @Autowired
    private SampleItemsMapper sampleItemsMapper;

    @Autowired
    private ExperimentItemsMapper experimentItemsMapper;
    
    @Autowired
    protected Validator validator;
    
    /**
     * 查询样本信息
     * 
     * @param sampleNo 样本信息主键
     * @return 样本信息
     */
    @Override
    public SampleItems selectSampleItemsBySampleNo(Long sampleNo)
    {
        return sampleItemsMapper.selectSampleItemsBySampleNo(sampleNo);
    }

    /**
     * 查询样本信息列表
     * 
     * @param sampleItems 样本信息
     * @return 样本信息
     */
    @Override
    public List<SampleItems> selectSampleItemsList(SampleItems sampleItems)
    {
        return sampleItemsMapper.selectSampleItemsList(sampleItems);
    }

    /**
     * 新增样本信息
     * 
     * @param sampleItems 样本信息
     * @return 结果
     */
    @Override
    public int insertSampleItems(SampleItems sampleItems)
    {
        return sampleItemsMapper.insertSampleItems(sampleItems);
    }

    /**
     * 修改样本信息
     * 
     * @param sampleItems 样本信息
     * @return 结果
     */
    @Override
    public int updateSampleItems(SampleItems sampleItems)
    {
        return sampleItemsMapper.updateSampleItems(sampleItems);
    }

    /**
     * 批量删除样本信息
     * 
     * @param sampleNos 需要删除的样本信息主键
     * @return 结果
     */
    @Override
    public int deleteSampleItemsBySampleNos(String sampleNos)
    {
        return sampleItemsMapper.deleteSampleItemsBySampleNos(Convert.toStrArray(sampleNos));
    }

    /**
     * 删除样本信息信息
     * 
     * @param sampleNo 样本信息主键
     * @return 结果
     */
    @Override
    public int deleteSampleItemsBySampleNo(Long sampleNo)
    {
        return sampleItemsMapper.deleteSampleItemsBySampleNo(sampleNo);
    }

    /**
     * 根据projectId查询样本信息
     * 
     * @param sampleNo 样本信息主键
     * @return 样本信息
     */    
	@Override
	public List<SampleItems> selectSampleItemsProjectNo(Long projectNo) {
		return sampleItemsMapper.selectSampleItemsByProjectNo(projectNo);
	}

    /**
     * 根据projectNo查看项目+实验+样本详细信息
     */
	@Override
	public List<ExperSampleItems> selectExperSampleItemsByProjectNo(Long projectNo) {
		return sampleItemsMapper.selectExperSampleItemsByProjectNo(projectNo);
	}

    /**
     * 导入样本信息数据
     * 
     * @param SampleItems 样本数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @return 结果
     */
	@Override
	public String importTestedSample(List<SampleItems> sampleItems, boolean updateSupport, Long experimentNo) {
        if (StringUtils.isNull(sampleItems) || sampleItems.size() == 0)
        {
            throw new ServiceException("导入样本数据不能为空！");
        }
        int successNum = 0;
        int failureNum = 0;
        updateSupport = true;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        for (SampleItems sampleItemsTemp : sampleItems)
        {
        	sampleItemsTemp.setProjectNo(experimentItemsMapper.selectExperimentItemsByExperimentNo(experimentNo).getProjectNo());
        	sampleItemsTemp.setExperimentNo(experimentNo);
            try
            {
                // 验证是否存在这条数据(此处暂时不做校验功能，可之后约定唯一性值后补充)
               // User u = userMapper.selectUserByLoginName(user.getLoginName());
                if (StringUtils.isNull(1))
                {
                    BeanValidators.validateWithException(validator, sampleItemsTemp);
                    this.insertSampleItems(sampleItemsTemp);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "个样本导入成功");
                }
                else if (updateSupport)
                {
                    BeanValidators.validateWithException(validator, sampleItemsTemp);
                    this.insertSampleItems(sampleItemsTemp);
                    successNum++;
                    successMsg.append("<br/>" + successNum + "个样本导入成功");
                }
                else
                {
                    failureNum++;
                    failureMsg.append("<br/>" + failureNum + "样本已存在");
                }
            }
            catch (Exception e)
            {
                failureNum++;
                String msg = "<br/>" + failureNum + "、样本导入失败：";
                failureMsg.append(msg + e.getMessage());
                log.error(msg, e);
            }
        }
        if (failureNum > 0)
        {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
            throw new ServiceException(failureMsg.toString());
        }
        else
        {
            successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：");
        }
        return successMsg.toString();
	}
	
    /**
     * 根据experimentNo查看实验+样本详细信息
     */
	@Override
	public List<ExperSampleItems> selectExperSampleItemsByExperimentNo(Long experimentNo) {
		return sampleItemsMapper.selectExperSampleItemsByExperimentNo(experimentNo);
	}
	
    /**
     * 归档样本
     * @param projectNo 样本信息外键projectNo
     * @return 成功信息
     * 
     */
	@Override
	public int updateSampleItemsExperimentNo(Long experimentNo) {
		return sampleItemsMapper.updateSampleItemsExperimentNo(experimentNo);
	}
	
    /**
     * 解除归档样本
     * @param projectNo 样本信息外键projectNo
     * @return 成功信息
     * 
     */

	@Override
	public int updateSampleItemsExperimentNo0(Long experimentNo) {
		return sampleItemsMapper.updateSampleItemsExperimentNo0(experimentNo);
	}

    /**
     * 根据测序实验No选择样本
     * @param sequencingNo 测序实验编号sequencingNo
     * @return ProExperSampleItems
     * 
     */
	
	@Override
	public List<ProExperSampleItems> selectProExperSampleItemsBySequencingNo(Long sequencingNo) {
		return sampleItemsMapper.selectProExperSampleItemsBySequencingNo(sequencingNo);
	}

    /**
     * 根据测序实验No展示样本
     * @param sequencingNo 测序实验编号sequencingNo
     * @return ProExperSampleItems
     * 
     */
	@Override
	public List<ProExperSampleItems> selectProExperSampleItemsList(ProExperSampleItems proExperSampleItems) {
		return sampleItemsMapper.selectProExperSampleItemsList(proExperSampleItems);
	}

}
