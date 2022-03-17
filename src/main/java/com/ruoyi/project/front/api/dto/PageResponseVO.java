package com.ruoyi.project.front.api.dto;

import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * 分页查询响应实体
 * @author democxy
 * @version 2022/3/17 22:52
 */
public class PageResponseVO<T> {

    @ApiModelProperty("当前页")
    private int pageNum;
    //每页的数量
    @ApiModelProperty("每页显示的数量")
    private int pageSize;
    //当前页的数量
    @ApiModelProperty("当前页的数量")
    private int size;
    //总页数
    @ApiModelProperty("总页数")
    private int pages;
    //下一页
    @ApiModelProperty("下一页")
    private int nextPage;
    //是否有下一页
    @ApiModelProperty("是否有下一页")
    private boolean hasNextPage = false;
    @ApiModelProperty("数据")
    private List<T> list;

    public int getPageNum() {
        return pageNum;
    }

    public void setPageNum(int pageNum) {
        this.pageNum = pageNum;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public int getPages() {
        return pages;
    }

    public void setPages(int pages) {
        this.pages = pages;
    }


    public int getNextPage() {
        return nextPage;
    }

    public void setNextPage(int nextPage) {
        this.nextPage = nextPage;
    }

    public boolean isHasNextPage() {
        return hasNextPage;
    }

    public void setHasNextPage(boolean hasNextPage) {
        this.hasNextPage = hasNextPage;
    }

    public List<T> getList() {
        return list;
    }

    public void setList(List<T> list) {
        this.list = list;
    }
}
