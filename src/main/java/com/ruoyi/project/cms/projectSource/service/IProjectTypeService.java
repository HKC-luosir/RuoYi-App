package com.ruoyi.project.cms.projectSource.service;

import com.ruoyi.framework.web.domain.Ztree;
import com.ruoyi.project.cms.projectSource.domain.ProjectType;

import java.util.List;

/**
 * 文章类型Service接口
 * 
 * @author ruoyi
 * @date 2020-06-14
 */
public interface IProjectTypeService 
{
    /**
     * 查询文章类型
     * 
     * @param id 文章类型ID
     * @return 文章类型
     */
    public ProjectType selectProjectTypeById(Long id);

    /**
     * 查询文章类型列表
     * 
     * @param projectType 文章类型
     * @return 文章类型集合
     */
    public List<ProjectType> selectProjectTypeList(ProjectType projectType);

    /**
     * 新增文章类型
     * 
     * @param projectType 文章类型
     * @return 结果
     */
    public int insertProjectType(ProjectType projectType);

    /**
     * 修改文章类型
     * 
     * @param projectType 文章类型
     * @return 结果
     */
    public int updateProjectType(ProjectType projectType);

    /**
     * 批量删除文章类型
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deleteProjectTypeByIds(String ids);

    /**
     * 删除文章类型信息
     * 
     * @param id 文章类型ID
     * @return 结果
     */
    public int deleteProjectTypeById(Long id);

    /**
     * 查询文章类型树列表
     * 
     * @return 所有文章类型信息
     */
    public List<Ztree> selectProjectTypeTree();
}
