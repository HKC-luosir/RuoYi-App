package com.ruoyi.project.wechat.followinfo.service;

import java.util.List;
import com.ruoyi.project.wechat.followinfo.domain.FollowInfo;

/**
 * 关注详情Service接口
 * 
 * @author democxy
 * @date 2020-12-12
 */
public interface IFollowInfoService 
{
    /**
     * 查询关注详情
     * 
     * @param id 关注详情ID
     * @return 关注详情
     */
    public FollowInfo selectFollowInfoById(Long id);

    /**
     * 查询关注详情列表
     * 
     * @param followInfo 关注详情
     * @return 关注详情集合
     */
    public List<FollowInfo> selectFollowInfoList(FollowInfo followInfo);

    /**
     * 新增关注详情
     * 
     * @param followInfo 关注详情
     * @return 结果
     */
    public int insertFollowInfo(FollowInfo followInfo);

    /**
     * 修改关注详情
     * 
     * @param followInfo 关注详情
     * @return 结果
     */
    public int updateFollowInfo(FollowInfo followInfo);

    /**
     * 批量删除关注详情
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deleteFollowInfoByIds(String ids);

    /**
     * 删除关注详情信息
     * 
     * @param id 关注详情ID
     * @return 结果
     */
    public int deleteFollowInfoById(Long id);
}
