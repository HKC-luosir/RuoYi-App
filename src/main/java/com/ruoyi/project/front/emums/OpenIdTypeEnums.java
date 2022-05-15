package com.ruoyi.project.front.emums;

/**
 * @author democxy
 * @version 2022/5/15 10:46
 */
public enum OpenIdTypeEnums {

    QQ("1", "QQ授权"),
    WE_CHAT("2", "微信小程序授权"),

    ;

    private String type;

    private String desc;

    public String getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }

    OpenIdTypeEnums(String type, String desc) {
        this.type = type;
        this.desc = desc;
    }
}
