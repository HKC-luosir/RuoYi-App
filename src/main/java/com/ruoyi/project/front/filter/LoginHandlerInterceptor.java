package com.ruoyi.project.front.filter;

import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.project.cms.member.domain.Member;
import com.ruoyi.project.front.utils.MemberUtils;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class LoginHandlerInterceptor implements HandlerInterceptor {
    //目标方法执行之前
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=utf-8");
        Member member = MemberUtils.currentMember(request);
        if(member == null){
            //未登陆，返回登陆页面
            String requestURL = request.getRequestURL().toString();
            String queryString = request.getQueryString();
            if (StringUtils.isNotEmpty(queryString)){
                requestURL = requestURL + "?" +queryString;
            }
            request.getSession().setAttribute("befor_login_url",requestURL);
            response.sendRedirect("/f/login.html");
            return false;
        }else{
            //已登陆，放行请求
            return true;
        }
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
    }


}
