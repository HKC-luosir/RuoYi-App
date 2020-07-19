package com.ruoyi.project.cms.projectSource.service.impl;

import com.ruoyi.common.utils.text.Convert;
import com.ruoyi.framework.web.domain.Ztree;
import com.ruoyi.project.cms.projectSource.domain.ProjectType;
import com.ruoyi.project.cms.projectSource.mapper.ProjectTypeMapper;
import com.ruoyi.project.cms.projectSource.service.IProjectTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 文章类型Service业务层处理
 * 
 * @author ruoyi
 * @date 2020-06-14
 */
@Service
public class ProjectTypeServiceImpl implements IProjectTypeService 
{
    @Autowired
    private ProjectTypeMapper projectTypeMapper;

    /**
     * 查询文章类型
     * 
     * @param id 文章类型ID
     * @return 文章类型
     */
    @Override
    public ProjectType selectProjectTypeById(Long id)
    {
        return projectTypeMapper.selectProjectTypeById(id);
    }

    /**
     * 查询文章类型列表
     * 
     * @param projectType 文章类型
     * @return 文章类型
     */
    @Override
    public List<ProjectType> selectProjectTypeList(ProjectType projectType)
    {
        return projectTypeMapper.selectProjectTypeList(projectType);
    }

    /**
     * 新增文章类型
     * 
     * @param projectType 文章类型
     * @return 结果
     */
    @Override
    public int insertProjectType(ProjectType projectType)
    {
        if (Objects.isNull(projectType.getParentId())) projectType.setParentId(0l);
        return projectTypeMapper.insertProjectType(projectType);
    }

    /**
     * 修改文章类型
     * 
     * @param projectType 文章类型
     * @return 结果
     */
    @Override
    public int updateProjectType(ProjectType projectType)
    {
        return projectTypeMapper.updateProjectType(projectType);
    }

    /**
     * 删除文章类型对象
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    public int deleteProjectTypeByIds(String ids)
    {
        return projectTypeMapper.deleteProjectTypeByIds(Convert.toStrArray(ids));
    }

    /**
     * 删除文章类型信息
     * 
     * @param id 文章类型ID
     * @return 结果
     */
    @Override
    public int deleteProjectTypeById(Long id)
    {
        return projectTypeMapper.deleteProjectTypeById(id);
    }

    /**
     * 查询文章类型树列表
     * 
     * @return 所有文章类型信息
     */
    @Override
    public List<Ztree> selectProjectTypeTree()
    {
        List<ProjectType> projectTypeList = projectTypeMapper.selectProjectTypeList(new ProjectType());
        List<Ztree> ztrees = new ArrayList<Ztree>();
        for (ProjectType projectType : projectTypeList)
        {
            Ztree ztree = new Ztree();
            ztree.setId(projectType.getId());
            ztree.setpId(projectType.getParentId());
            ztree.setName(projectType.getName());
            ztree.setTitle(projectType.getName());
            ztrees.add(ztree);
        }
        return ztrees;
    }
}
