package com.ruoyi.project.front.api.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author democxy
 * @version 2022/3/18 23:22
 */
@ApiModel(value = "验证码")
public class CheckCodeVO {
    @ApiModelProperty(value = "验证码标识")
    private String codeKey;
    @ApiModelProperty(value = "验证码值")
    private String codeValue;

    public String getCodeKey() {
        return codeKey;
    }

    public void setCodeKey(String codeKey) {
        this.codeKey = codeKey;
    }

    public String getCodeValue() {
        return codeValue;
    }

    public void setCodeValue(String codeValue) {
        this.codeValue = codeValue;
    }
}
