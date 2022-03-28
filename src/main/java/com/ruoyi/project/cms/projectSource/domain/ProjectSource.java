package com.ruoyi.project.cms.projectSource.domain;

import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.framework.web.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 项目源码表 cms_project_source
 * 
 * @author shiling_deng
 * @date 2019-07-25
 */
public class ProjectSource extends BaseEntity
{
	private static final long serialVersionUID = 1L;
	
	/** 系统编号 */
	private String id;
	/** 标题 */
	private String title;
	/** 归属类型ID */
	private Long projectType;
	private String projectTypeName; //归属类型名称
	/** 主图 */
	private String mainPic;
	/** 项目标签 */
	private String projectLable;
	private List<String> lebelArray;
	/** 运行环境 */
	private String runtimeEnvironment;
	/** 项目技术 */
	private String projectSkill;
	/** 网盘路径 */
	private String skyDrivePath;
	/** 附件地址 */
	private String fileUrl;
	/** 项目描述 */
	private String projectContent;
	/** 功能演示 */
	private String fuctionContent;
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
	/** 审核状态（0.未审核，1.审核通过，2审核不通过） */
	private String auditType;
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

	/** 下载方式 */
	private String downloadType;

	/**
	 * 发布客户端 PC, H5, APP, WX,
	 */
	private String pubClient;

	/**
	 * 发布类型 1 图文， 2 视频
	 */
	private String pubType;

	public void setId(String id) 
	{
		this.id = id;
	}

	public String getId() 
	{
		return id;
	}
	public void setTitle(String title) 
	{
		this.title = title;
	}

	public String getTitle() 
	{
		return title;
	}
	public void setMainPic(String mainPic) 
	{
		this.mainPic = mainPic;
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

	public String getMainPic()
	{
		return mainPic;
	}
	public void setProjectLable(String projectLable) 
	{
		this.projectLable = projectLable;
		if (StringUtils.isNotBlank(projectLable)) {
			this.lebelArray = Arrays.asList(projectLable.split(","));
		}
	}

	public String getProjectLable() 
	{
		return projectLable;
	}

	public List<String> getLebelArray() {
		return lebelArray;
	}

	public void setRuntimeEnvironment(String runtimeEnvironment)
	{
		this.runtimeEnvironment = runtimeEnvironment;
	}

	public String getRuntimeEnvironment() 
	{
		return runtimeEnvironment;
	}
	public void setProjectSkill(String projectSkill) 
	{
		this.projectSkill = projectSkill;
	}

	public String getProjectSkill() 
	{
		return projectSkill;
	}
	public void setSkyDrivePath(String skyDrivePath) 
	{
		this.skyDrivePath = skyDrivePath;
	}

	public String getSkyDrivePath() 
	{
		return skyDrivePath;
	}
	public void setFileUrl(String fileUrl) 
	{
		this.fileUrl = fileUrl;
	}

	public String getFileUrl() 
	{
		return fileUrl;
	}
	public void setProjectContent(String projectContent) 
	{
		this.projectContent = projectContent;
	}

	public String getProjectContent() 
	{
		return projectContent;
	}
	public void setFuctionContent(String fuctionContent) 
	{
		this.fuctionContent = fuctionContent;
	}

	public String getFuctionContent() 
	{
		return fuctionContent;
	}
	public void setVideoUrl(String videoUrl) 
	{
		this.videoUrl = videoUrl;
	}

	public String getVideoUrl() 
	{
		return videoUrl;
	}
	public void setLookNum(Integer lookNum) 
	{
		this.lookNum = lookNum;
	}

	public Integer getLookNum() 
	{
		return lookNum;
	}
	public void setDownloadIntegral(Integer downloadIntegral) 
	{
		this.downloadIntegral = downloadIntegral;
	}

	public Integer getDownloadIntegral() 
	{
		return downloadIntegral;
	}
	public void setDownloads(Integer downloads) 
	{
		this.downloads = downloads;
	}

	public Integer getDownloads() 
	{
		return downloads;
	}
	public void setCreateDate(Date createDate) 
	{
		this.createDate = createDate;
	}

	public Date getCreateDate() 
	{
		return createDate;
	}
	public void setIsCheck(String isCheck) 
	{
		this.isCheck = isCheck;
	}

	public String getIsCheck() 
	{
		return isCheck;
	}
	public void setIsRecommend(String isRecommend) 
	{
		this.isRecommend = isRecommend;
	}

	public String getIsRecommend() 
	{
		return isRecommend;
	}
	public void setAuditType(String auditType) 
	{
		this.auditType = auditType;
	}

	public String getAuditType() 
	{
		return auditType;
	}
	public void setIsSys(String isSys) 
	{
		this.isSys = isSys;
	}

	public String getIsSys() 
	{
		return isSys;
	}
	public void setRemarks(String remarks) 
	{
		this.remarks = remarks;
	}

	public String getRemarks() 
	{
		return remarks;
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

	public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("title", getTitle())
            .append("mainPic", getMainPic())
            .append("projectLable", getProjectLable())
            .append("runtimeEnvironment", getRuntimeEnvironment())
            .append("projectSkill", getProjectSkill())
            .append("skyDrivePath", getSkyDrivePath())
            .append("fileUrl", getFileUrl())
            .append("projectContent", getProjectContent())
            .append("fuctionContent", getFuctionContent())
            .append("videoUrl", getVideoUrl())
            .append("lookNum", getLookNum())
            .append("downloadIntegral", getDownloadIntegral())
            .append("downloads", getDownloads())
            .append("createDate", getCreateDate())
            .append("isCheck", getIsCheck())
            .append("isRecommend", getIsRecommend())
            .append("auditType", getAuditType())
            .append("isSys", getIsSys())
            .append("remarks", getRemarks())
            .toString();
    }
    
    private String delUrls;

	public String getDelUrls() {
		return delUrls;
	}

	public void setDelUrls(String delUrls) {
		this.delUrls = delUrls;
	}

	public String getDownloadType() {
		return downloadType;
	}

	public void setDownloadType(String downloadType) {
		this.downloadType = downloadType;
	}

	public String getPubClient() {
		return pubClient;
	}

	public void setPubClient(String pubClient) {
		this.pubClient = pubClient;
	}

	public String getPubType() {
		return pubType;
	}

	public void setPubType(String pubType) {
		this.pubType = pubType;
	}

	/**
	 * 查询平台列表
	 */
	private List<String> queryClient;

	public List<String> getQueryClient() {
		return queryClient;
	}

	public void setQueryClient(List<String> queryClient) {
		this.queryClient = queryClient;
	}
}
