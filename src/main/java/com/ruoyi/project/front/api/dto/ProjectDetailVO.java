package com.ruoyi.project.front.api.dto;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author democxy
 * @version 2022/3/15 23:58
 */
public class ProjectDetailVO extends ProjectVO {

    @ApiModelProperty(value = "内容详情")
    private String fuctionContent;

    public String getFuctionContent() {
        return fuctionContent;
    }

    public void setFuctionContent(String fuctionContent) {
        this.fuctionContent = fuctionContent;
    }
}
