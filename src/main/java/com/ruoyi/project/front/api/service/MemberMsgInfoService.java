package com.ruoyi.project.front.api.service;

import com.ruoyi.project.cms.memberMsgInfo.service.IMemberMsgInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 用户消息 服务层实现
 * 
 * @author shiling_deng
 * @date 2020-04-01
 */
@Service("msgServer")
public class MemberMsgInfoService
{
	@Autowired
	IMemberMsgInfoService memberMsgInfoService;


	public Integer getCount(String memberId){
		return memberMsgInfoService.contTotal(memberId);
	}

	
}
