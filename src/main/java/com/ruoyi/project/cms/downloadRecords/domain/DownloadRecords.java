package com.ruoyi.project.cms.downloadRecords.domain;

import com.ruoyi.framework.web.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.Date;

/**
 * 下载记录表 cms_download_records
 * 
 * @author shiling_deng
 * @date 2019-07-31
 */
public class DownloadRecords extends BaseEntity
{
	private static final long serialVersionUID = 1L;
	
	/** ID */
	private String id;
	/** 表名 */
	private String tableName;
	/** 表ID */
	private String tableId;
	/** 会员ID */
	private String memberId;
	/** 下载时间 */
	private Date downTime;
	/** 下载地址 */
	private String downloadUrl;

	public void setId(String id) 
	{
		this.id = id;
	}

	public String getId() 
	{
		return id;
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
	public void setMemberId(String memberId) 
	{
		this.memberId = memberId;
	}

	public String getMemberId() 
	{
		return memberId;
	}
	public void setDownTime(Date downTime) 
	{
		this.downTime = downTime;
	}

	public Date getDownTime() 
	{
		return downTime;
	}
	public void setDownloadUrl(String downloadUrl) 
	{
		this.downloadUrl = downloadUrl;
	}

	public String getDownloadUrl() 
	{
		return downloadUrl;
	}

    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("tableName", getTableName())
            .append("tableId", getTableId())
            .append("memberId", getMemberId())
            .append("downTime", getDownTime())
            .append("downloadUrl", getDownloadUrl())
            .toString();
    }
}
