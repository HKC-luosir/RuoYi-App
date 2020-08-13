package com.ruoyi.common.utils.dingdangbao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;


public class PayUtil {

	private static Logger logger = LogManager.getLogger();

	public static String BASE_URL = "http://api.6688pay.com";

	//测试
//	public static String APP_ID = "11386";	//见后台
//	public static String APP_SECRET = "6b5f8db340ee4f729ec287cbb0303ad9";	//见后台

	//线上版本
//	public static String APP_ID = "11387";	//见后台
//	public static String APP_SECRET = "2ddec1349ae9462193af7e97d8d71a24";	//见后台

	public static Map<String, Object> payOrder(Map<String, Object> remoteMap,String appKey) {
		Map<String, Object> paramMap = new HashMap<String, Object>();
		paramMap.putAll(remoteMap);
		paramMap.put("sign", getSign(remoteMap,appKey));
		return paramMap;
	}

	public static String getSign(Map<String, Object> remoteMap,String appKey) {
		String key = "";
		
		key += "order_no=" + remoteMap.get("order_no");
		key += "&subject=" + remoteMap.get("subject");
		key += "&pay_type=" + remoteMap.get("pay_type");
		key += "&money=" + remoteMap.get("money");
		key += "&app_id=" + remoteMap.get("app_id");
		key += "&extra=" + remoteMap.get("extra");
//		key += "&" + APP_SECRET;
		key += "&" + appKey;
		
		return MD5Util.encryption(key);
	}

	public static boolean checkSign(PayModel payModel,String appKey) {
		String key = "";
		key += "order_no=" + payModel.getOrder_no();
		key += "&subject=" + payModel.getSubject();
		key += "&pay_type=" + payModel.getPay_type();
		key += "&money=" + payModel.getMoney();
		key += "&realmoney=" + payModel.getRealmoney();
		key += "&result=" + payModel.getResult();
		key += "&xddpay_order=" + payModel.getXddpay_order();
		key += "&app_id=" + payModel.getApp_id();
		key += "&extra=" + payModel.getExtra();
//		key += "&" + APP_SECRET;
		key += "&" + appKey;
		
		logger.info("支付回来的Key：" + payModel.getSign());
		logger.info("我们自己拼接的Key：" + MD5Util.encryption(key).toUpperCase());
		return payModel.getSign().equals(MD5Util.encryption(key).toUpperCase());
	}

	public static String getOrderIdByUUId() {
		int machineId = 1;// 最大支持1-9个集群机器部署
		int hashCodeV = UUID.randomUUID().toString().hashCode();
		if (hashCodeV < 0) {// 有可能是负数
			hashCodeV = -hashCodeV;
		}
		// 0 代表前面补充0;d 代表参数为正数型
		return machineId + String.format("%01d", hashCodeV);
	}

}
