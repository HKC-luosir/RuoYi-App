package com.ruoyi.common.utils.dingdangbao;

import com.alibaba.fastjson.JSON;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.IdGenUtil;
import com.ruoyi.common.utils.redis.RedisUtil;
import com.ruoyi.project.cms.member.domain.Member;
import com.ruoyi.project.cms.member.service.IMemberService;
import com.ruoyi.project.cms.memberMsgInfo.service.IMemberMsgInfoService;
import com.ruoyi.project.cms.memberSorcesChange.domain.MemberSorcesChange;
import com.ruoyi.project.cms.memberSorcesChange.service.IMemberSorcesChangeService;
import com.ruoyi.project.system.config.service.IConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/f/pay")
public class PayController {

	Logger logger = LoggerFactory.getLogger(PayController.class);

	@Autowired
    IMemberService memberService;
	@Autowired
	private IMemberSorcesChangeService memberSorcesChangeService;
	@Autowired
	private IMemberMsgInfoService memberMsgInfoService;
	@Autowired
	IConfigService configService;


	@Autowired
    RedisUtil redisUtil;

	@RequestMapping("/buy.html")
	public String index(){
		return "front/pay";
	}

	@RequestMapping("/pay")
	@ResponseBody
	public Map<String, Object> pay(HttpServletRequest request, String subject, int pay_type,String extra) {
		double money = 0.00;
		if ("1".equals(subject)){
			money = 4.99;
		}
		if ("2".equals(subject)){
			money = 9.99;
		}
		if ("3".equals(subject)){
			money = 19.99;
		}
		if ("4".equals(subject)){
			money = 49.99;
		}
		if ("5".equals(subject)){
			money = 99.99;
		}
		Map<String, Object> resultMap = new HashMap<String, Object>();
		Map<String, Object> remoteMap = new HashMap<String, Object>();
		remoteMap.put("money", money);
		remoteMap.put("pay_type", pay_type);
		remoteMap.put("order_no", PayUtil.getOrderIdByUUId());
		remoteMap.put("subject", subject);
		remoteMap.put("app_id", configService.selectConfigByKey("siteDingDangId"));
		remoteMap.put("extra", extra);
		resultMap.put("data", PayUtil.payOrder(remoteMap,configService.selectConfigByKey("siteDingDangKey")));
		return resultMap;
	}

	@RequestMapping("/notifyPay")
	@ResponseBody
	public String notifyPay(HttpServletRequest request, HttpServletResponse response, PayModel payModel) throws IOException {
		// 保证密钥一致性
		if (PayUtil.checkSign(payModel,configService.selectConfigByKey("siteDingDangKey"))) {
			//这里业务处理
			//如果支付金额是前端传递过来的，这里还要验证支付金额
			logger.info("签名成功："+ JSON.toJSONString(payModel));

			return "success";
		} else {
			// 签名错误
			logger.info("签名失败：");
			return "签名错误";
		}
	}

	@RequestMapping("/returnPay")
	public String returnPay(PayModel payModel, HttpServletRequest request, RedirectAttributes redirectAttributes) throws IOException {
		Object object = request.getSession().getAttribute("member");
			// 保证密钥一致性
			if (PayUtil.checkSign(payModel,configService.selectConfigByKey("siteDingDangKey"))) {
				// 建议本面仅显示支付结果,支付成功的业务处理放在如上的notifyPay里
				logger.info("跳转-签名成功：");
				Object obj = redisUtil.hget("orderList", payModel.getOrder_no());
				if (obj !=null){
					logger.info(payModel.getOrder_no()+"订单已经处理过了：");
					redisUtil.hset("errorOrders",payModel.getOrder_no(), JSON.toJSONString(payModel));//缓存错误的订单信息
				}else{
					String memberId = payModel.getExtra();
					Member member = memberService.selectMemberById(memberId);
					Integer oldSource = member.getSources();
					int source = 0;
					String subject = payModel.getSubject();
					if ("1".equals(subject)){
						source = 100;
						member.setSources(oldSource+source);
					}
					if ("2".equals(subject)){
						source = 200;
						member.setSources(oldSource+source);
					}
					if ("3".equals(subject)){
						source = 800;
						member.setSources(oldSource+source);
					}
					if ("4".equals(subject)){
						//设置会员一年
						String grade = member.getGrade();
						if (StringUtils.isNotEmpty(grade)){
							Date arriveTime = member.getArriveTime();
							if (!("1".equals(grade)) || arriveTime == null){
								member.setArriveTime(DateUtils.addMonths(new Date(),1));
							}else{
								member.setArriveTime(DateUtils.addMonths(arriveTime,1));
							}
						}

						member.setGrade("1");
					}
					if ("5".equals(subject)){
						//设置会员为永久
						member.setGrade("1");
						member.setArriveTime(null);
					}
					memberService.updateMember(member);//保存数据库
					request.getSession().setAttribute("member", member);//直接更新缓存，不需要重新登录
					redirectAttributes.addFlashAttribute("msg","******  支付成功。积分已及时到账！如若未到账，请及时联系网站在线客服。  ******");

					//保存积分记录
					// 下发通知
					if (source>0){
						MemberSorcesChange memberSorcesChange = new MemberSorcesChange();
						memberSorcesChange.setMemberId(member.getId());
						memberSorcesChange.setOldSources(oldSource);
						memberSorcesChange.setChangeSources(source);
						memberSorcesChange.setLaterSources(member.getSources());
						memberSorcesChange.setChangeTime(new Date());
						memberSorcesChange.setRemark("扫码充值"+source+"积分。");
						memberSorcesChange.setId(IdGenUtil.UUID());
						memberSorcesChangeService.insertMemberSorcesChange(memberSorcesChange);
					}

					redisUtil.hset("orderList",payModel.getOrder_no(), JSON.toJSONString(payModel));//缓存处理的订单数据到redis
				}
			} else {
				// 签名错误
				logger.info("跳转-签名错误！订单号：："+payModel.getOrder_no());
				redirectAttributes.addFlashAttribute("msg","******  支付失败。请联系网站在线客服。  ******");
			}
			return "redirect:/f/user/userPay";
	}
}
