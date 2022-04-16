package com.ruoyi.project.front;


import com.alibaba.fastjson.JSONObject;
import com.ruoyi.common.utils.http.HttpUtils;
import com.ruoyi.common.utils.ueditor.PublicMsg;
import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.LogModuleEnum;
import com.ruoyi.framework.config.RuoYiConfig;
import com.ruoyi.project.system.config.service.IConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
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
@RequestMapping(value = "/f")
public class FileController {

    private Logger logger = LoggerFactory.getLogger(FileController.class);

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
        String siteImgServer = RuoYiConfig.getImgServer();
        return PublicMsg.getUEDITOR_CONFIG(siteImgServer);
    }


    /**
     * 自定义文件上传方法
     *
     * @return
     * @throws IOException
     */
    @RequestMapping(value = "/user/upload")
    @ResponseBody
    @Log(logModule = LogModuleEnum.PC_WEB, title = "文件上传")
    public String upPic(@RequestParam(value = "upfile", required = false) MultipartFile pic,
                        String type) throws IOException {
        Map<String, Object> mapParm = new HashMap<String, Object>();
        mapParm.put("file", pic.getResource());
        mapParm.put("appId", configService.selectConfigByKey("siteImgAppId"));
        mapParm.put("appKey",configService.selectConfigByKey("siteImgAppKey"));
        mapParm.put("folderName", "images");
        String doPost = httpUtils.doPost(configService.selectConfigByKey("siteImgServer")+"/upload/fileUpload", mapParm);
        logger.info(doPost);
        Map<String,Object> map = new HashMap<String,Object>();
        JSONObject jsonObject = JSONObject.parseObject(doPost);
        if ("200".equals(jsonObject.get("code"))){
            JSONObject data = JSONObject.parseObject(jsonObject.get("data").toString());
            map.put("state", "SUCCESS");
            map.put("title", data.get("fileOldName"));
            map.put("url", data.get("filePath"));// 图片访问 相对路径
            map.put("original", data.get("fileNewName"));
            map.put("fileType", data.get("fileType"));
        }else {
            map.put("state", "ERROR");
        }
        return JSONObject.toJSONString(map);
    }

}
