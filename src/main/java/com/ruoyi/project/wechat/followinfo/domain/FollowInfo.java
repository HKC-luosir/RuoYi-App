package com.ruoyi.project.wechat.followinfo.domain;

import java.util.Date;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.framework.aspectj.lang.annotation.Excel;
import com.ruoyi.framework.web.domain.BaseEntity;

/**
 * 关注详情对象 wechat_follow_info
 * 
 * @author democxy
 * @date 2020-12-12
 */
public class FollowInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 编号 */
    private Long id;

    /** OPENID */
    @Excel(name = "OPENID")
    private String openid;

    /** 关注状态 */
    @Excel(name = "关注状态")
    private String status;

    /** 首次关注时间 */
    @Excel(name = "首次关注时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date firstFollowTime;

    /** 最近关注时间 */
    @Excel(name = "最近关注时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date laterFollowTime;

    /** 是否取消过关注 */
    @Excel(name = "是否取消过关注")
    private String hasCancle;

    /** 取消关注时间 */
    @Excel(name = "取消关注时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date cancleTime;

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }
    public void setOpenid(String openid)
    {
        this.openid = openid;
    }

    public String getOpenid()
    {
        return openid;
    }
    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getStatus()
    {
        return status;
    }
    public void setFirstFollowTime(Date firstFollowTime)
    {
        this.firstFollowTime = firstFollowTime;
    }

    public Date getFirstFollowTime()
    {
        return firstFollowTime;
    }
    public void setLaterFollowTime(Date laterFollowTime)
    {
        this.laterFollowTime = laterFollowTime;
    }

    public Date getLaterFollowTime()
    {
        return laterFollowTime;
    }
    public void setHasCancle(String hasCancle)
    {
        this.hasCancle = hasCancle;
    }

    public String getHasCancle()
    {
        return hasCancle;
    }
    public void setCancleTime(Date cancleTime)
    {
        this.cancleTime = cancleTime;
    }

    public Date getCancleTime()
    {
        return cancleTime;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("openid", getOpenid())
            .append("status", getStatus())
            .append("firstFollowTime", getFirstFollowTime())
            .append("laterFollowTime", getLaterFollowTime())
            .append("hasCancle", getHasCancle())
            .append("cancleTime", getCancleTime())
            .append("remark", getRemark())
            .toString();
    }
}
