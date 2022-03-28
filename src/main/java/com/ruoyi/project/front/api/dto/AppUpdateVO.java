package com.ruoyi.project.front.api.dto;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author democxy
 * @version 2022/3/28 21:26
 */
public class AppUpdateVO {
    /**
     * 当前最新版本号
     */
    @ApiModelProperty(value = "最新版本号")
    private String currentVersion;
    /**
     * 是否需要更新
     */
    @ApiModelProperty(value = "是否有更新版本")
    private Boolean isUpdate;

    /**
     * 下载地址
     */
    @ApiModelProperty(value = "最新版本下载地址")
    private String downloadUrl;

    public String getCurrentVersion() {
        return currentVersion;
    }

    public void setCurrentVersion(String currentVersion) {
        this.currentVersion = currentVersion;
    }

    public Boolean getUpdate() {
        return isUpdate;
    }

    public void setUpdate(Boolean update) {
        isUpdate = update;
    }

    public String getDownloadUrl() {
        return downloadUrl;
    }

    public void setDownloadUrl(String downloadUrl) {
        this.downloadUrl = downloadUrl;
    }
}
