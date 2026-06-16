package com.ruoyi.project.sequencing.sequencingItems.mapper;

import java.util.List;
import com.ruoyi.project.sequencing.sequencingItems.domain.SequencingItems;

/**
 * 测序实验信息Mapper接口
 * 
 * @author liyinong
 * @date 2024-08-02
 */
public interface SequencingItemsMapper 
{
    /**
     * 查询测序实验信息
     * 
     * @param sequencingNo 测序实验信息主键
     * @return 测序实验信息
     */
    public SequencingItems selectSequencingItemsBySequencingNo(Long sequencingNo);

    /**
     * 查询测序实验信息列表
     * 
     * @param sequencingItems 测序实验信息
     * @return 测序实验信息集合
     */
    public List<SequencingItems> selectSequencingItemsList(SequencingItems sequencingItems);

    /**
     * 新增测序实验信息
     * 
     * @param sequencingItems 测序实验信息
     * @return 结果
     */
    public int insertSequencingItems(SequencingItems sequencingItems);

    /**
     * 修改测序实验信息
     * 
     * @param sequencingItems 测序实验信息
     * @return 结果
     */
    public int updateSequencingItems(SequencingItems sequencingItems);

    /**
     * 删除测序实验信息
     * 
     * @param sequencingNo 测序实验信息主键
     * @return 结果
     */
    public int deleteSequencingItemsBySequencingNo(Long sequencingNo);

    /**
     * 批量删除测序实验信息
     * 
     * @param sequencingNos 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteSequencingItemsBySequencingNos(String[] sequencingNos);

    
	public SequencingItems selectSequencingItemsByProjectNo(Long projectNo);
}
