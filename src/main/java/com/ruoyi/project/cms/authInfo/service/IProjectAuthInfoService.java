package com.ruoyi.project.cms.authInfo.service;

import java.util.List;
import com.ruoyi.project.cms.authInfo.domain.ProjectAuthInfo;

/**
 * 项目授权Service接口
 * 
 * @author democxy
 * @date 2022-06-24
 */
public interface IProjectAuthInfoService 
{
    /**
     * 查询项目授权
     * 
     * @param id 项目授权ID
     * @return 项目授权
     */
    public ProjectAuthInfo selectProjectAuthInfoById(String id);

    /**
     * 查询项目授权列表
     * 
     * @param projectAuthInfo 项目授权
     * @return 项目授权集合
     */
    public List<ProjectAuthInfo> selectProjectAuthInfoList(ProjectAuthInfo projectAuthInfo);

    /**
     * 新增项目授权
     * 
     * @param projectAuthInfo 项目授权
     * @return 结果
     */
    public int insertProjectAuthInfo(ProjectAuthInfo projectAuthInfo);

    /**
     * 修改项目授权
     * 
     * @param projectAuthInfo 项目授权
     * @return 结果
     */
    public int updateProjectAuthInfo(ProjectAuthInfo projectAuthInfo);

    /**
     * 批量删除项目授权
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deleteProjectAuthInfoByIds(String ids);

    /**
     * 删除项目授权信息
     * 
     * @param id 项目授权ID
     * @return 结果
     */
    public int deleteProjectAuthInfoById(String id);
}
