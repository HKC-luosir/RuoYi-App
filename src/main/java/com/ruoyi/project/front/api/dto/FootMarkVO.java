package com.ruoyi.project.front.api.dto;

import io.swagger.annotations.ApiModelProperty;

import java.util.Date;

/**
 * @author democxy
 * @version 2022/3/17 23:05
 */
public class FootMarkVO {
    /** 编号 */
    @ApiModelProperty(value = "足迹ID")
    private String id;
    /** 表名 */
    @ApiModelProperty(value = "文章类型")
    private String tableName;
    /** 表编号 */
    @ApiModelProperty(value = "文章ID")
    private String tableId;

    @ApiModelProperty(value = "文章标题")
    private String tableTitle;
    /** 会员编号 */
    @ApiModelProperty(value = "归属用户")
    private String memberId;
    /** 搜藏时间 */
    @ApiModelProperty(value = "痕迹时间")
    private Date collectTime;
    @ApiModelProperty(value = "足迹类型")
    private String type;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public String getTableId() {
        return tableId;
    }

    public void setTableId(String tableId) {
        this.tableId = tableId;
    }

    public String getTableTitle() {
        return tableTitle;
    }

    public void setTableTitle(String tableTitle) {
        this.tableTitle = tableTitle;
    }

    public String getMemberId() {
        return memberId;
    }

    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }

    public Date getCollectTime() {
        return collectTime;
    }

    public void setCollectTime(Date collectTime) {
        this.collectTime = collectTime;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
