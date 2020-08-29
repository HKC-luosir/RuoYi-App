package com.ruoyi.project.cms.comment.domain;

import com.ruoyi.framework.web.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.Date;

/**
 * 评论表 cms_comment
 * 
 * @author shiling_deng
 * @date 2019-08-02
 */
public class Comment extends BaseEntity
{
	private static final long serialVersionUID = 1L;
	
	/** 编号 */
	private String id;
	/** 表名 */
	private String tableName;
	/** 表ID */
	private String tableId;
	/** 评论内容 */
	private String content;
	/** 会员id */
	private String createUserId;
	/** 评论人 */
	private String createUser;
	/** 用户头像 */
	private String createUserPic;
	/** 父级编号 */
	private String parentId;
	/** @用户昵称 */
	private String parentName;
	/** 评论时间 */
	private Date createDate;
	/** 审核状态 */
	private String auditType;

	private String auditRemark; //审核备注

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
	public void setContent(String content) 
	{
		this.content = content;
	}

	public String getContent() 
	{
		return content;
	}
	public void setCreateUserId(String createUserId) 
	{
		this.createUserId = createUserId;
	}

	public String getCreateUserId() 
	{
		return createUserId;
	}
	public void setCreateUser(String createUser) 
	{
		this.createUser = createUser;
	}

	public String getCreateUser() 
	{
		return createUser;
	}
	public void setCreateUserPic(String createUserPic) 
	{
		this.createUserPic = createUserPic;
	}

	public String getCreateUserPic() 
	{
		return createUserPic;
	}
	public void setParentId(String parentId) 
	{
		this.parentId = parentId;
	}

	public String getParentId() 
	{
		return parentId;
	}
	public void setParentName(String parentName) 
	{
		this.parentName = parentName;
	}

	public String getParentName() 
	{
		return parentName;
	}
	public void setCreateDate(Date createDate) 
	{
		this.createDate = createDate;
	}

	public Date getCreateDate() 
	{
		return createDate;
	}
	public void setAuditType(String auditType) 
	{
		this.auditType = auditType;
	}

	public String getAuditType() 
	{
		return auditType;
	}

	public String getAuditRemark() {
		return auditRemark;
	}

	public void setAuditRemark(String auditRemark) {
		this.auditRemark = auditRemark;
	}

	public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("tableName", getTableName())
            .append("tableId", getTableId())
            .append("content", getContent())
            .append("createUserId", getCreateUserId())
            .append("createUser", getCreateUser())
            .append("createUserPic", getCreateUserPic())
            .append("parentId", getParentId())
            .append("parentName", getParentName())
            .append("createDate", getCreateDate())
            .append("auditType", getAuditType()).append("auditRemark",getAuditRemark())
            .toString();
    }
}
