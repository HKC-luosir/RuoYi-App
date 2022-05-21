package com.ruoyi.project.front.api.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author democxy
 * @version 2022/5/21 22:21
 */
@ApiModel(value = "评论")
public class CommentDTO {

    /** 表ID */
    @ApiModelProperty(value = "文章ID")
    private String tableId;
    /** 评论内容 */
    @ApiModelProperty(value = "评论内容")
    private String content;

    public String getTableId() {
        return tableId;
    }

    public void setTableId(String tableId) {
        this.tableId = tableId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
