package com.ruoyi.project.wechat.utils;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.redis.RedisUtil;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

/**
 * 微信接口调用工具类
 *
 * @author shiling_deng
 * @version 2019-11-21
 */
@Component
public class WechatUtil {

    @Autowired
    RedisUtil redisUtil;

    /**
     * 获取全局基础接口调用凭证
     * @return
     */
    public String getAccessToken() {
        String reToken = null;
        try {
            String token_key = "access_token";
            Object o = redisUtil.get(token_key);
            if (o != null && StringUtils.isNotEmpty(o.toString())){
                reToken = o.toString();
            }else{
                String getUrl = WeiXinConfig.ACCESS_TOKEN_URL.replace("APPID", WeiXinConfig.APP_ID).replace("APPSECRET", WeiXinConfig.APP_SECRET);
                String resultStr = HttpUtils.sendGet(getUrl);
                JSONObject jsonObject = JSON.parseObject(resultStr);
                String access_token = jsonObject.get("access_token").toString();//接口调用凭证
                Integer expires_in = Integer.valueOf( jsonObject.get("expires_in").toString());//凭证有效时间，单位：秒
                redisUtil.set(token_key,access_token,expires_in);
                reToken = access_token;
            }
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
        return reToken;
    }

    /**
     * 获取网页授权用户登录的凭证
     * @return
     */
    public String getH5AccessToken(String code) {
        String reToken = null;
        String h5url = WeiXinConfig.GET_H5TOKEN_URL.replace("APPID",WeiXinConfig.APP_ID).replace("SECRET",WeiXinConfig.APP_SECRET).replace("CODE",code);
        String sendGet = HttpUtils.sendGet(h5url);
        OpenIdInfo openIdInfo = JSON.parseObject(sendGet, OpenIdInfo.class);
        reToken = openIdInfo.getAccess_token();



        return  reToken;
    }


    /**
     * 发送模板消息通知
     * @param tempMsgModel
     */
    public String sendTempMsg(TempMsgModel tempMsgModel){
        String accessToken = getAccessToken();
        String sendUrl = WeiXinConfig.SEND_MSG_URL.replace("ACCESS_TOKEN",accessToken);
        String s = JSON.toJSONString(tempMsgModel);
        Map map1 = JSON.parseObject(s, Map.class);
        String s1 = HttpUtils.doPostStr(sendUrl, map1);
        return s1;
    }

    //发送模板消息 测试用的
    public void sendTempMsg(String openid){
        String accessToken = getAccessToken();
        String sendUrl = WeiXinConfig.SEND_MSG_URL.replace("ACCESS_TOKEN",accessToken);

        TempMsgModel tempMsgModel = new TempMsgModel();
        tempMsgModel.setTouser(openid);
        tempMsgModel.setTemplate_id(WeiXinConfig.MSG_TEMP_ID);

        Map<String,Object> map = new HashMap<String,Object>();
        Map<String,Object> add = new HashMap<String,Object>();
        add.put("value","缴费成功通知");
        add.put("color","#173177");
        map.put("first",add);
        add = new HashMap<String,Object>();
        add.put("value","凡科睿科技");
        add.put("color","#173177");
        map.put("keyword1",add);
        add = new HashMap<String,Object>();
        add.put("value","100");
        add.put("color","#173177");
        map.put("keyword2",add);
        add = new HashMap<String,Object>();
        add.put("value","无");
        add.put("color","#173177");
        map.put("keyword3",add);
        add = new HashMap<String,Object>();
        add.put("value", DateUtils.getDate());
        add.put("color","#173177");
        map.put("keyword4",add);
        add = new HashMap<String,Object>();
        add.put("value","110000111");
        add.put("color","#173177");
        map.put("keyword5",add);
        add = new HashMap<String,Object>();
        add.put("value","缴费测试");
        add.put("color","#173177");
        map.put("remark",add);

        tempMsgModel.setData(map);
        String s = JSON.toJSONString(tempMsgModel);
        Map map1 = JSON.parseObject(s, Map.class);

        HttpUtils.doPostStr(sendUrl,map1);



    }

    /**
     * 获取接收到的用户消息
     * @param request
     * @return
     */
    public static Map<String,String> parseXml(HttpServletRequest request){
        // 将解析结果存储在HashMap中
        InputStream inputStream = null;
        Map<String,String> map = new HashMap();
        try {
            // 从request中取得输入流
            inputStream = request.getInputStream();
            // 读取输入流
            SAXReader reader = new SAXReader();
            Document document = reader.read(inputStream);
            // 得到xml根元素
            Element root = document.getRootElement();
            // 得到根元素的所有子节点
            List<Element> elementList = root.elements();

            // 遍历所有子节点
            for (Element e : elementList)
                map.put(e.getName(), e.getText());
        } catch (IOException e) {
            e.printStackTrace();
        } catch (DocumentException e) {
            e.printStackTrace();
        } finally {
            if (inputStream!=null){
                try {
                    // 释放资源
                    inputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        return map;
    }

    public static String mapToXML(Map map) {
        StringBuffer sb = new StringBuffer();
        sb.append("<xml>");
        mapToXML2(map, sb);
        sb.append("</xml>");
        try {
            return sb.toString();
        } catch (Exception e) {
        }
        return null;
    }

    private static void mapToXML2(Map map, StringBuffer sb) {
        Set set = map.keySet();
        for (Iterator it = set.iterator(); it.hasNext();) {
            String key = (String) it.next();
            Object value = map.get(key);
            if (null == value)
                value = "";
            if (value.getClass().getName().equals("java.util.ArrayList")) {
                ArrayList list = (ArrayList) map.get(key);
                sb.append("<" + key + ">");
                for (int i = 0; i < list.size(); i++) {
                    HashMap hm = (HashMap) list.get(i);
                    mapToXML2(hm, sb);
                }
                sb.append("</" + key + ">");

            } else {
                if (value instanceof HashMap) {
                    sb.append("<" + key + ">");
                    mapToXML2((HashMap) value, sb);
                    sb.append("</" + key + ">");
                } else {
                    sb.append("<" + key + "><![CDATA[" + value + "]]></" + key + ">");
                }

            }

        }
    }
    /**
     * 回复文本消息
     * @param requestMap
     * @return
     */
    public static String sendTextMsg(Map<String,Object> requestMap){
        requestMap.put("MsgType", "text");
        requestMap.put("CreateTime", new Date().getTime());

        return  mapToXML(requestMap);
    }


    public static void main(String[] args) {
        new WechatUtil().sendTempMsg("oAv8jwEctyKogPafDHIESUBF6gsc");
    }

}
