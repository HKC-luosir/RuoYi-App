package com.ruoyi.common.utils.email;

import com.ruoyi.common.utils.EmailUtil;

/**
 * 邮件配置
 * 2020-08-22
 */
public class EmailConfig {

    public static final String CODE_CONTENT ="<p>\n" +
            "    <span style=\"font-family: 宋体, SimSun;\">亲爱的用户：</span>\n" +
            "</p>\n" +
            "<p style=\"text-indent: 2em;\">\n" +
            "    <span style=\"font-family: 宋体, SimSun;\">您好！</span><span style=\"font-family: 宋体, SimSun;\">您正在注册DEMO程序园，" +
            "您的验证码是：</span><span style=\"font-family: 宋体, SimSun; color: rgb(255, 0, 0);\">%s</span>\n" +
            "</p>\n" +
            "<p style=\"text-indent: 2em;\">\n" +
            "    <span style=\"font-family: 宋体, SimSun;\">请您在5分钟内完成注册，感谢您的支持。<br/></span>\n" +
            "</p>\n" +
            "<p>\n" +
            "    <br/>\n" +
            "</p>\n" +
            "<hr/>\n" +
            "<p>\n" +
            "    <span style=\"font-family: 宋体, SimSun; color: rgb(191, 191, 191);\">温馨提示：</span>\n" +
            "</p>\n" +
            "<p style=\"text-indent: 2em;\">\n" +
            "    <span style=\"font-family: 宋体, SimSun; color: rgb(191, 191, 191);\">1.如您未进行注册操作而收到此邮件，可能是他人勿输入您的邮箱，请直接忽略即可，如打扰到您，对此我们感到十分抱歉；<br/></span>\n" +
            "</p>\n" +
            "<p style=\"text-indent: 2em;\">\n" +
            "    <span style=\"font-family: 宋体, SimSun; color: rgb(191, 191, 191);\">2.此邮件为注册用户时系统自动发送，请勿回复！</span><br/>\n" +
            "</p>";


    public static final String AUDIT_CONTENT_MODEL = "<p>\n" +
            "    <strong>标题</strong>：%s\n" +
            "</p>\n" +
            "<p>\n" +
            "    <strong>标签</strong>：%s\n" +
            "</p>\n" +
            "<p>\n" +
            "    <strong>网盘地址</strong>：%s\n" +
            "</p>\n" +
            "<p>\n" +
            "    <strong>简介</strong>：\n" +
            "</p>\n" +
            "<p>\n" +
            "    &nbsp;&nbsp;&nbsp;&nbsp;%s\n" +
            "</p>\n" +
            "<p>\n" +
            "    <br/>\n" +
            "</p>";

    public static void main(String[] args) {
        System.out.println(String.format(EmailConfig.CODE_CONTENT,"2222"));
    }
}
