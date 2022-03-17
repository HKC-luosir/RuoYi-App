package com.ruoyi.project.front.api.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 分页查询参数封装
 * @author democxy
 * @version 2022/3/17 22:41
 */
@ApiModel
public class PageQueryDTO<T> {
    @ApiModelProperty("当前查询页")
    private Integer pageNum;
    @ApiModelProperty("每页显示数据量")
    private Integer pageSize;
    @ApiModelProperty("查询参数")
    private T queryParam;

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

    public T getQueryParam() {
        return queryParam;
    }

    public void setQueryParam(T queryParam) {
        this.queryParam = queryParam;
    }
}
