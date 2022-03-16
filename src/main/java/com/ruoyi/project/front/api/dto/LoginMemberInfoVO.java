package com.ruoyi.project.front.api.dto;

import io.swagger.annotations.ApiModelProperty;

import java.util.Date;

/**
 * 登录的用户信息
 * @author democxy
 * @version 2022/3/16 23:22
 */
public class LoginMemberInfoVO {

    @ApiModelProperty(value = "token过期时间")
    private Date expressTime;
    @ApiModelProperty(value = "用户信息")
    private MemberInfoVO memberInfoVO;
    @ApiModelProperty(value = "用户TOKEN")
    private String accessToken;

    public Date getExpressTime() {
        return expressTime;
    }

    public void setExpressTime(Date expressTime) {
        this.expressTime = expressTime;
    }

    public MemberInfoVO getMemberInfoVO() {
        return memberInfoVO;
    }

    public void setMemberInfoVO(MemberInfoVO memberInfoVO) {
        this.memberInfoVO = memberInfoVO;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }
}
