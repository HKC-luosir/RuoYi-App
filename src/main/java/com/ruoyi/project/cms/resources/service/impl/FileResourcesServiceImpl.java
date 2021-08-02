package com.ruoyi.project.cms.resources.service.impl;

import java.util.Date;
import java.util.List;

import com.ruoyi.common.utils.AliyunOssUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.project.cms.resources.mapper.FileResourcesMapper;
import com.ruoyi.project.cms.resources.domain.FileResources;
import com.ruoyi.project.cms.resources.service.IFileResourcesService;
import com.ruoyi.common.utils.text.Convert;
import org.springframework.transaction.annotation.Transactional;

/**
 * 资源管理Service业务层处理
 * 
 * @author democxy
 * @date 2021-05-26
 */
@Service
public class FileResourcesServiceImpl implements IFileResourcesService 
{
    @Autowired
    private FileResourcesMapper fileResourcesMapper;

    /**
     * 查询资源管理
     * 
     * @param id 资源管理ID
     * @return 资源管理
     */
    @Override
    public FileResources selectFileResourcesById(String id)
    {
        return fileResourcesMapper.selectFileResourcesById(id);
    }

    /**
     * 查询资源管理列表
     * 
     * @param fileResources 资源管理
     * @return 资源管理
     */
    @Override
    public List<FileResources> selectFileResourcesList(FileResources fileResources)
    {
        return fileResourcesMapper.selectFileResourcesList(fileResources);
    }

    /**
     * 新增资源管理
     * 
     * @param fileResources 资源管理
     * @return 结果
     */
    @Override
    public int insertFileResources(FileResources fileResources)
    {
        fileResources.setUploadTime(new Date());
        fileResources.setDelFlag("0");
        return fileResourcesMapper.insertFileResources(fileResources);
    }

    /**
     * 修改资源管理
     * 
     * @param fileResources 资源管理
     * @return 结果
     */
    @Override
    public int updateFileResources(FileResources fileResources)
    {
        return fileResourcesMapper.updateFileResources(fileResources);
    }

    /**
     * 删除资源管理对象
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteFileResourcesByIds(String ids)
    {
        String[] strings = Convert.toStrArray(ids);
        for (int i = 0; i < strings.length; i++) {
            deleteFileResourcesById(strings[i]);
        }
        return strings.length;
    }

    /**
     * 删除资源管理信息
     * 
     * @param id 资源管理ID
     * @return 结果
     */
    @Override
    public int deleteFileResourcesById(String id)
    {
        FileResources fileResources = fileResourcesMapper.selectFileResourcesById(id);
        AliyunOssUtil.delete(fileResources.getFilePath());
        return fileResourcesMapper.deleteFileResourcesById(id);
    }
}
