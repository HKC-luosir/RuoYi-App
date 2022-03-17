package com.ruoyi.project.front.api.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 我的足迹查询参数封装
 * @author democxy
 * @version 2022/3/17 22:40
 */
@ApiModel("足迹查询参数")
public class FootMarkQueryDTO {

    @ApiModelProperty(value = "查询类型: 0收藏，1浏览")
    private String type;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
