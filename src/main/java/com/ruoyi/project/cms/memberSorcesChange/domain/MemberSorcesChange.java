package com.ruoyi.project.cms.memberSorcesChange.domain;

import com.ruoyi.framework.web.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.Date;

/**
 * 积分变更记录
表 cms_member_sorces_change
 * 
 * @author shiling_deng
 * @date 2019-09-28
 */
public class MemberSorcesChange extends BaseEntity
{
	private static final long serialVersionUID = 1L;
	
	/** ID */
	private String id;
	/** 会员ID */
	private String memberId;
	/** 变更前积分 */
	private Integer oldSources;
	/** 变更积分 */
	private Integer changeSources;
	/** 变更后积分 */
	private Integer laterSources;
	/** 变更时间 */
	private Date changeTime;

	public void setId(String id) 
	{
		this.id = id;
	}

	public String getId() 
	{
		return id;
	}
	public void setMemberId(String memberId) 
	{
		this.memberId = memberId;
	}

	public String getMemberId() 
	{
		return memberId;
	}
	public void setOldSources(Integer oldSources) 
	{
		this.oldSources = oldSources;
	}

	public Integer getOldSources() 
	{
		return oldSources;
	}
	public void setChangeSources(Integer changeSources) 
	{
		this.changeSources = changeSources;
	}

	public Integer getChangeSources() 
	{
		return changeSources;
	}
	public void setLaterSources(Integer laterSources) 
	{
		this.laterSources = laterSources;
	}

	public Integer getLaterSources() 
	{
		return laterSources;
	}
	public void setChangeTime(Date changeTime) 
	{
		this.changeTime = changeTime;
	}

	public Date getChangeTime() 
	{
		return changeTime;
	}

    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("memberId", getMemberId())
            .append("oldSources", getOldSources())
            .append("changeSources", getChangeSources())
            .append("laterSources", getLaterSources())
            .append("changeTime", getChangeTime())
            .append("remark", getRemark())
            .toString();
    }
}
