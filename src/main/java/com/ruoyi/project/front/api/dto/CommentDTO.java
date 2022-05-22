package com.ruoyi.project.front.api.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotEmpty;

/**
 * @author democxy
 * @version 2022/5/21 22:21
 */
@ApiModel(value = "评论")
public class CommentDTO {

    /** 表ID */
    @ApiModelProperty(value = "文章ID")
    @NotEmpty
    private String tableId;
    /** 评论内容 */
    @NotEmpty
    @ApiModelProperty(value = "评论内容")
    private String content;
    /** 被回复评论ID */
    @ApiModelProperty(value = "被回复评论ID")
    private String parentId;
    /** @被回复用户昵称 */
    @ApiModelProperty(value = "被回复用户昵称")
    private String parentName;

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

    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        this.parentId = parentId;
    }

    public String getParentName() {
        return parentName;
    }

    public void setParentName(String parentName) {
        this.parentName = parentName;
    }
}
