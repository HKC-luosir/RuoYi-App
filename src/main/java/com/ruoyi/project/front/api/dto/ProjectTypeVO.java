package com.ruoyi.project.front.api.dto;

import io.swagger.annotations.ApiModelProperty;

/**
 * 新闻类目响应视图
 * @author democxy
 * @version 2022/3/16 7:21
 */
public class ProjectTypeVO {

    /** 编号 */
    @ApiModelProperty(value = "类目ID")
    private Long id;

    @ApiModelProperty(value = "类目名称")
    private String name;

    /** 父菜单名称 */
    @ApiModelProperty(value = "父级类目名称")
    private String parentName;

    /** 父菜单ID */
    @ApiModelProperty(value = "父级类目ID")
    private Long parentId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getParentName() {
        return parentName;
    }

    public void setParentName(String parentName) {
        this.parentName = parentName;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }
}
