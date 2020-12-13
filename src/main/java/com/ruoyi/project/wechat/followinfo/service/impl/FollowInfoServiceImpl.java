package com.ruoyi.project.wechat.followinfo.service.impl;

import java.util.List;

import com.ruoyi.common.utils.redis.RedisUtil;
import com.ruoyi.project.front.utils.RedisKeyUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.project.wechat.followinfo.mapper.FollowInfoMapper;
import com.ruoyi.project.wechat.followinfo.domain.FollowInfo;
import com.ruoyi.project.wechat.followinfo.service.IFollowInfoService;
import com.ruoyi.common.utils.text.Convert;

/**
 * 关注详情Service业务层处理
 * 
 * @author democxy
 * @date 2020-12-12
 */
@Service
public class FollowInfoServiceImpl implements IFollowInfoService 
{
    @Autowired
    private FollowInfoMapper followInfoMapper;
    @Autowired
    RedisUtil redisUtil;

    /**
     * 查询关注详情
     * 
     * @param id 关注详情ID
     * @return 关注详情
     */
    @Override
    public FollowInfo selectFollowInfoById(Long id)
    {
        return followInfoMapper.selectFollowInfoById(id);
    }

    /**
     * 查询关注详情列表
     * 
     * @param followInfo 关注详情
     * @return 关注详情
     */
    @Override
    public List<FollowInfo> selectFollowInfoList(FollowInfo followInfo)
    {
        return followInfoMapper.selectFollowInfoList(followInfo);
    }

    /**
     * 新增关注详情
     * 
     * @param followInfo 关注详情
     * @return 结果
     */
    @Override
    public int insertFollowInfo(FollowInfo followInfo)
    {
        return followInfoMapper.insertFollowInfo(followInfo);
    }

    /**
     * 修改关注详情
     * 
     * @param followInfo 关注详情
     * @return 结果
     */
    @Override
    public int updateFollowInfo(FollowInfo followInfo)
    {
        if ("N".equals(followInfo.getHasCancle())){
            redisUtil.hdel(RedisKeyUtil.WX_PREFIX,followInfo.getOpenid());
        }
        return followInfoMapper.updateFollowInfo(followInfo);
    }

    /**
     * 删除关注详情对象
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    public int deleteFollowInfoByIds(String ids)
    {
        return followInfoMapper.deleteFollowInfoByIds(Convert.toStrArray(ids));
    }

    /**
     * 删除关注详情信息
     * 
     * @param id 关注详情ID
     * @return 结果
     */
    @Override
    public int deleteFollowInfoById(Long id)
    {
        return followInfoMapper.deleteFollowInfoById(id);
    }
}
