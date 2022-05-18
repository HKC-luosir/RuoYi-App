package com.ruoyi.project.cms.collectInfo.mapper;

import com.ruoyi.project.cms.collectInfo.domain.CollectInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 搜藏 数据层
 * 
 * @author shiling_deng
 * @date 2019-09-28
 */
public interface CollectInfoMapper 
{
	/**
     * 查询搜藏信息
     * 
     * @param id 搜藏ID
     * @return 搜藏信息
     */
	public CollectInfo selectCollectInfoById(String id);
	
	/**
     * 查询搜藏列表
     * 
     * @param collectInfo 搜藏信息
     * @return 搜藏集合
     */
	public List<CollectInfo> selectCollectInfoList(CollectInfo collectInfo);
	
	/**
     * 新增搜藏
     * 
     * @param collectInfo 搜藏信息
     * @return 结果
     */
	public int insertCollectInfo(CollectInfo collectInfo);
	
	/**
     * 修改搜藏
     * 
     * @param collectInfo 搜藏信息
     * @return 结果
     */
	public int updateCollectInfo(CollectInfo collectInfo);

	/**
	 * 迁移账号
	 * @param newMemberId
	 * @param oldMemberId
	 * @return
	 */
	int removalMember(@Param("oldMemberId") String oldMemberId, @Param("newMemberId") String newMemberId);
	
	/**
     * 删除搜藏
     * 
     * @param id 搜藏ID
     * @return 结果
     */
	public int deleteCollectInfoById(String id);
	
	/**
     * 批量删除搜藏
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	public int deleteCollectInfoByIds(String[] ids);
	
}