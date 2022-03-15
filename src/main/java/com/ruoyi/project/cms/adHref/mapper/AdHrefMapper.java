package com.ruoyi.project.cms.adHref.mapper;

import com.ruoyi.project.cms.adHref.domain.AdHref;
import com.ruoyi.project.front.api.dto.AdsVO;

import java.util.List;

/**
 * 广告 数据层
 * 
 * @author shiling_deng
 * @date 2019-08-02
 */
public interface AdHrefMapper 
{
	/**
     * 查询广告信息
     * 
     * @param id 广告ID
     * @return 广告信息
     */
	public AdHref selectAdHrefById(String id);
	
	/**
     * 查询广告列表
     * 
     * @param adHref 广告信息
     * @return 广告集合
     */
	public List<AdHref> selectAdHrefList(AdHref adHref);
	
	/**
     * 新增广告
     * 
     * @param adHref 广告信息
     * @return 结果
     */
	public int insertAdHref(AdHref adHref);
	
	/**
     * 修改广告
     * 
     * @param adHref 广告信息
     * @return 结果
     */
	public int updateAdHref(AdHref adHref);
	
	/**
     * 删除广告
     * 
     * @param id 广告ID
     * @return 结果
     */
	public int deleteAdHrefById(String id);
	
	/**
     * 批量删除广告
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	public int deleteAdHrefByIds(String[] ids);

	/**
	 * 根据广告类型获取广告列表
	 * @param type
	 * @return
	 */
	List<AdsVO> getAdsByType(String type);
}