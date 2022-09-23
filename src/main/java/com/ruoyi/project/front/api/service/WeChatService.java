package com.ruoyi.project.front.api.service;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.ruoyi.common.exception.AppAuthException;
import com.ruoyi.common.utils.IdGenUtil;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.project.cms.member.domain.Member;
import com.ruoyi.project.cms.member.service.IMemberService;
import com.ruoyi.project.cms.memberOpenidRef.domain.MemberOpenidRef;
import com.ruoyi.project.cms.memberOpenidRef.service.IMemberOpenidRefService;
import com.ruoyi.project.cms.memberSorcesChange.domain.MemberSorcesChange;
import com.ruoyi.project.cms.memberSorcesChange.service.IMemberSorcesChangeService;
import com.ruoyi.project.front.api.dto.LoginMemberInfoVO;
import com.ruoyi.project.front.api.dto.WechatAuthVO;
import com.ruoyi.project.front.api.dto.WechatUserInfoDTO;
import com.ruoyi.project.front.emums.OpenIdTypeEnums;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.Date;
import java.util.Objects;

/**
 * @author democxy
 * @version 2022/5/15 10:10
 */
@Service
public class WeChatService {


    private static final String LOGIN_URL = "https://api.weixin.qq.com/sns/jscode2session?appid={}&secret={}&js_code={}&grant_type=authorization_code";
    private static final String APP_ID = "wx7387f3c5c6a282d0";
    private static final String SECRET = "71e8d58f71cbe16c0f2a716e364d1e1f";

    @Autowired
    RestTemplate restTemplate;

    @Autowired
    IMemberService memberService;
    @Autowired
    IMemberOpenidRefService memberOpenidRefService;
    @Autowired
    AuthAppServiceImpl authAppService;
    @Autowired
    IMemberSorcesChangeService memberSorcesChangeService;

    @Transactional(rollbackFor = Exception.class)
    public LoginMemberInfoVO login(WechatUserInfoDTO wechatUserInfoDTO) {
        String authUrl = StrUtil.format(LOGIN_URL, APP_ID, SECRET, wechatUserInfoDTO.getCode());
        String responseStr = restTemplate.getForObject(authUrl, String.class);
        WechatAuthVO wechatAuthVO = JSON.parseObject(responseStr, WechatAuthVO.class);
        if (Objects.nonNull(wechatAuthVO) && StringUtils.isEmpty(wechatAuthVO.getOpenid())) {
            throw new AppAuthException(4001, "授权失败, 请重新授权！");
        }
        LoginMemberInfoVO loginMemberInfoVO = authAppService.login(wechatAuthVO.getOpenid());
        if (Objects.nonNull(loginMemberInfoVO)) {
            return loginMemberInfoVO;
        }
        // 没有注册 先注册再登录
        Member inserMember = new Member();
        inserMember.setUsername(wechatUserInfoDTO.getNickName());
        inserMember.setSex(String.valueOf(wechatUserInfoDTO.getGender()));
        inserMember.setPicture( wechatUserInfoDTO.getAvatarUrl());
        inserMember.setSources(Integer.valueOf(0));
        inserMember.setStatus("1");
        inserMember.setRegitTime(new Date());
        inserMember.setGrade("0");
        inserMember.setId(IdGenUtil.snowflakeId());
        inserMember.setLaterLoginTime(new Date());
        inserMember.setActiveValue(1);
        inserMember.setActiveGrade("LV1");
        inserMember.setFreeDowns(0);//设置默认的免费下载次数为0
        memberService.insertMember(inserMember);
        if (StringUtils.isNotEmpty(wechatUserInfoDTO.getUserId())) {
            Member member = memberService.selectMemberById(wechatUserInfoDTO.getUserId());
            // 下发通知
            MemberSorcesChange memberSorcesChange = new MemberSorcesChange();
            memberSorcesChange.setMemberId(member.getId());
            memberSorcesChange.setOldSources(member.getSources());
            memberSorcesChange.setChangeSources(200);
            memberSorcesChange.setLaterSources(member.getSources() + 200);
            memberSorcesChange.setChangeTime(new Date());
            memberSorcesChange.setRemark("邀请用户注册奖励积分。");
            memberSorcesChange.setId(IdGenUtil.snowflakeId());
            memberSorcesChangeService.insertMemberSorcesChange(memberSorcesChange);
            member.setSources(member.getSources() + 200);
            memberService.updateMember(member);
        }
        //插入关系表
        MemberOpenidRef insertMemberOpenidRef = new MemberOpenidRef();
        insertMemberOpenidRef.setOpenId(wechatAuthVO.getOpenid());
        insertMemberOpenidRef.setMemberId(inserMember.getId());
        insertMemberOpenidRef.setType(OpenIdTypeEnums.WE_CHAT.getType());
        insertMemberOpenidRef.setId(IdGenUtil.snowflakeId());
        memberOpenidRefService.insertMemberOpenidRef(insertMemberOpenidRef);
        // 返回登录信息
        LoginMemberInfoVO login = authAppService.login(wechatAuthVO.getOpenid());
        return login;
    }
}
