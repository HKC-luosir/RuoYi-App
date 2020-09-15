package com.ruoyi.project.front.api.service;

import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.utils.redis.RedisUtil;
import com.ruoyi.project.cms.adHref.domain.AdHref;
import com.ruoyi.project.cms.adHref.service.IAdHrefService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 前端获取广告显示
 * 
 * @author shiling_deng
 * @date 2019-08-02
 */
@Service("adHref")
public class AdHrefService 
{
	@Autowired
	private IAdHrefService adHrefService;
	@Autowired
	RedisUtil redisUtil;
	
	public List<AdHref> getAdHrefs(String type,int pageSize){
		List<AdHref> reList = new ArrayList<AdHref>();
		Object object = redisUtil.get("adHrefs:"+type);
		if (object!=null) {
			reList = JSON.parseArray(object.toString(), AdHref.class);
		}else {
			AdHref querAdHref = new AdHref();
			querAdHref.setType(type);
			PageHelper.startPage(1, pageSize,"sort desc");
			List<AdHref> selectAdHrefList = adHrefService.selectAdHrefList(querAdHref);
			PageInfo<AdHref> pageInfo = new PageInfo<AdHref>(selectAdHrefList);
			reList = pageInfo.getList();
			redisUtil.set("adHrefs:"+type, JSON.toJSONString(reList),60*60*2);
		}
		return reList;
	}
}
