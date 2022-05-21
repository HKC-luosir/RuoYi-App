package com.ruoyi.project.front.api.dto;

import io.swagger.annotations.ApiModelProperty;

import java.util.Date;

/**
 * @author democxy
 * @version 2022/5/21 21:47
 */
public class CommentVO {
    /** 编号 */
    @ApiModelProperty(value = "评论编号")
    private String id;
    /** 表ID */
    @ApiModelProperty(value = "文章ID")
    private String tableId;
    /** 评论内容 */
    @ApiModelProperty(value = "评论内容")
    private String content;
    /** 会员id */
    @ApiModelProperty(value = "评论用户")
    private String createUserId;
    /** 评论人 */
    @ApiModelProperty(value = "评论用户名称")
    private String createUser;
    /** 用户头像 */
    @ApiModelProperty(value = "评论用户头像")
    private String createUserPic;
    /** 父级编号 */
    @ApiModelProperty(value = "父级评论")
    private String parentId;
    /** @用户昵称 */
    @ApiModelProperty(value = "被回复用户昵称")
    private String parentName;
    /** 评论时间 */
    @ApiModelProperty(value = "评论时间")
    private Date createDate;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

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

    public String getCreateUserId() {
        return createUserId;
    }

    public void setCreateUserId(String createUserId) {
        this.createUserId = createUserId;
    }

    public String getCreateUser() {
        return createUser;
    }

    public void setCreateUser(String createUser) {
        this.createUser = createUser;
    }

    public String getCreateUserPic() {
        return createUserPic;
    }

    public void setCreateUserPic(String createUserPic) {
        this.createUserPic = createUserPic;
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

    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }
}
