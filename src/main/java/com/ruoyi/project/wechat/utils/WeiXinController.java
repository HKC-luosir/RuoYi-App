package com.ruoyi.project.wechat.utils;

import com.alibaba.fastjson.JSON;
import com.ruoyi.framework.config.RuoYiConfig;
import com.ruoyi.project.wechat.followinfo.domain.FollowInfo;
import com.ruoyi.project.wechat.followinfo.service.IFollowInfoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequestMapping("wx")
@Controller
public class WeiXinController {

    private Logger logger = LoggerFactory.getLogger(WeiXinController.class);

    @Autowired
    RuoYiConfig ruoYiConfig;
    @Autowired
    IFollowInfoService followInfoService;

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
            if ("event".equals(msgType)){
                FollowInfo followInfo = new FollowInfo();
                String status = map.get("Event");
                String openid = map.get("FromUserName");
                Date time = new Date();
                followInfo.setOpenid(openid);
                List<FollowInfo> followInfos = followInfoService.selectFollowInfoList(followInfo);
                if (followInfos!=null && followInfos.size()>0){
                    FollowInfo update = followInfos.get(0);
                    update.setStatus(status);
                    // 关注过
                    if ("subscribe".equals(status)){
                        // 再次关注
                        update.setLaterFollowTime(time);
                    }else if("unsubscribe".equals(status)){
                        // 取消关注
                        update.setHasCancle("Y");
                        update.setCancleTime(time);
                    }
                    followInfoService.updateFollowInfo(update);
                }else {
                    // 没有关注 或者之前没记录数据
                    followInfo.setStatus(status);
                    if ("subscribe".equals(status)){
                        // 首次订阅
                        followInfo.setFirstFollowTime(time);
                        followInfo.setLaterFollowTime(time);
                        followInfo.setHasCancle("N");
                        followInfoService.insertFollowInfo(followInfo);
                    }else {
                        // 之前没有数据 但是取消关注了
                        followInfo.setFirstFollowTime(time);
                        followInfo.setLaterFollowTime(time);
                        followInfo.setHasCancle("Y");
                        followInfo.setCancleTime(time);
                        followInfo.setRemark("接入订阅号前的用户取消订阅！");
                        followInfoService.insertFollowInfo(followInfo);
                    }
                }
            }else if ("text".equals(msgType)){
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
