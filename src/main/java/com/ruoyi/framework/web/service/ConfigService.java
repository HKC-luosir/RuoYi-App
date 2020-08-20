package com.ruoyi.framework.web.service;

import com.ruoyi.framework.config.RuoYiConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.project.system.config.service.IConfigService;

/**
 * RuoYi首创 html调用 thymeleaf 实现参数管理
 * 
 * @author ruoyi
 */
@Service("config")
public class ConfigService
{
    @Autowired
    private IConfigService configService;
    @Autowired
    private RuoYiConfig ruoYiConfig;

    /**
     * 根据键名查询参数配置信息
     * 
     * @param configKey 参数键名
     * @return 参数键值
     */
    public String getKey(String configKey)
    {
        return configService.selectConfigByKey(configKey);
    }


    public String getImgServer()
    {
        return RuoYiConfig.getImgServer();
    }

    public boolean getDemoEnable(){
        return ruoYiConfig.isDemoEnabled();
    }
}
