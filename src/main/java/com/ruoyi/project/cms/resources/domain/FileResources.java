package com.ruoyi.project.cms.resources.domain;

import java.util.Date;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.framework.aspectj.lang.annotation.Excel;
import com.ruoyi.framework.web.domain.BaseEntity;

/**
 * 资源管理对象 cms_file_resources
 * 
 * @author democxy
 * @date 2021-05-26
 */
public class FileResources extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 文件编号 */
    private String id;

    /** 文件名称 */
    @Excel(name = "文件名称")
    private String fileName;

    /** 原始名称 */
    @Excel(name = "原始名称")
    private String originalName;

    /** 文件路径 */
    @Excel(name = "文件路径")
    private String filePath;

    /** 存储方式 */
    @Excel(name = "存储方式")
    private String storeModel;

    /** 文件大小 */
    @Excel(name = "文件大小")
    private Long fileSize;

    /** 文件类型 */
    @Excel(name = "文件类型")
    private String fileType;

    /** 文件后缀 */
    @Excel(name = "文件后缀")
    private String fileSuffix;

    /** 业务表名 */
    private String tableName;

    /** 业务ID */
    private String tableId;

    /** 下载次数 */
    @Excel(name = "下载次数")
    private Long downloads;

    /** 上传用户 */
    @Excel(name = "上传用户")
    private String uploadUser;

    /** 上传用户ID */
    private String uploadId;

    /** 上传时间 */
    @Excel(name = "上传时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date uploadTime;

    /** 删除标志 */
    private String delFlag;

    public void setId(String id)
    {
        this.id = id;
    }

    public String getId()
    {
        return id;
    }
    public void setFileName(String fileName)
    {
        this.fileName = fileName;
    }

    public String getFileName()
    {
        return fileName;
    }
    public void setOriginalName(String originalName)
    {
        this.originalName = originalName;
    }

    public String getOriginalName()
    {
        return originalName;
    }
    public void setFilePath(String filePath)
    {
        this.filePath = filePath;
    }

    public String getFilePath()
    {
        return filePath;
    }
    public void setStoreModel(String storeModel)
    {
        this.storeModel = storeModel;
    }

    public String getStoreModel()
    {
        return storeModel;
    }
    public void setFileSize(Long fileSize)
    {
        this.fileSize = fileSize;
    }

    public Long getFileSize()
    {
        return fileSize;
    }
    public void setFileType(String fileType)
    {
        this.fileType = fileType;
    }

    public String getFileType()
    {
        return fileType;
    }
    public void setFileSuffix(String fileSuffix)
    {
        this.fileSuffix = fileSuffix;
    }

    public String getFileSuffix()
    {
        return fileSuffix;
    }
    public void setTableName(String tableName)
    {
        this.tableName = tableName;
    }

    public String getTableName()
    {
        return tableName;
    }
    public void setTableId(String tableId)
    {
        this.tableId = tableId;
    }

    public String getTableId()
    {
        return tableId;
    }
    public void setDownloads(Long downloads)
    {
        this.downloads = downloads;
    }

    public Long getDownloads()
    {
        return downloads;
    }
    public void setUploadUser(String uploadUser)
    {
        this.uploadUser = uploadUser;
    }

    public String getUploadUser()
    {
        return uploadUser;
    }
    public void setUploadId(String uploadId)
    {
        this.uploadId = uploadId;
    }

    public String getUploadId()
    {
        return uploadId;
    }
    public void setUploadTime(Date uploadTime)
    {
        this.uploadTime = uploadTime;
    }

    public Date getUploadTime()
    {
        return uploadTime;
    }
    public void setDelFlag(String delFlag)
    {
        this.delFlag = delFlag;
    }

    public String getDelFlag()
    {
        return delFlag;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("fileName", getFileName())
            .append("originalName", getOriginalName())
            .append("filePath", getFilePath())
            .append("storeModel", getStoreModel())
            .append("fileSize", getFileSize())
            .append("fileType", getFileType())
            .append("fileSuffix", getFileSuffix())
            .append("tableName", getTableName())
            .append("tableId", getTableId())
            .append("downloads", getDownloads())
            .append("uploadUser", getUploadUser())
            .append("uploadId", getUploadId())
            .append("uploadTime", getUploadTime())
            .append("delFlag", getDelFlag())
            .toString();
    }
}
