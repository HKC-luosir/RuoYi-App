package com.ruoyi.project.front.api.service;

import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.redis.RedisUtil;
import com.ruoyi.project.front.utils.RedisKeyUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("frontService")
public class FrontService {

    @Autowired
    RedisUtil redisUtil;

    public Integer getCurDayTotal(String type){
        String key = "";
        if ("day".equals(type)){
            key = DateUtils.dateTime();
        } else if ("total".equals(type)) {
            key = type;
        }
        Object total = redisUtil.hget(RedisKeyUtil.PREFIX, key);
        if (total!=null){
            return Integer.parseInt(total.toString());
        }else {
            return 0;
        }
    }
}
