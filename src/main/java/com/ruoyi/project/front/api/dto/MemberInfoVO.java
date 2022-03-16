package com.ruoyi.project.front.api.dto;

import io.swagger.annotations.ApiModelProperty;

import java.util.Date;

/**
 * 当前登录用户的响应视图
 * @author democxy
 * @version 2022/3/16 22:59
 */
public class MemberInfoVO {

    @ApiModelProperty(value = "会员ID")
    private String id;
    @ApiModelProperty(value = "注册邮箱")
    private String email;
    @ApiModelProperty(value = "会员名称")
    private String username;
    @ApiModelProperty(value = "联系电话")
    private String tel;
    @ApiModelProperty(value = "性别")
    private String sex;
    @ApiModelProperty(value = "头像")
    private String picture;
    @ApiModelProperty(value = "生日")
    private Date birthday;
    @ApiModelProperty(value = "积分")
    private Integer sources;
    @ApiModelProperty(value = "个性签名")
    private String signature;
    @ApiModelProperty(value = "注册时间")
    private Date regitTime;
    @ApiModelProperty(value = "活跃度")
    private Integer activeValue;
    @ApiModelProperty(value = "活跃等级")
    private String activeGrade;
    @ApiModelProperty(value = "会员级别")
    private String grade;
    @ApiModelProperty(value = "会员过期时间")
    private Date arriveTime;
    @ApiModelProperty(value = "账号状态")
    private String status;
    @ApiModelProperty(value = "邀请码")
    private String actCode;
    @ApiModelProperty(value = "最近登录时间")
    private Date laterLoginTime;
    @ApiModelProperty(value = "剩余免费下载次数")
    private Integer freeDowns;
    @ApiModelProperty(value = "是否绑定机器码")
    private String isBindCpu; // 是否绑定机器
    @ApiModelProperty(value = "绑定的机器码")
    private String cpuNo; //绑定的机器码
    @ApiModelProperty(value = "生成的授权码")
    private String accept; //

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getTel() {
        return tel;
    }

    public void setTel(String tel) {
        this.tel = tel;
    }

    public String getSex() {
        return sex;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    public String getPicture() {
        return picture;
    }

    public void setPicture(String picture) {
        this.picture = picture;
    }

    public Date getBirthday() {
        return birthday;
    }

    public void setBirthday(Date birthday) {
        this.birthday = birthday;
    }

    public Integer getSources() {
        return sources;
    }

    public void setSources(Integer sources) {
        this.sources = sources;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }

    public Date getRegitTime() {
        return regitTime;
    }

    public void setRegitTime(Date regitTime) {
        this.regitTime = regitTime;
    }

    public Integer getActiveValue() {
        return activeValue;
    }

    public void setActiveValue(Integer activeValue) {
        this.activeValue = activeValue;
    }

    public String getActiveGrade() {
        return activeGrade;
    }

    public void setActiveGrade(String activeGrade) {
        this.activeGrade = activeGrade;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public Date getArriveTime() {
        return arriveTime;
    }

    public void setArriveTime(Date arriveTime) {
        this.arriveTime = arriveTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getActCode() {
        return actCode;
    }

    public void setActCode(String actCode) {
        this.actCode = actCode;
    }

    public Date getLaterLoginTime() {
        return laterLoginTime;
    }

    public void setLaterLoginTime(Date laterLoginTime) {
        this.laterLoginTime = laterLoginTime;
    }

    public Integer getFreeDowns() {
        return freeDowns;
    }

    public void setFreeDowns(Integer freeDowns) {
        this.freeDowns = freeDowns;
    }

    public String getIsBindCpu() {
        return isBindCpu;
    }

    public void setIsBindCpu(String isBindCpu) {
        this.isBindCpu = isBindCpu;
    }

    public String getCpuNo() {
        return cpuNo;
    }

    public void setCpuNo(String cpuNo) {
        this.cpuNo = cpuNo;
    }

    public String getAccept() {
        return accept;
    }

    public void setAccept(String accept) {
        this.accept = accept;
    }
}
