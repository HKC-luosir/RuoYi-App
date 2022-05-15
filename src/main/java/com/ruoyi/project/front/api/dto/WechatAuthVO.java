package com.ruoyi.project.front.api.dto;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author democxy
 * @version 2022/5/15 9:55
 */
@ApiModel
public class WechatAuthVO {

    @JSONField(name = "session_key")
    @ApiModelProperty(value = "会话密钥")
    private String sessionKey;
    @ApiModelProperty(value = "用户唯一标识")
    private String openid;

    public String getSessionKey() {
        return sessionKey;
    }

    public void setSessionKey(String sessionKey) {
        this.sessionKey = sessionKey;
    }

    public String getOpenid() {
        return openid;
    }

    public void setOpenid(String openid) {
        this.openid = openid;
    }
}
