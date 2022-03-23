package com.ruoyi.project.front.utils;

import com.ruoyi.common.utils.redis.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author democxy
 * @version 2022/3/23 8:37
 */
@Component
public class CacheUtil {

    @Autowired
    RedisUtil redisUtil;

    /**
     * 缓存浏览量
     */
    public Integer cacheLooks(String id) {
        //缓存浏览量
        Integer lookNums;
        Object hgt = redisUtil.hget(RedisKeyUtil.LOOK_PREFIX, id);
        if (hgt != null) {
            lookNums = Integer.parseInt(hgt.toString()) + 1;
        } else {
            lookNums = 1;
        }
        redisUtil.hset(RedisKeyUtil.LOOK_PREFIX, id, lookNums);
        return lookNums;
    }
}
