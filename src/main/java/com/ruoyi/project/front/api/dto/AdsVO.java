package com.ruoyi.project.front.api.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author democxy
 * @version 2022/3/15 7:38
 */
@ApiModel(value = "AdsVO", description = "广告数据")
public class AdsVO {

    @ApiModelProperty(value = "广告ID")
    private String id;
    @ApiModelProperty(value = "图片地址")
    private String pic;
    @ApiModelProperty(value = "标题")
    private String name;
    @ApiModelProperty(value = "跳转地址")
    private String href;
    @ApiModelProperty(value = "跳转target")
    private String target;
    @ApiModelProperty(value = "备注")
    private String remarks;

    public AdsVO() {
    }

    public AdsVO(String id, String pic, String name, String href, String target, String remarks) {
        this.id = id;
        this.pic = pic;
        this.name = name;
        this.href = href;
        this.target = target;
        this.remarks = remarks;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPic() {
        return pic;
    }

    public void setPic(String pic) {
        this.pic = pic;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getHref() {
        return href;
    }

    public void setHref(String href) {
        this.href = href;
    }

    public String getTarget() {
        return target;
    }

    public void setTarget(String target) {
        this.target = target;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
