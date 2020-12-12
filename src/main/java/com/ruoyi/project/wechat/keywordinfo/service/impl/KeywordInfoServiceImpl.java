package com.ruoyi.project.wechat.keywordinfo.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.project.wechat.keywordinfo.mapper.KeywordInfoMapper;
import com.ruoyi.project.wechat.keywordinfo.domain.KeywordInfo;
import com.ruoyi.project.wechat.keywordinfo.service.IKeywordInfoService;
import com.ruoyi.common.utils.text.Convert;

/**
 * 关键词回复Service业务层处理
 * 
 * @author democxy
 * @date 2020-12-12
 */
@Service
public class KeywordInfoServiceImpl implements IKeywordInfoService 
{
    @Autowired
    private KeywordInfoMapper keywordInfoMapper;

    /**
     * 查询关键词回复
     * 
     * @param id 关键词回复ID
     * @return 关键词回复
     */
    @Override
    public KeywordInfo selectKeywordInfoById(Long id)
    {
        return keywordInfoMapper.selectKeywordInfoById(id);
    }

    /**
     * 查询关键词回复列表
     * 
     * @param keywordInfo 关键词回复
     * @return 关键词回复
     */
    @Override
    public List<KeywordInfo> selectKeywordInfoList(KeywordInfo keywordInfo)
    {
        return keywordInfoMapper.selectKeywordInfoList(keywordInfo);
    }

    /**
     * 新增关键词回复
     * 
     * @param keywordInfo 关键词回复
     * @return 结果
     */
    @Override
    public int insertKeywordInfo(KeywordInfo keywordInfo)
    {
        keywordInfo.setCreateTime(DateUtils.getNowDate());
        return keywordInfoMapper.insertKeywordInfo(keywordInfo);
    }

    /**
     * 修改关键词回复
     * 
     * @param keywordInfo 关键词回复
     * @return 结果
     */
    @Override
    public int updateKeywordInfo(KeywordInfo keywordInfo)
    {
        return keywordInfoMapper.updateKeywordInfo(keywordInfo);
    }

    /**
     * 删除关键词回复对象
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    public int deleteKeywordInfoByIds(String ids)
    {
        return keywordInfoMapper.deleteKeywordInfoByIds(Convert.toStrArray(ids));
    }

    /**
     * 删除关键词回复信息
     * 
     * @param id 关键词回复ID
     * @return 结果
     */
    @Override
    public int deleteKeywordInfoById(Long id)
    {
        return keywordInfoMapper.deleteKeywordInfoById(id);
    }
}
