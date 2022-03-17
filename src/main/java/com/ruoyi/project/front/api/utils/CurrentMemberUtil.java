package com.ruoyi.project.front.api.utils;

import com.alibaba.fastjson.JSON;
import com.ruoyi.common.utils.JwtUtil;
import com.ruoyi.project.front.api.dto.MemberInfoVO;

/**
 * 封装获取在线用户工具方法
 * @author democxy
 * @version 2022/3/17 22:32
 */
public class CurrentMemberUtil {

    /**
     * 根据token获取当前用户
     * @param accessToken
     * @return
     */
    public static MemberInfoVO currentMember(String accessToken) {
        return JSON.parseObject(JwtUtil.parseToken(accessToken).getSubject(), MemberInfoVO.class);
    }
}
