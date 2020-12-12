package com.ruoyi.project.wechat.keywordinfo.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.framework.aspectj.lang.annotation.Excel;
import com.ruoyi.framework.web.domain.BaseEntity;

/**
 * 关键词回复对象 wechat_keyword_info
 * 
 * @author democxy
 * @date 2020-12-12
 */
public class KeywordInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 编号 */
    private Long id;

    /** 关键词 */
    @Excel(name = "关键词")
    private String keyword;

    /** 回复信息 */
    @Excel(name = "回复信息")
    private String msgInfo;

    /** 消息类型 */
    @Excel(name = "消息类型")
    private String msgType;

    /** 是否有效 */
    @Excel(name = "是否有效")
    private String isActive;

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }
    public void setKeyword(String keyword)
    {
        this.keyword = keyword;
    }

    public String getKeyword()
    {
        return keyword;
    }
    public void setMsgInfo(String msgInfo)
    {
        this.msgInfo = msgInfo;
    }

    public String getMsgInfo()
    {
        return msgInfo;
    }
    public void setMsgType(String msgType)
    {
        this.msgType = msgType;
    }

    public String getMsgType()
    {
        return msgType;
    }
    public void setIsActive(String isActive)
    {
        this.isActive = isActive;
    }

    public String getIsActive()
    {
        return isActive;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("keyword", getKeyword())
            .append("msgInfo", getMsgInfo())
            .append("msgType", getMsgType())
            .append("createTime", getCreateTime())
            .append("isActive", getIsActive())
            .append("createBy", getCreateBy())
            .append("remark", getRemark())
            .toString();
    }
}
