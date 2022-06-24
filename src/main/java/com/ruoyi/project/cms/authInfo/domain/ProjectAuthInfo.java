package com.ruoyi.project.cms.authInfo.domain;

import java.util.Date;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.framework.aspectj.lang.annotation.Excel;
import com.ruoyi.framework.web.domain.BaseEntity;

/**
 * 项目授权对象 cms_project_auth_info
 * 
 * @author democxy
 * @date 2022-06-24
 */
public class ProjectAuthInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private String id;

    /** 授权用户 */
    @Excel(name = "授权用户")
    private String username;

    /** 授权用户邮箱 */
    @Excel(name = "授权用户邮箱")
    private String qq;

    /** 授权用户微信 */
    @Excel(name = "授权用户微信")
    private String weChat;

    /** 授权使用截止时间 */
    @Excel(name = "授权使用截止时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date overdueTime;

    /** 授权码 */
    @Excel(name = "授权码")
    private String accessContent;

    /** 归属用户ID */
    @Excel(name = "归属用户ID")
    private String memberId;

    public void setId(String id)
    {
        this.id = id;
    }

    public String getId()
    {
        return id;
    }
    public void setUsername(String username)
    {
        this.username = username;
    }

    public String getUsername()
    {
        return username;
    }
    public void setQq(String qq)
    {
        this.qq = qq;
    }

    public String getQq()
    {
        return qq;
    }

    public String getWeChat() {
        return weChat;
    }

    public void setWeChat(String weChat) {
        this.weChat = weChat;
    }

    public void setOverdueTime(Date overdueTime)
    {
        this.overdueTime = overdueTime;
    }

    public Date getOverdueTime()
    {
        return overdueTime;
    }
    public void setAccessContent(String accessContent)
    {
        this.accessContent = accessContent;
    }

    public String getAccessContent()
    {
        return accessContent;
    }
    public void setMemberId(String memberId)
    {
        this.memberId = memberId;
    }

    public String getMemberId()
    {
        return memberId;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("username", getUsername())
            .append("qq", getQq())
            .append("wechat", getWeChat())
            .append("overdueTime", getOverdueTime())
            .append("accessContent", getAccessContent())
            .append("memberId", getMemberId())
            .toString();
    }
}
