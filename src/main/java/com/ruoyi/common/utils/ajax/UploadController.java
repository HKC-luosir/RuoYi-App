package com.ruoyi.common.utils.ajax;

import com.alibaba.fastjson.JSONObject;
import com.ruoyi.common.utils.http.HttpUtils;
import com.ruoyi.framework.config.RuoYiConfig;
import com.ruoyi.project.system.config.service.IConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

@Controller
@RequestMapping(value = "/ajaxUpload")
public class UploadController {

	private Logger logger = LoggerFactory.getLogger(UploadController.class);

	@Autowired
	HttpUtils httpUtils;

	@Autowired
	IConfigService configService;
//	private String baseUrl = "F:/projectFiles";// 拿到配置文件配置的路径

	@RequestMapping(value = "/pic")
	@ResponseBody
	public String upload(HttpServletRequest request, HttpServletResponse response) throws IOException {
		MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
		/** 页面控件的文件流* */
		MultipartFile multipartFile = null;
		Map map = multipartRequest.getFileMap();
		for (Iterator i = map.keySet().iterator(); i.hasNext();) {
			Object obj = i.next();
			multipartFile = (MultipartFile) map.get(obj);
		}
		String url = configService.selectConfigByKey("siteImgServer")+"/upload/fileUpload";
		Map<String, Object> mapParm = new HashMap<String, Object>();
		mapParm.put("file", multipartFile.getResource());
		mapParm.put("appId", configService.selectConfigByKey("siteImgAppId"));
		mapParm.put("appKey",configService.selectConfigByKey("siteImgAppKey"));
		mapParm.put("folderName", "mainpic");
		String doPost = httpUtils.doPost(url, mapParm);
		logger.info(doPost);

		Map<String,Object> resultMap = new HashMap<String,Object>();
		JSONObject jsonObject = JSONObject.parseObject(doPost);
		if ("200".equals(jsonObject.get("code"))){
			JSONObject data = JSONObject.parseObject(jsonObject.get("data").toString());
			resultMap.put("status", true);
			resultMap.put("message", "应用上传成功");
			resultMap.put("oldName", data.get("fileOldName"));
			resultMap.put("newVersionName", data.get("fileNewName"));
			resultMap.put("fileMd5", "");
			resultMap.put("fileType", data.get("fileType"));
			resultMap.put("filePath", configService.selectConfigByKey("siteImgServer")+ data.get("filePath"));
		}else {
			resultMap.put("state", false);
		}
		return JSONObject.toJSONString(resultMap);
	}
	
	@RequestMapping(value = "/del")
	@ResponseBody
	public Map<String, String> del(String url) {
		Map<String, String> map = new HashMap<String, String>();
		map.put("url", url);
		return map;
	}

}
