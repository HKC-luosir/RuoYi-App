package com.ruoyi.project.cms.authInfo.utils;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * auth's info
 * @author democxy
 * @version 2022/6/15 23:18
 */
public class AuthInfo {

    /**
     * auth's name
     */
    private String username;
    /**
     * auth's qq
     */
    private String qq;
    /**
     * auth's weChat
     */
    private String weChat;
    /**
     * auth's useTime limit
     */
    private Date overdueTime;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getQq() {
        return qq;
    }

    public void setQq(String qq) {
        this.qq = qq;
    }

    public String getWeChat() {
        return weChat;
    }

    public void setWeChat(String weChat) {
        this.weChat = weChat;
    }

    public Date getOverdueTime() {
        return overdueTime;
    }

    public void setOverdueTime(Date overdueTime) {
        this.overdueTime = overdueTime;
    }
}
