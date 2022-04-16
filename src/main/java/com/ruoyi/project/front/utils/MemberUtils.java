package com.ruoyi.project.front.utils;

import com.alibaba.fastjson.JSON;
import com.ruoyi.common.utils.JwtUtil;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.project.cms.member.domain.Member;
import com.ruoyi.project.front.api.dto.MemberInfoVO;
import com.ruoyi.project.front.api.dto.MemberVO;

import javax.servlet.http.HttpServletRequest;

public class MemberUtils {
	/**
	 * 获取当前用户
	 * @param request
	 * @return
	 */
	public static Member currentMember(HttpServletRequest request) {
		Object attribute = request.getSession().getAttribute("member");
		if (attribute!=null && attribute instanceof Member) {
			return (Member)attribute;
		}
		return null;
	}

	public static Member currentMember() {
		Object attribute = ServletUtils.getRequest().getSession().getAttribute("member");
		if (attribute!=null && attribute instanceof Member) {
			return (Member)attribute;
		}
		return null;
	}

	/**
	 * 根据token获取当前用户
	 * @param accessToken
	 * @return
	 */
	public static MemberInfoVO currentMember(String accessToken) {
		return JSON.parseObject(JwtUtil.parseToken(accessToken).getSubject(), MemberInfoVO.class);
	}

	public static MemberInfoVO appCurrentMember() {
		String accessToken = ServletUtils.getRequest().getHeader("accessToken");
		return JSON.parseObject(JwtUtil.parseToken(accessToken).getSubject(), MemberInfoVO.class);
	}
}
