package com.ruoyi.project.wechat.keywordinfo.service;

import java.util.List;
import com.ruoyi.project.wechat.keywordinfo.domain.KeywordInfo;

/**
 * 关键词回复Service接口
 * 
 * @author democxy
 * @date 2020-12-12
 */
public interface IKeywordInfoService 
{
    /**
     * 查询关键词回复
     * 
     * @param id 关键词回复ID
     * @return 关键词回复
     */
    public KeywordInfo selectKeywordInfoById(Long id);

    KeywordInfo selectKeywordInfoByKeyword(String keyword);

    /**
     * 查询关键词回复列表
     * 
     * @param keywordInfo 关键词回复
     * @return 关键词回复集合
     */
    public List<KeywordInfo> selectKeywordInfoList(KeywordInfo keywordInfo);

    /**
     * 新增关键词回复
     * 
     * @param keywordInfo 关键词回复
     * @return 结果
     */
    public int insertKeywordInfo(KeywordInfo keywordInfo);

    /**
     * 修改关键词回复
     * 
     * @param keywordInfo 关键词回复
     * @return 结果
     */
    public int updateKeywordInfo(KeywordInfo keywordInfo);

    /**
     * 批量删除关键词回复
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deleteKeywordInfoByIds(String ids);

    /**
     * 删除关键词回复信息
     * 
     * @param id 关键词回复ID
     * @return 结果
     */
    public int deleteKeywordInfoById(Long id);
}
