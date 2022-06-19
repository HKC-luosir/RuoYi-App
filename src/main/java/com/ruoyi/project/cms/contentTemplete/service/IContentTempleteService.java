package com.ruoyi.project.cms.contentTemplete.service;

import java.util.List;
import com.ruoyi.project.cms.contentTemplete.domain.ContentTemplete;

/**
 * 内容模板Service接口
 * 
 * @author democxy
 * @date 2022-06-19
 */
public interface IContentTempleteService 
{
    /**
     * 查询内容模板
     * 
     * @param id 内容模板ID
     * @return 内容模板
     */
    public ContentTemplete selectContentTempleteById(String id);

    /**
     * 查询内容模板列表
     * 
     * @param contentTemplete 内容模板
     * @return 内容模板集合
     */
    public List<ContentTemplete> selectContentTempleteList(ContentTemplete contentTemplete);

    /**
     * 新增内容模板
     * 
     * @param contentTemplete 内容模板
     * @return 结果
     */
    public int insertContentTemplete(ContentTemplete contentTemplete);

    /**
     * 修改内容模板
     * 
     * @param contentTemplete 内容模板
     * @return 结果
     */
    public int updateContentTemplete(ContentTemplete contentTemplete);

    /**
     * 批量删除内容模板
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deleteContentTempleteByIds(String ids);

    /**
     * 删除内容模板信息
     * 
     * @param id 内容模板ID
     * @return 结果
     */
    public int deleteContentTempleteById(String id);
}
