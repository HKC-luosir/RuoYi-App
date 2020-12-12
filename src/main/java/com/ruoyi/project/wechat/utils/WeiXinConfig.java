package com.ruoyi.project.wechat.utils;

/**
 * 微信相关参数配置类
 * @Version 2019-11-21
 * @author shiling_deng
 */
public class WeiXinConfig {
    //测试号
    //公众号AAP_ID
    public static final String APP_ID = "wxe7ccecca648e4e86";
    //公众号密钥
    public static final String APP_SECRET = "48a7eacbd342ea017eacb17b4a8916b4";
    //消息模板ID
    public static final String MSG_TEMP_ID = "8ocYsgtZt7Akcpfwj4NXejgPczQYS6F96ngW2KSOngY";

    //凡科睿
    //公众号AAP_ID
//    public static final String APP_ID = "wx33c136afb0a4ac69";
//    //公众号密钥
//    public static final String APP_SECRET = "16dc976b565d6032a245a0cf00ad4d5b";
//    //消息模板ID
//    public static final String MSG_TEMP_ID = "cwFzMaqeJqdnjTduv3d3nbGxfjNSAeKEdBonH2w38wM";

    //获取接口调用凭证请求地址
    public static final String ACCESS_TOKEN_URL = "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=APPID&secret=APPSECRET";
    //网页授权登录请求地址
    public static  final  String OAUTH2_URL = "https://open.weixin.qq.com/connect/oauth2/authorize?appid=APPID&redirect_uri=REDIRECT_URI&response_type=code&scope=snsapi_base&state=STATE#wechat_redirect";

    public static final String REDIRECT_URL = "/mobile/wechat/oauth";
    //网页授权登录获取OPENID请求链接
    public static final String  GET_H5TOKEN_URL = "https://api.weixin.qq.com/sns/oauth2/access_token?appid=APPID&secret=SECRET&code=CODE&grant_type=authorization_code";
    //发送模板消息的请求地址
    public static final String SEND_MSG_URL = "https://api.weixin.qq.com/cgi-bin/message/template/send?access_token=ACCESS_TOKEN";
}
