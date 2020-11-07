package com.ruoyi.project.front.utils;

import cn.hutool.core.io.resource.ClassPathResource;
import com.ruoyi.project.system.config.service.IConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashSet;
import java.util.Set;

@Component
public class ApplicationInitData implements ApplicationRunner {

    @Autowired
    IConfigService configService;


    @Override
    public void run(ApplicationArguments args) throws Exception {
        String siteShieldWords = configService.selectConfigByKey("siteShieldWords");
        Set<String> set = new HashSet<>();
        String[] split = siteShieldWords.split(",");
        for (String s : split) {
            set.add(s);
        }
        try {
            ClassPathResource classPathResource = new ClassPathResource("test.txt");
            InputStream is = classPathResource.getStream();
            InputStreamReader isr = new InputStreamReader(is);
            BufferedReader br = new BufferedReader(isr);
            String data = null;
            while((data = br.readLine()) != null) {
                System.out.println(data);
                set.add(data);
            }

            br.close();
            isr.close();
            is.close();
        } catch (Exception e){
            e.printStackTrace();
        }
        SensitiveWordUtil.init(set);
        System.out.println("垃圾词初始化成功；总共加入"+set.size()+"个垃圾词！");
    }
}
