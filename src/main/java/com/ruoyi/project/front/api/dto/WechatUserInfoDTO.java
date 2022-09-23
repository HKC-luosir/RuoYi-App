package com.ruoyi.project.front.api.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author democxy
 * @version 2022/5/15 10:02
 */
@ApiModel("微信小程序授权用户")
public class WechatUserInfoDTO {

    @ApiModelProperty(value = "微信用户名")
    private String nickName;
    @ApiModelProperty(value = "性别")
    private Integer gender;
    @ApiModelProperty(value = "语言")
    private String language;
    @ApiModelProperty(value = "归属城市")
    private String city;
    @ApiModelProperty(value = "归属省")
    private String province;
    @ApiModelProperty(value = "归属国家")
    private String country;
    @ApiModelProperty(value = "头像")
    private String avatarUrl;
    @ApiModelProperty(value = "登录凭证")
    private String code;
    @ApiModelProperty(value = "推荐用户ID")
    private String userId;

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
