package com.ruoyi.project.front.api.dto;

import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 用户注册DTO
 * @author democxy
 * @version 2022/3/18 23:43
 */
public class RegitDTO {

    @ApiModelProperty(value = "邮箱地址")
    @NotBlank(message = "邮箱必填")
    @Email(message = "请输入正确的邮箱地址")
    private String eamil;
    @ApiModelProperty(value = "用户昵称")
    @NotBlank(message = "用户昵称必填")
    @Size(max = 20)
    private String username;
    @ApiModelProperty(value = "密码")
    @NotBlank(message = "密码必填")
    @Size(min = 6, max = 12)
    private String password;
    @ApiModelProperty(value = "邮箱验证码信息")
    private CheckCodeVO emailCodeInfo;

    public String getEamil() {
        return eamil;
    }

    public void setEamil(String eamil) {
        this.eamil = eamil;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public CheckCodeVO getEmailCodeInfo() {
        return emailCodeInfo;
    }

    public void setEmailCodeInfo(CheckCodeVO emailCodeInfo) {
        this.emailCodeInfo = emailCodeInfo;
    }
}
