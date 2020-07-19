package com.ruoyi.project.system.notice.service;

import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.redis.RedisUtil;
import com.ruoyi.project.system.notice.domain.Notice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service("noticeService")
public class NoticeService {

	@Autowired
    INoticeService noticeService;
	@Autowired
    RedisUtil redisUtil;
	
	
	public List<Notice> getNotices(Integer pageSize, String noticeType, String orderBy){
		List<Notice> list = new ArrayList<Notice>();
		//先从缓存获取数据，缓存没有再从数据库获取数据
		Object object = redisUtil.get("notices:"+noticeType+":"+orderBy);
		if (object!=null) {
			list = JSON.parseArray(object.toString(), Notice.class);
		}else {
			Notice queryNotice = new Notice();
			if (StringUtils.isNotEmpty(noticeType)) {
				queryNotice.setNoticeType(noticeType);
			}
			PageHelper.startPage(1, pageSize,orderBy);
			List<Notice> selectNoticeList = noticeService.selectNoticeList(queryNotice);
			PageInfo<Notice> pageInfo = new PageInfo<Notice>(selectNoticeList);
			list = pageInfo.getList();
			//将数据缓存2小时
			redisUtil.set("notices:"+noticeType+":"+orderBy, JSON.toJSONString(list), 60*60*2);
		}
		return list;
	}
	
}
