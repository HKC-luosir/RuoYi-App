package com.ruoyi.common.utils;

import com.ruoyi.common.utils.email.EmailConfig;

import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeUtility;
import java.util.Properties;

/**
 * 来自:http://www.cnblogs.com/yejg1212/archive/2013/06/01/3112702.html
 * @author Administrator
 *
 */
public class EmailUtil {
    /**
     * Message对象将存储我们实际发送的电子邮件信息，
     * Message对象被作为一个MimeMessage对象来创建并且需要知道应当选择哪一个JavaMail session。
     */
    private MimeMessage message;

    /**
     * Session类代表JavaMail中的一个邮件会话。
     * 每一个基于JavaMail的应用程序至少有一个Session（可以有任意多的Session）。
     *
     * JavaMail需要Properties来创建一个session对象。
     * 寻找"mail.smtp.host"    属性值就是发送邮件的主机
     * 寻找"mail.smtp.auth"    身份验证，目前免费邮件服务器都需要这一项
     */
    private Session session;

    /***
     * 邮件是既可以被发送也可以被受到。JavaMail使用了两个不同的类来完成这两个功能：Transport 和 Store。
     * Transport 是用来发送信息的，而Store用来收信。对于这的教程我们只需要用到Transport对象。
     */
    private Transport transport;

    private String nickname = "DEMOCXY";//昵称
    private String mailHost = "smtp.qq.com";//域名
    private String sender_username;//发送者账号
    private String sender_password;//发送者密码

    public EmailUtil() {
    }

    public EmailUtil(String sender_username, String sender_password) {
        this.sender_username = sender_username;
        this.sender_password = sender_password;
    }

    //属性文件对象
    private Properties properties = new Properties();
    //初始化
    public void init(){
        properties.put("mail.smtp.host", mailHost);
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.sender.username", sender_username);
        properties.put("mail.sender.password", sender_password);
//		properties.put("mail.smtp.port", "80");
        // 如果使用ssl，则去掉使用25端口的配置，进行如下配置,
        properties.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        properties.put("mail.smtp.socketFactory.port", "465");
        properties.put("mail.smtp.port", "465");

        //通过属性文件构建session
        session = Session.getInstance(properties);
        session.setDebug(false);//开启后有调试信息
        message = new MimeMessage(session);
    }

    /**
     * 发送邮件
     *
     * @param subject
     *            邮件主题
     * @param sendHtml
     *            邮件内容
     * @param receiveUser
     *            收件人地址
     */
    public boolean sendEmail(String subject, String sendHtml,
                          String receiveUser) {
        boolean type = false;
        init();
        try {
            // 下面这个是设置发送人的Nick name
            InternetAddress from = new InternetAddress(MimeUtility.encodeWord(nickname)+" <"+sender_username+">");
            message.setFrom(from);

            // 收件人
            InternetAddress to = new InternetAddress(receiveUser);
            message.setRecipient(Message.RecipientType.TO, to);//还可以有CC、BCC

            // 邮件主题
            message.setSubject(subject,"UTF-8");

            String content = sendHtml.toString();
            // 邮件内容,也可以使纯文本"text/plain"
            message.setContent(content, "text/html;charset=UTF-8");

            // 保存邮件
            message.saveChanges();

            transport = session.getTransport("smtp");
            // smtp验证，就是你用来发邮件的邮箱用户名密码
            transport.connect(mailHost, sender_username, sender_password);
            // 发送
            transport.sendMessage(message, message.getAllRecipients());
            //System.out.println("send success!");
            type = true;
        } catch (Exception e) {
            e.printStackTrace();
        }finally {
            if(transport!=null){
                try {
                    transport.close();
                } catch (MessagingException e) {
                    e.printStackTrace();
                }
            }
        }
        return type;
    }


    public boolean sendRegitCode(String code,String receiveUser){
        String subject = "DEMO程序园用户注册-验证码";
        String format = String.format(EmailConfig.CODE_CONTENT, code);
        return this.sendEmail(subject,format,receiveUser);
    }

    public static void main(String[] args) {
//        new EmailUtil().sendEmail("代码审核通知","<b style='color:red;'>用户提交了源码</b>，请及时登录后台审核。","shilingdeng@163.com");
        new EmailUtil().sendRegitCode("2321","shilingdeng@163.com");
    }

}
