package com.ruoyi.project.cms.projectSource.mapper;

import com.ruoyi.project.cms.projectSource.domain.ProjectSource;

import java.util.List;

/**
 * 文章类型Mapper接口
 * 
 * @author ruoyi
 * @date 2020-06-14
 */
public interface PaChongMapper
{

    List<ProjectSource> findList();

    int updateStaus(String id);


}
