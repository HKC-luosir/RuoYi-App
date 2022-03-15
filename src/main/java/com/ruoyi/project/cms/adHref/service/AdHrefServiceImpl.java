package com.ruoyi.project.cms.adHref.service;

import com.ruoyi.common.utils.IdGenUtil;
import com.ruoyi.common.utils.text.Convert;
import com.ruoyi.project.cms.adHref.domain.AdHref;
import com.ruoyi.project.cms.adHref.mapper.AdHrefMapper;
import com.ruoyi.project.front.api.dto.AdsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 广告 服务层实现
 * 
 * @author shiling_deng
 * @date 2019-08-02
 */
@Service
public class AdHrefServiceImpl implements IAdHrefService
{
	@Autowired
	private AdHrefMapper adHrefMapper;

	/**
     * 查询广告信息
     * 
     * @param id 广告ID
     * @return 广告信息
     */
    @Override
	public AdHref selectAdHrefById(String id)
	{
	    return adHrefMapper.selectAdHrefById(id);
	}
	
	/**
     * 查询广告列表
     * 
     * @param adHref 广告信息
     * @return 广告集合
     */
	@Override
	public List<AdHref> selectAdHrefList(AdHref adHref)
	{
	    return adHrefMapper.selectAdHrefList(adHref);
	}
	
    /**
     * 新增广告
     * 
     * @param adHref 广告信息
     * @return 结果
     */
	@Override
	public int insertAdHref(AdHref adHref)
	{
		adHref.setId(IdGenUtil.UUID());
	    return adHrefMapper.insertAdHref(adHref);
	}
	
	/**
     * 修改广告
     * 
     * @param adHref 广告信息
     * @return 结果
     */
	@Override
	public int updateAdHref(AdHref adHref)
	{
	    return adHrefMapper.updateAdHref(adHref);
	}

	/**
     * 删除广告对象
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	@Override
	public int deleteAdHrefByIds(String ids)
	{
		return adHrefMapper.deleteAdHrefByIds(Convert.toStrArray(ids));
	}


	/**
	 * 根据类型获取广告类别
	 *
	 * @param type 类型
	 * @return 广告列表
	 */
	@Override
	public List<AdsVO> getAdsByType(String type) {
		return adHrefMapper.getAdsByType(type);
	}
}
