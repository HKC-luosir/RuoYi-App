package com.ruoyi.project.front.utils;

import com.ruoyi.common.utils.DateUtils;

public class RedisKeyUtil {


    public static final String PREFIX = "webCount";

    public static final int CACHE_TIME = 60*60*24*7;

    public static String getCurDayKey(){
        return PREFIX+":"+ DateUtils.dateTime();
    }

}
