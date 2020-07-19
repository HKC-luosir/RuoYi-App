package com.ruoyi.project.cms.memberMsgInfo.domain;

import com.ruoyi.framework.web.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.Date;

/**
 * 用户消息表 cms_member_msg_info
 * 
 * @author shiling_deng
 * @date 2020-04-01
 */
public class MemberMsgInfo extends BaseEntity
{
	private static final long serialVersionUID = 1L;
	
	/**  */
	private Integer id;
	/** 发送人 */
	private String sendUser;
	/** 发送时间 */
	private Date sendTime;
	/** 消息内容 */
	private String sendMsg;
	/** 接收人 */
	private String receiveUser;
	/** 是否已读 */
	private String isRead;
	/** 阅读时间 */
	private Date readTime;
	/** 是否系统消息 */
	private String isSys;

	public void setId(Integer id) 
	{
		this.id = id;
	}

	public Integer getId() 
	{
		return id;
	}
	public void setSendUser(String sendUser) 
	{
		this.sendUser = sendUser;
	}

	public String getSendUser() 
	{
		return sendUser;
	}
	public void setSendTime(Date sendTime) 
	{
		this.sendTime = sendTime;
	}

	public Date getSendTime() 
	{
		return sendTime;
	}
	public void setSendMsg(String sendMsg) 
	{
		this.sendMsg = sendMsg;
	}

	public String getSendMsg() 
	{
		return sendMsg;
	}
	public void setReceiveUser(String receiveUser) 
	{
		this.receiveUser = receiveUser;
	}

	public String getReceiveUser() 
	{
		return receiveUser;
	}
	public void setIsRead(String isRead) 
	{
		this.isRead = isRead;
	}

	public String getIsRead() 
	{
		return isRead;
	}
	public void setReadTime(Date readTime) 
	{
		this.readTime = readTime;
	}

	public Date getReadTime() 
	{
		return readTime;
	}
	public void setIsSys(String isSys) 
	{
		this.isSys = isSys;
	}

	public String getIsSys() 
	{
		return isSys;
	}

    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("sendUser", getSendUser())
            .append("sendTime", getSendTime())
            .append("sendMsg", getSendMsg())
            .append("receiveUser", getReceiveUser())
            .append("isRead", getIsRead())
            .append("readTime", getReadTime())
            .append("isSys", getIsSys())
            .toString();
    }
}
