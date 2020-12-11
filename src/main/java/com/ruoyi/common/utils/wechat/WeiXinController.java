package com.ruoyi.common.utils.wechat;

import com.alibaba.fastjson.JSON;
import com.ruoyi.framework.config.RuoYiConfig;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequestMapping("wx")
@Controller
public class WeiXinController {

    private Logger logger = LoggerFactory.getLogger(WeiXinController.class);

    @Autowired
    RuoYiConfig ruoYiConfig;

    /**
     * 微信接入配置
     *
     * @param signature 微信加密签名，signature结合了开发者填写的token参数和请求中的timestamp参数、nonce参数。
     * @param timestamp 时间戳
     * @param nonce     随机数
     * @param echostr   随机数
     * @return
     */
    @RequestMapping(value = "/connect", method = RequestMethod.GET)
    @ResponseBody
    public String get(String signature, String timestamp, String nonce, String echostr, HttpServletRequest request) {
        logger.info("=============================================== get start");
        for (Object o : request.getParameterMap().keySet()) {
            System.out.println(o + " = " + request.getParameter((String) o));
        }
        logger.info("=============================================== get end");
        // 通过检验signature对请求进行校验，若校验成功则原样返回echostr，表示接入成功，否则接入失败
        if (WiexinSignUtil.checkSignature(signature, timestamp, nonce)) {
            return echostr;
        }
        return "";
    }

    @RequestMapping(value = "/connect", method = RequestMethod.POST)
    @ResponseBody
    public String post(HttpServletRequest request) {
        try {
            Map<String, String> map = WechatUtil.parseXml(request);
            System.out.println(JSON.toJSONString(map));
            String msgType = map.get("MsgType");
            Map<String, Object> respMap = new HashMap<>();
            if ("text".equals(msgType)){
                respMap.put("ToUserName",map.get("FromUserName"));
                respMap.put("FromUserName",map.get("ToUserName"));
                String content = map.get("Content");
                if ("官网".equals(content)){
                    respMap.put("Content", "官网：https://www.democxy.com");
                }else {
                    respMap.put("Content", "关键词无效！");
                }

                String sendTextMsg = WechatUtil.sendTextMsg(respMap);
                System.out.println(sendTextMsg);
                return sendTextMsg;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }



}
