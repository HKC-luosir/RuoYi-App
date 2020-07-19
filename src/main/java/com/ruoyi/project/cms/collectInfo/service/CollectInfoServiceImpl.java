package com.ruoyi.project.cms.collectInfo.service;

import com.ruoyi.common.utils.text.Convert;
import com.ruoyi.project.cms.collectInfo.domain.CollectInfo;
import com.ruoyi.project.cms.collectInfo.mapper.CollectInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 搜藏 服务层实现
 * 
 * @author shiling_deng
 * @date 2019-09-28
 */
@Service
public class CollectInfoServiceImpl implements ICollectInfoService 
{
	@Autowired
	private CollectInfoMapper collectInfoMapper;

	/**
     * 查询搜藏信息
     * 
     * @param id 搜藏ID
     * @return 搜藏信息
     */
    @Override
	public CollectInfo selectCollectInfoById(String id)
	{
	    return collectInfoMapper.selectCollectInfoById(id);
	}
	
	/**
     * 查询搜藏列表
     * 
     * @param collectInfo 搜藏信息
     * @return 搜藏集合
     */
	@Override
	public List<CollectInfo> selectCollectInfoList(CollectInfo collectInfo)
	{
	    return collectInfoMapper.selectCollectInfoList(collectInfo);
	}
	
    /**
     * 新增搜藏
     * 
     * @param collectInfo 搜藏信息
     * @return 结果
     */
	@Override
	public int insertCollectInfo(CollectInfo collectInfo)
	{
	    return collectInfoMapper.insertCollectInfo(collectInfo);
	}
	
	/**
     * 修改搜藏
     * 
     * @param collectInfo 搜藏信息
     * @return 结果
     */
	@Override
	public int updateCollectInfo(CollectInfo collectInfo)
	{
	    return collectInfoMapper.updateCollectInfo(collectInfo);
	}

	/**
     * 删除搜藏对象
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	@Override
	public int deleteCollectInfoByIds(String ids)
	{
		return collectInfoMapper.deleteCollectInfoByIds(Convert.toStrArray(ids));
	}
	
}
