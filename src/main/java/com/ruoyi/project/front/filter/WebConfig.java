package com.ruoyi.project.front.filter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {


    // 这个方法用来注册拦截器，我们自己写好的拦截器需要通过这里添加注册才能生效
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注入PC端用户拦截器
        registry.addInterceptor(new LoginHandlerInterceptor())
                .addPathPatterns("/f/user/**")
                .excludePathPatterns("/f/user/mianze", "/f/user/download/*");
        // 注入APPtoken拦截器
        registry.addInterceptor(appAuthHandlerInterceptor());
    }


    @Bean
    public AppAuthHandlerInterceptor appAuthHandlerInterceptor() {
        return new AppAuthHandlerInterceptor();
    }


}