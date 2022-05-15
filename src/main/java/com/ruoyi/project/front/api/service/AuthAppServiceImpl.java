package com.ruoyi.project.front.api.service;

import cn.hutool.crypto.SecureUtil;
import com.alibaba.fastjson.JSON;
import com.ruoyi.common.exception.AppAuthException;
import com.ruoyi.common.exception.BusinessException;
import com.ruoyi.common.utils.JwtUtil;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.redis.RedisUtil;
import com.ruoyi.project.cms.member.domain.Member;
import com.ruoyi.project.cms.member.service.IMemberService;
import com.ruoyi.project.cms.memberOpenidRef.domain.MemberOpenidRef;
import com.ruoyi.project.cms.memberOpenidRef.service.IMemberOpenidRefService;
import com.ruoyi.project.front.api.dto.LoginDTO;
import com.ruoyi.project.front.api.dto.LoginMemberInfoVO;
import com.ruoyi.project.front.api.dto.MemberInfoVO;
import io.jsonwebtoken.Claims;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;

/**
 * @author democxy
 * @version 2022/3/16 22:08
 */
@Service
public class AuthAppServiceImpl {

    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private IMemberService memberService;
    @Autowired
    private IMemberOpenidRefService memberOpenidRefService;

    /**
     * 用户登录
     * @param loginDTO 登录账号信息
     * @return 登录成功的授权token
     */
    public LoginMemberInfoVO login(LoginDTO loginDTO) {
        Member member = memberService.selectMemberByEamil(loginDTO.getEamil());
        if (Objects.isNull(member)) {
            throw new AppAuthException(4002, "邮箱不存在");
        }
        if (!StringUtils.equals(SecureUtil.md5(loginDTO.getEamil() + loginDTO.getPassword()), member.getPassword())) {
            throw new AppAuthException(4003, "密码错误，请重试！");
        }
        // 更新最近登录时间
        member.setLaterLoginTime(new Date());
        memberService.updateMember(member);
        String accessToken = JwtUtil.signToken(member.getId(), JSON.toJSONString(member), 60 * 60 *24);
        Claims claims = JwtUtil.parseToken(accessToken);
        LoginMemberInfoVO loginMemberInfoVO = new LoginMemberInfoVO();
        loginMemberInfoVO.setExpressTime(claims.getExpiration());
        MemberInfoVO memberInfoVO = new MemberInfoVO();
        BeanUtils.copyProperties(member, memberInfoVO);
        loginMemberInfoVO.setMemberInfoVO(memberInfoVO);
        loginMemberInfoVO.setAccessToken(accessToken);
        return loginMemberInfoVO;
    }

    /**
     * 根据openId登录
     * @param openId
     * @return
     */
    public LoginMemberInfoVO login(String openId) {
        MemberOpenidRef memberOpenidRef = memberOpenidRefService.selectMemberOpenidRefByOpenId(openId);
        if (Objects.isNull(memberOpenidRef)) {
            return null;
        }
        Member member = memberService.selectMemberById(memberOpenidRef.getMemberId());
        // 更新最近登录时间
        member.setLaterLoginTime(new Date());
        memberService.updateMember(member);
        String accessToken = JwtUtil.signToken(member.getId(), JSON.toJSONString(member), 60 * 60 *24);
        Claims claims = JwtUtil.parseToken(accessToken);
        LoginMemberInfoVO loginMemberInfoVO = new LoginMemberInfoVO();
        loginMemberInfoVO.setExpressTime(claims.getExpiration());
        MemberInfoVO memberInfoVO = new MemberInfoVO();
        BeanUtils.copyProperties(member, memberInfoVO);
        loginMemberInfoVO.setMemberInfoVO(memberInfoVO);
        loginMemberInfoVO.setAccessToken(accessToken);
        return loginMemberInfoVO;
    }
}
