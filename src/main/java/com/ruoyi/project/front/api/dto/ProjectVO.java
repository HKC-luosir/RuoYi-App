package com.ruoyi.project.front.api.dto;

import com.ruoyi.common.utils.StringUtils;
import io.swagger.annotations.ApiModelProperty;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 文章视图
 * @author democxy
 * @version 2022/3/15 8:09
 */
public class ProjectVO {

    /** 系统编号 */
    @ApiModelProperty(value = "文章ID")
    private String id;
    /** 标题 */
    @ApiModelProperty(value = "文章标题")
    private String title;
    /** 归属类型ID */
    @ApiModelProperty(value = "类目ID")
    private Long projectType;

    //归属类型名称
    @ApiModelProperty(value = "归属类目名称")
    private String projectTypeName;
    /** 主图 */
    @ApiModelProperty(value = "主图地址")
    private String mainPic;
    /** 项目标签 */
    @ApiModelProperty(value = "项目标签")
    private String projectLable;
    @ApiModelProperty(value = "项目标签，数组形式")
    private List<String> lebelArray;
    /** 运行环境 */
    @ApiModelProperty(value = "运行环境")
    private String runtimeEnvironment;
    /** 项目技术 */
    @ApiModelProperty(value = "项目技术")
    private String projectSkill;
    /** 附件地址 */
    @ApiModelProperty(value = "附件地址")
    private String fileUrl;
    /** 项目描述 */
    @ApiModelProperty(value = "简介")
    private String projectContent;
    /** 短视频链接 */
    @ApiModelProperty(value = "短视频URL")
    private String videoUrl;
    /** 浏览量 */
    @ApiModelProperty(value = "浏览量")
    private Integer lookNum;
    /** 下载积分 */
    @ApiModelProperty(value = "下载需要积分")
    private Integer downloadIntegral;
    /** 下载次数 */
    @ApiModelProperty(value = "下载次数")
    private Integer downloads;
    /** 创建时间 */
    @ApiModelProperty(value = "发布时间")
    private Date createDate;
    /** 是否验证 */
    @ApiModelProperty(value = "是否验证")
    private String isCheck;
    /** 是否推荐 */
    @ApiModelProperty(value = "是否推荐")
    private String isRecommend;
    /** 是否系统文章 */
    @ApiModelProperty(value = "是否系统文章")
    private String isSys;
    /** 备注 */
    @ApiModelProperty(value = "备注")
    private String remarks;
    /** //会员是否免费 */
    @ApiModelProperty(value = "是否VIP免费资源")
    private String isVipFree;
    /** 是否博客文章 */
    @ApiModelProperty(value = "是否博客文章")
    private String isBlog;
    @ApiModelProperty(value = "作者信息")
    private MemberVO author;
    @ApiModelProperty(value = "文章所有的图片链接")
    private List<String> urls;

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
        if (StringUtils.isNotBlank(projectLable)) {
            this.lebelArray = Arrays.asList(projectLable.split(","));
        }
    }

    public List<String> getLebelArray() {
        return lebelArray;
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

    public String getIsBlog() {
        return isBlog;
    }

    public void setIsBlog(String isBlog) {
        this.isBlog = isBlog;
    }

    public MemberVO getAuthor() {
        return author;
    }

    public void setAuthor(MemberVO author) {
        this.author = author;
    }

    public List<String> getUrls() {
        return urls;
    }

    public void setUrls(List<String> urls) {
        this.urls = urls;
    }
}
