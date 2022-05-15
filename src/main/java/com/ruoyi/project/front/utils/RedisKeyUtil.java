package com.ruoyi.project.front.utils;

import com.ruoyi.common.utils.DateUtils;

public class RedisKeyUtil {


    public static final String PREFIX = "webCount";

    public static final String SEARCH = PREFIX+":keyword";

    public static final String RANK_SEARCH_Z_SET = "z_set:search";

    public static final String PRO_PREFIX = "pro";

    public static final String WX_PREFIX = "wx:subscribe:";

    public static final int CACHE_TIME = 60*60*24*7;

    /** 文章浏览量缓存key前缀 */
    public static final String LOOK_PREFIX = "lookNum:projects";

    public static String getCurDayKey(){
        return PREFIX+":"+ DateUtils.dateTime();
    }

}
