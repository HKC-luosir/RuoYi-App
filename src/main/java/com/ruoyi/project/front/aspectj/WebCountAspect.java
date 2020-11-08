package com.ruoyi.project.front.aspectj;

import com.alibaba.fastjson.JSONObject;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.redis.RedisUtil;
import com.ruoyi.common.utils.security.ShiroUtils;
import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessStatus;
import com.ruoyi.framework.manager.AsyncManager;
import com.ruoyi.framework.manager.factory.AsyncFactory;
import com.ruoyi.project.front.aspectj.annotation.WebCount;
import com.ruoyi.project.front.utils.RedisKeyUtil;
import com.ruoyi.project.monitor.operlog.domain.OperLog;
import com.ruoyi.project.system.user.domain.User;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;

/**
 * 网站前台请求统计
 */
@Aspect
@Component
public class WebCountAspect {

    private static final Logger log = LoggerFactory.getLogger(WebCountAspect.class);

    @Autowired
    RedisUtil redisUtil;

    // 配置织入点
    @Pointcut("@annotation(com.ruoyi.project.front.aspectj.annotation.WebCount)")
    public void logPointCut(){}

    /**
     * 处理完请求后执行
     *
     * @param joinPoint 切点
     */
    @AfterReturning(pointcut = "logPointCut()")
    public void doBefore(JoinPoint joinPoint)
    {
        handleLog(joinPoint, null);
    }


    protected void handleLog(final JoinPoint joinPoint, final Exception e)
    {
        try{
            String curDayKey = RedisKeyUtil.getCurDayKey();
            // 获得注解
            WebCount webCount = getAnnotationLog(joinPoint);
            if (webCount == null)
            {
                return;
            }
            HttpServletRequest request = ServletUtils.getRequest();
            // 请求的地址
            String ip = ShiroUtils.getIp();
            redisUtil.hincr(curDayKey,ip,1); // 记录IP访问次数
            redisUtil.expire(curDayKey, RedisKeyUtil.CACHE_TIME);//保留7天
            String requestURI = request.getRequestURI();
            log.info("访问地址："+requestURI);
            redisUtil.hincr(curDayKey +":"+ip,requestURI,1); // 记录IP访问的具体链接
            redisUtil.expire(curDayKey +":"+ip, RedisKeyUtil.CACHE_TIME);//保留7天
            redisUtil.hincr(RedisKeyUtil.PREFIX,"total",1);
            redisUtil.hincr(RedisKeyUtil.PREFIX,DateUtils.dateTime(),1);

        } catch (Exception exp) {
            // 记录本地异常日志
            log.error("==前置通知异常==");
            log.error("异常信息:{}", exp.getMessage());
            exp.printStackTrace();
        }
    }


    /**
     * 是否存在注解，如果存在就获取
     */
    private WebCount getAnnotationLog(JoinPoint joinPoint) throws Exception
    {
        Signature signature = joinPoint.getSignature();
        MethodSignature methodSignature = (MethodSignature) signature;
        Method method = methodSignature.getMethod();

        if (method != null)
        {
            return method.getAnnotation(WebCount.class);
        }
        return null;
    }
}
