package com.ruoyi.project.front.api.dto;

import java.util.Date;

/**
 * 文章视图
 * @author democxy
 * @version 2022/3/15 8:09
 */
public class ProjectVO {

    /** 系统编号 */
    private String id;
    /** 标题 */
    private String title;
    /** 归属类型ID */
    private Long projectType;

    //归属类型名称
    private String projectTypeName;
    /** 主图 */
    private String mainPic;
    /** 项目标签 */
    private String projectLable;
    /** 运行环境 */
    private String runtimeEnvironment;
    /** 项目技术 */
    private String projectSkill;
    /** 附件地址 */
    private String fileUrl;
    /** 项目描述 */
    private String projectContent;
    /** 短视频链接 */
    private String videoUrl;
    /** 浏览量 */
    private Integer lookNum;
    /** 下载积分 */
    private Integer downloadIntegral;
    /** 下载次数 */
    private Integer downloads;
    /** 创建时间 */
    private Date createDate;
    /** 是否验证 */
    private String isCheck;
    /** 是否推荐 */
    private String isRecommend;
    /** 是否系统文章 */
    private String isSys;
    /** 备注 */
    private String remarks;
    /** //会员是否免费 */
    private String isVipFree;
    /** 会员ID */
    private String memberId;
    /** 是否博客文章 */
    private String isBlog;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Long getProjectType() {
        return projectType;
    }

    public void setProjectType(Long projectType) {
        this.projectType = projectType;
    }

    public String getProjectTypeName() {
        return projectTypeName;
    }

    public void setProjectTypeName(String projectTypeName) {
        this.projectTypeName = projectTypeName;
    }

    public String getMainPic() {
        return mainPic;
    }

    public void setMainPic(String mainPic) {
        this.mainPic = mainPic;
    }

    public String getProjectLable() {
        return projectLable;
    }

    public void setProjectLable(String projectLable) {
        this.projectLable = projectLable;
    }

    public String getRuntimeEnvironment() {
        return runtimeEnvironment;
    }

    public void setRuntimeEnvironment(String runtimeEnvironment) {
        this.runtimeEnvironment = runtimeEnvironment;
    }

    public String getProjectSkill() {
        return projectSkill;
    }

    public void setProjectSkill(String projectSkill) {
        this.projectSkill = projectSkill;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public String getProjectContent() {
        return projectContent;
    }

    public void setProjectContent(String projectContent) {
        this.projectContent = projectContent;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public Integer getLookNum() {
        return lookNum;
    }

    public void setLookNum(Integer lookNum) {
        this.lookNum = lookNum;
    }

    public Integer getDownloadIntegral() {
        return downloadIntegral;
    }

    public void setDownloadIntegral(Integer downloadIntegral) {
        this.downloadIntegral = downloadIntegral;
    }

    public Integer getDownloads() {
        return downloads;
    }

    public void setDownloads(Integer downloads) {
        this.downloads = downloads;
    }

    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    public String getIsCheck() {
        return isCheck;
    }

    public void setIsCheck(String isCheck) {
        this.isCheck = isCheck;
    }

    public String getIsRecommend() {
        return isRecommend;
    }

    public void setIsRecommend(String isRecommend) {
        this.isRecommend = isRecommend;
    }

    public String getIsSys() {
        return isSys;
    }

    public void setIsSys(String isSys) {
        this.isSys = isSys;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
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
}
