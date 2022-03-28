package com.ruoyi.project.front.api.dto;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author democxy
 * @version 2022/3/28 21:24
 */
public class AppUpdateDTO {
    /**
     * 版本号
     */
    @ApiModelProperty(value = "版本号")
    private String version;
    /**
     * 系统平台 安卓或者IOS
     */
    @ApiModelProperty(value = "系统平台，android或者ios")
    private String platform;

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }
}
