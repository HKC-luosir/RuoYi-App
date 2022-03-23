package com.ruoyi.project.front.utils;

import com.ruoyi.common.utils.IdGenUtil;
import com.ruoyi.common.utils.redis.RedisUtil;
import com.ruoyi.project.cms.collectInfo.domain.CollectInfo;
import com.ruoyi.project.cms.collectInfo.service.ICollectInfoService;
import com.ruoyi.project.cms.member.domain.Member;
import com.ruoyi.project.cms.projectSource.domain.ProjectSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * @author democxy
 * @version 2022/3/23 8:37
 */
@Component
public class CacheUtil {

    @Autowired
    RedisUtil redisUtil;
    @Autowired
    ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Autowired
    ICollectInfoService collectInfoService;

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

    public void cacheLooks(String projectId, String title, String memberId) {
        threadPoolTaskExecutor.execute(() -> {
            CollectInfo collectInfo = new CollectInfo();
            collectInfo.setMemberId(memberId);
            collectInfo.setTableId(projectId);
            collectInfo.setType("1");
            List<CollectInfo> collectInfos = collectInfoService.selectCollectInfoList(collectInfo);
            collectInfo.setTableName("cms_project_source");
            collectInfo.setTableTitle(title);
            if (collectInfos != null && collectInfos.size() > 0) {
                CollectInfo collectInfo1 = collectInfos.get(0);
                collectInfo.setId(collectInfo1.getId());
                collectInfo.setCollectTime(new Date());
                collectInfoService.updateCollectInfo(collectInfo);
            } else {
                collectInfo.setCollectTime(new Date());
                collectInfo.setId(IdGenUtil.snowflakeId());
                collectInfoService.insertCollectInfo(collectInfo);
            }
        });
    }
}
