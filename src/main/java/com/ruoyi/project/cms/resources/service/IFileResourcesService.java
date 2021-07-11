package com.ruoyi.project.cms.resources.service;

import java.util.List;
import com.ruoyi.project.cms.resources.domain.FileResources;

/**
 * 资源管理Service接口
 * 
 * @author democxy
 * @date 2021-05-26
 */
public interface IFileResourcesService 
{
    /**
     * 查询资源管理
     * 
     * @param id 资源管理ID
     * @return 资源管理
     */
    public FileResources selectFileResourcesById(String id);

    /**
     * 查询资源管理列表
     * 
     * @param fileResources 资源管理
     * @return 资源管理集合
     */
    public List<FileResources> selectFileResourcesList(FileResources fileResources);

    /**
     * 新增资源管理
     * 
     * @param fileResources 资源管理
     * @return 结果
     */
    public int insertFileResources(FileResources fileResources);

    /**
     * 修改资源管理
     * 
     * @param fileResources 资源管理
     * @return 结果
     */
    public int updateFileResources(FileResources fileResources);

    /**
     * 批量删除资源管理
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deleteFileResourcesByIds(String ids);

    /**
     * 删除资源管理信息
     * 
     * @param id 资源管理ID
     * @return 结果
     */
    public int deleteFileResourcesById(String id);
}
