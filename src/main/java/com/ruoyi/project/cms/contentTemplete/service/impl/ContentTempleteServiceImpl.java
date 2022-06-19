package com.ruoyi.project.cms.contentTemplete.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.IdGenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.project.cms.contentTemplete.mapper.ContentTempleteMapper;
import com.ruoyi.project.cms.contentTemplete.domain.ContentTemplete;
import com.ruoyi.project.cms.contentTemplete.service.IContentTempleteService;
import com.ruoyi.common.utils.text.Convert;

/**
 * 内容模板Service业务层处理
 * 
 * @author democxy
 * @date 2022-06-19
 */
@Service
public class ContentTempleteServiceImpl implements IContentTempleteService 
{
    @Autowired
    private ContentTempleteMapper contentTempleteMapper;

    /**
     * 查询内容模板
     * 
     * @param id 内容模板ID
     * @return 内容模板
     */
    @Override
    public ContentTemplete selectContentTempleteById(String id)
    {
        return contentTempleteMapper.selectContentTempleteById(id);
    }

    /**
     * 查询内容模板列表
     * 
     * @param contentTemplete 内容模板
     * @return 内容模板
     */
    @Override
    public List<ContentTemplete> selectContentTempleteList(ContentTemplete contentTemplete)
    {
        return contentTempleteMapper.selectContentTempleteList(contentTemplete);
    }

    /**
     * 新增内容模板
     * 
     * @param contentTemplete 内容模板
     * @return 结果
     */
    @Override
    public int insertContentTemplete(ContentTemplete contentTemplete)
    {
        contentTemplete.setId(IdGenUtil.snowflakeId());
        contentTemplete.setCreateTime(DateUtils.getNowDate());
        return contentTempleteMapper.insertContentTemplete(contentTemplete);
    }

    /**
     * 修改内容模板
     * 
     * @param contentTemplete 内容模板
     * @return 结果
     */
    @Override
    public int updateContentTemplete(ContentTemplete contentTemplete)
    {
        contentTemplete.setUpdateTime(DateUtils.getNowDate());
        return contentTempleteMapper.updateContentTemplete(contentTemplete);
    }

    /**
     * 删除内容模板对象
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    public int deleteContentTempleteByIds(String ids)
    {
        return contentTempleteMapper.deleteContentTempleteByIds(Convert.toStrArray(ids));
    }

    /**
     * 删除内容模板信息
     * 
     * @param id 内容模板ID
     * @return 结果
     */
    @Override
    public int deleteContentTempleteById(String id)
    {
        return contentTempleteMapper.deleteContentTempleteById(id);
    }
}
