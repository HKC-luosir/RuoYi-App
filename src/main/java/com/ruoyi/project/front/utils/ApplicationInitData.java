package com.ruoyi.project.front.utils;

import com.ruoyi.project.system.config.service.IConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class ApplicationInitData implements ApplicationRunner {

    @Autowired
    IConfigService configService;


    @Override
    public void run(ApplicationArguments args) throws Exception {
        configService.resetSensitiveWords();
    }
}
