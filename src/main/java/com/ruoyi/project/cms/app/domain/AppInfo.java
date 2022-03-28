package com.ruoyi.project.cms.app.domain;

import java.util.Date;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.framework.aspectj.lang.annotation.Excel;
import com.ruoyi.framework.web.domain.BaseEntity;

/**
 * 安装包管理对象 cms_app_info
 * 
 * @author democxy
 * @date 2022-03-28
 */
public class AppInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 系统ID */
    private Long id;

    /** app版本号 */
    @Excel(name = "app版本号")
    private String appVersion;

    /** app平台 */
    @Excel(name = "app平台")
    private String appClient;

    /** 上传时间 */
    @Excel(name = "上传时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date uploadTime;

    /** 下载次数 */
    @Excel(name = "下载次数")
    private Long downs;

    /** 文件地址 */
    @Excel(name = "文件地址")
    private String fileUrl;

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }
    public void setAppVersion(String appVersion)
    {
        this.appVersion = appVersion;
    }

    public String getAppVersion()
    {
        return appVersion;
    }
    public void setAppClient(String appClient)
    {
        this.appClient = appClient;
    }

    public String getAppClient()
    {
        return appClient;
    }
    public void setUploadTime(Date uploadTime)
    {
        this.uploadTime = uploadTime;
    }

    public Date getUploadTime()
    {
        return uploadTime;
    }
    public void setDowns(Long downs)
    {
        this.downs = downs;
    }

    public Long getDowns()
    {
        return downs;
    }
    public void setFileUrl(String fileUrl)
    {
        this.fileUrl = fileUrl;
    }

    public String getFileUrl()
    {
        return fileUrl;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("appVersion", getAppVersion())
            .append("appClient", getAppClient())
            .append("uploadTime", getUploadTime())
            .append("downs", getDowns())
            .append("fileUrl", getFileUrl())
            .toString();
    }
}
