package com.ruoyi.project.sequencing.sequencingItems.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.project.sequencing.sequencingItems.mapper.SequencingItemsMapper;
import com.ruoyi.project.sequencing.sequencingItems.domain.SequencingItems;
import com.ruoyi.project.sequencing.sequencingItems.service.ISequencingItemsService;
import com.ruoyi.project.system.user.mapper.UserMapper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.text.Convert;
import com.ruoyi.framework.aspectj.lang.annotation.DataScope;

/**
 * 测序实验信息Service业务层处理
 * 
 * @author liyinong
 * @date 2024-08-02
 */
@Service
public class SequencingItemsServiceImpl implements ISequencingItemsService 
{
    @Autowired
    private SequencingItemsMapper sequencingItemsMapper;
    
    @Autowired
    private UserMapper userMapper;

    /**
     * 查询测序实验信息
     * 
     * @param sequencingNo 测序实验信息主键
     * @return 测序实验信息
     */
    @Override
    public SequencingItems selectSequencingItemsBySequencingNo(Long sequencingNo)
    {
        return sequencingItemsMapper.selectSequencingItemsBySequencingNo(sequencingNo);
    }

    /**
     * 查询测序实验信息列表
     * 
     * @param sequencingItems 测序实验信息
     * @return 测序实验信息
     */
    @Override
    @DataScope(deptAlias = "s", userAlias = "s")
    public List<SequencingItems> selectSequencingItemsList(SequencingItems sequencingItems)
    {
        return sequencingItemsMapper.selectSequencingItemsList(sequencingItems);
    }

    /**
     * 新增测序实验信息
     * 
     * @param sequencingItems 测序实验信息
     * @return 结果
     */
    @Override
    public int insertSequencingItems(SequencingItems sequencingItems)
    {
    	Long[] posts = sequencingItems.getPostIds();
    	if (StringUtils.isNotNull(posts))
        {
         // 添加选择的联系人的邮箱电话等信息
            for (Long userId : sequencingItems.getPostIds())
            {
            	sequencingItems.setContactName(userMapper.selectUserById(userId).getUserName());
            	sequencingItems.setEmail(userMapper.selectUserById(userId).getEmail());
            	sequencingItems.setPhone(userMapper.selectUserById(userId).getPhonenumber());
            	sequencingItems.setAddress(userMapper.selectUserById(userId).getRemark());
            	sequencingItems.setOrganization(userMapper.selectUserById(userId).getDept().getDeptName());
            }
        }
        return sequencingItemsMapper.insertSequencingItems(sequencingItems);
    }

    /**
     * 修改测序实验信息
     * 
     * @param sequencingItems 测序实验信息
     * @return 结果
     */
    @Override
    public int updateSequencingItems(SequencingItems sequencingItems)
    {
    	Long[] posts = sequencingItems.getPostIds();
    	if (StringUtils.isNotNull(posts))
        {
         // 添加选择的联系人的邮箱电话等信息
            for (Long userId : sequencingItems.getPostIds())
            {
            	sequencingItems.setContactName(userMapper.selectUserById(userId).getUserName());
            	sequencingItems.setEmail(userMapper.selectUserById(userId).getEmail());
            	sequencingItems.setPhone(userMapper.selectUserById(userId).getPhonenumber());
            	sequencingItems.setAddress(userMapper.selectUserById(userId).getRemark());
            	sequencingItems.setOrganization(userMapper.selectUserById(userId).getDept().getDeptName());
            }
        }
        return sequencingItemsMapper.updateSequencingItems(sequencingItems);
    }

    /**
     * 批量删除测序实验信息
     * 
     * @param sequencingNos 需要删除的测序实验信息主键
     * @return 结果
     */
    @Override
    public int deleteSequencingItemsBySequencingNos(String sequencingNos)
    {
        return sequencingItemsMapper.deleteSequencingItemsBySequencingNos(Convert.toStrArray(sequencingNos));
    }

    /**
     * 删除测序实验信息信息
     * 
     * @param sequencingNo 测序实验信息主键
     * @return 结果
     */
    @Override
    public int deleteSequencingItemsBySequencingNo(Long sequencingNo)
    {
        return sequencingItemsMapper.deleteSequencingItemsBySequencingNo(sequencingNo);
    }
}
