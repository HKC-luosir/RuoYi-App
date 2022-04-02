package com.ruoyi.project.front.filter;

import com.github.pagehelper.util.StringUtil;
import com.ruoyi.common.exception.AppAuthException;
import com.ruoyi.common.exception.base.BaseException;
import com.ruoyi.common.utils.JwtUtil;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.project.front.aspectj.annotation.AppAuth;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.AsyncHandlerInterceptor;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;

/**
 * APp授权拦截器
 * @author democxy
 * @version 2022/4/2 23:19
 */
public class AppAuthHandlerInterceptor implements HandlerInterceptor {


    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (handler instanceof HandlerMethod) {
            HandlerMethod handlerMethod = (HandlerMethod) handler;
            Method method = handlerMethod.getMethod();
            boolean annotationPresent = method.isAnnotationPresent(AppAuth.class);
            if (annotationPresent) {
                String accessToken = request.getHeader("accessToken");
                if (StringUtil.isEmpty(accessToken) || !JwtUtil.validateToken(accessToken)) {
                    throw new AppAuthException("登录身份过期，请重新登录！");
                }
            }
        }
        return true;
    }
}
