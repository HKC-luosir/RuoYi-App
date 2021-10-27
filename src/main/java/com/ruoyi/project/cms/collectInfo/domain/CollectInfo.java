package com.ruoyi.project.cms.collectInfo.domain;

import com.ruoyi.framework.web.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.Date;

/**
 * 搜藏表 cms_collect_info
 * 
 * @author shiling_deng
 * @date 2019-09-28
 */
public class CollectInfo extends BaseEntity
{
	private static final long serialVersionUID = 1L;
	
	/** 编号 */
	private String id;
	/** 表名 */
	private String tableName;
	/** 表编号 */
	private String tableId;
	
	private String tableTitle;
	/** 会员编号 */
	private String memberId;
	/** 搜藏时间 */
	private Date collectTime;
	/** 类型 0 收藏 1 浏览 */
	private String type;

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
	public String getTableTitle() {
		return tableTitle;
	}

	public void setTableTitle(String tableTitle) {
		this.tableTitle = tableTitle;
	}

	public void setMemberId(String memberId) 
	{
		this.memberId = memberId;
	}

	public String getMemberId() 
	{
		return memberId;
	}
	public void setCollectTime(Date collectTime) 
	{
		this.collectTime = collectTime;
	}

	public Date getCollectTime() 
	{
		return collectTime;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	@Override
	public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("tableName", getTableName())
            .append("tableId", getTableId())
            .append("memberId", getMemberId())
            .append("collectTime", getCollectTime())
            .toString();
    }
}
