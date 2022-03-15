package com.ruoyi.project.front.api.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author democxy
 * @version 2022/3/15 23:34
 */
@ApiModel(value = "")
public class ProjectsDTO {

    @ApiModelProperty(value = "标题")
    private String title;

    @ApiModelProperty(value = "分类ID")
    private String projectType;

    @ApiModelProperty(value = "标签")
    private String projectLable;

    @ApiModelProperty(value = "是否VIP免费")
    private String isVipFree;

    @ApiModelProperty(value = "会员ID")
    private String memberId;

    @ApiModelProperty(value = "是否博客文章")
    private String isBlog;

    @ApiModelProperty(value = "当前页")
    private Integer pageNum;

    @ApiModelProperty(value = "每页查询数量")
    private Integer pageSize;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getProjectType() {
        return projectType;
    }

    public void setProjectType(String projectType) {
        this.projectType = projectType;
    }

    public String getProjectLable() {
        return projectLable;
    }

    public void setProjectLable(String projectLable) {
        this.projectLable = projectLable;
    }

    public String getIsVipFree() {
        return isVipFree;
    }

    public void setIsVipFree(String isVipFree) {
        this.isVipFree = isVipFree;
    }

    public String getMemberId() {
        return memberId;
    }

    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }

    public String getIsBlog() {
        return isBlog;
    }

    public void setIsBlog(String isBlog) {
        this.isBlog = isBlog;
    }

    public Integer getPageNum() {
        return pageNum;
    }

    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }
}
