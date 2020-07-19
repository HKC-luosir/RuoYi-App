package com.ruoyi.project.front.utils;

import com.ruoyi.project.cms.member.domain.Member;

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
}
