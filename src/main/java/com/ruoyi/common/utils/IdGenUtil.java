package com.ruoyi.common.utils;

import cn.hutool.core.util.IdUtil;
import com.ruoyi.project.monitor.server.domain.Sys;

import java.util.Date;
import java.util.Random;
import java.util.UUID;

/**
 * 主键ID生成类
 * @author shiling_deng
 *
 */
public class IdGenUtil {

	public static String snowflakeId() {
		return IdUtil.getSnowflake(1,10).nextIdStr();
	}

	public static Long snowflakeIdLong() {
		return IdUtil.getSnowflake(1,10).nextId();
	}

	/**
	 * 获取UUID
	 * @return
	 */
	public static String UUID(){
		return UUID.randomUUID().toString().replace("-", "").toUpperCase();
	}

	public static String getRandomCharAndNumr(Integer length) {  
	    String str = "";  
	    Random random = new Random();  
	    for (int i = 0; i < length; i++) {  
	        boolean b = random.nextBoolean();  
	        if (b) { // 字符串  
	             // int choice = random.nextBoolean() ? 65 : 97; 取得65大写字母还是97小写字母  
	             str += (char) (65 + random.nextInt(26));// 取得大写字母  
	         } else { // 数字  
	             str += String.valueOf(random.nextInt(10));  
	         }
	     }
	    return str;  
	} 
	
	
	public static String getRandomNumr(){
		return System.currentTimeMillis() +""+(int)((Math.random()*9+1)*1000);
	}
	
	public static String getRandomCode(int length) {
		return (int)((Math.random()*9+1)*Math.pow(10, length-1))+"";
	}


	public static int getRandomInt(int i){
		Random random = new Random();
		int a=random.nextInt(i);
		return a;
	}
	
	public static void main(String[] args) {
		/*
		 * System.out.println(getRandomCharAndNumr(5));
		 * System.out.println(getRandomNumr()); System.out.println(UUID());
		 */
//		Map<String, String> map = new HashMap<String, String>();
//		for (int i = 0; i < 100; i++) {
//			System.out.println(getRandomCode(4));
//		}
//		System.out.println(map.size());

		for (int i = 0; i <20 ; i++) {
			System.out.println(getRandomInt(10));
		}

		
	}
	
}
