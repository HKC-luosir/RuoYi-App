package com.ruoyi.project.front.base;

import java.util.HashMap;
import java.util.Map;

/**
 * 通用ajax响应类
 * @author shiling_deng	
 * @version 20190802
 */
public class BaseRsponse {

	private String code;
	private String msg;
	private Map<String, Object> dataMap = new HashMap<String, Object>();
	public String getCode() {
		return code;
	}
	public void setCode(String code) {
		this.code = code;
	}
	public String getMsg() {
		return msg;
	}
	public void setMsg(String msg) {
		this.msg = msg;
	}
	public Map<String, Object> getDataMap() {
		return dataMap;
	}
	public void setDataMap(Map<String, Object> dataMap) {
		this.dataMap = dataMap;
	}
	
}
