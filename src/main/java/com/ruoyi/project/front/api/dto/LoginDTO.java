package com.ruoyi.project.front.api.dto;

import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;

/**
 * @author democxy
 * @version 2022/3/16 21:26
 */
public class LoginDTO {

    @ApiModelProperty(value = "注册时填写的邮箱")
    @NotBlank(message = "邮箱必填")
    private String eamil;
    @ApiModelProperty(value = "注册时填写的密码")
    @NotBlank(message = "密码必填")
    private String password;

    public String getEamil() {
        return eamil;
    }

    public void setEamil(String eamil) {
        this.eamil = eamil;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
