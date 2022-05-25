package com.ruoyi.common.utils.ueditor;


import com.alibaba.fastjson.JSONObject;
import com.ruoyi.common.exception.BusinessException;
import com.ruoyi.common.utils.IdGenUtil;
import com.ruoyi.common.utils.http.HttpUtils;
import com.ruoyi.framework.config.RuoYiConfig;
import com.ruoyi.project.system.config.service.IConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Created by DEMOCXY on 2018-01-09.
 */
@Controller
@RequestMapping(value = "/ueUploadController")
public class UeUploadController {

	private Logger logger = LoggerFactory.getLogger(UeUploadController.class);
 
	@Autowired
    RuoYiConfig ruoYiConfig;
	@Autowired
	IConfigService configService;
	@Autowired
	HttpUtils httpUtils;
 
	/**
	 * 获取json字符串 代替jsp文件配置
	 * @param request
	 * @return
	 */
	@RequestMapping(value="/ueditor")
	@ResponseBody
    public String ueditor(HttpServletRequest request) {
 
//        return PublicMsg.UEDITOR_CONFIG;
		String siteImgServer = configService.selectConfigByKey("siteImgServer");
		return PublicMsg.getUEDITOR_CONFIG(siteImgServer);
    }
	
	/**
	 * 跳转到测试案例页面
	 * @param model
	 * @return
	 */
	@RequestMapping(value = "index")
	public String ue( Model model) {
		return "demo";
	}
	
	/**
	 * 自定义文件上传方法
	 * 
	 * @return
	 * @throws IOException
	 */
	@RequestMapping(value = "/upload")
	@ResponseBody
	public String upPic(@RequestParam(value = "upfile", required = false) MultipartFile pic,
			String type) throws IOException {
		Map<String, Object> mapParm = new HashMap<String, Object>();
		mapParm.put("file", pic.getResource());
		mapParm.put("appId", configService.selectConfigByKey("siteImgAppId"));
		mapParm.put("folderName", "images");
		String doPost = httpUtils.doPost(configService.selectConfigByKey("siteImgServer")+"/file/upload", mapParm, configService.selectConfigByKey("siteImgAppKey"));
		logger.info(doPost);
		Map<String,Object> map = new HashMap<String,Object>();
		JSONObject jsonObject = JSONObject.parseObject(doPost);
		if (200 == jsonObject.getInteger("code")){
			JSONObject data = JSONObject.parseObject(jsonObject.get("data").toString());
			map.put("state", "SUCCESS");
			map.put("title", data.get("fileOldName"));
			// 图片访问 相对路径
			map.put("url", data.get("filePath"));
			map.put("original", data.get("fileNewName"));
			map.put("fileType", data.get("fileType"));
		}else {
			map.put("state", "ERROR");
		}
		return JSONObject.toJSONString(map);
	}


	@ResponseBody
	@PostMapping("tiny/uploadImage")
	public JSONObject uploadForTinymce(@RequestParam("file") MultipartFile file)throws Exception{
		if (file.isEmpty()) {
			throw new BusinessException("文件不能为空");
		}
		Map<String, Object> mapParm = new HashMap<String, Object>();
		mapParm.put("file", file.getResource());
		mapParm.put("appId", configService.selectConfigByKey("siteImgAppId"));
		mapParm.put("folderName", "images");
		String doPost = httpUtils.doPost(configService.selectConfigByKey("siteImgServer")+"/file/upload", mapParm, configService.selectConfigByKey("siteImgAppKey"));
		logger.info(doPost);
		JSONObject jsonObject = JSONObject.parseObject(doPost);
		if (200 != jsonObject.getInteger("code")){
			throw new BusinessException("文件不能为空");
		}
		JSONObject data = JSONObject.parseObject(jsonObject.get("data").toString());
		JSONObject result = new JSONObject();
		result.put("location", data.get("filePath"));
		return result;
	}
}
