package com.ruoyi.project.cms.authInfo.service.impl;

import java.util.List;

import com.ruoyi.common.utils.IdGenUtil;
import com.ruoyi.project.cms.authInfo.utils.RsaEncryptUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.project.cms.authInfo.mapper.ProjectAuthInfoMapper;
import com.ruoyi.project.cms.authInfo.domain.ProjectAuthInfo;
import com.ruoyi.project.cms.authInfo.service.IProjectAuthInfoService;
import com.ruoyi.common.utils.text.Convert;

/**
 * 项目授权Service业务层处理
 * 
 * @author democxy
 * @date 2022-06-24
 */
@Service
public class ProjectAuthInfoServiceImpl implements IProjectAuthInfoService 
{
    @Autowired
    private ProjectAuthInfoMapper projectAuthInfoMapper;

    /**
     * 查询项目授权
     * 
     * @param id 项目授权ID
     * @return 项目授权
     */
    @Override
    public ProjectAuthInfo selectProjectAuthInfoById(String id)
    {
        return projectAuthInfoMapper.selectProjectAuthInfoById(id);
    }

    /**
     * 查询项目授权列表
     * 
     * @param projectAuthInfo 项目授权
     * @return 项目授权
     */
    @Override
    public List<ProjectAuthInfo> selectProjectAuthInfoList(ProjectAuthInfo projectAuthInfo)
    {
        return projectAuthInfoMapper.selectProjectAuthInfoList(projectAuthInfo);
    }

    /**
     * 新增项目授权
     * 
     * @param projectAuthInfo 项目授权
     * @return 结果
     */
    @Override
    public int insertProjectAuthInfo(ProjectAuthInfo projectAuthInfo)
    {
        projectAuthInfo.setId(IdGenUtil.snowflakeId());
        RsaEncryptUtils.encrypt(projectAuthInfo);
        return projectAuthInfoMapper.insertProjectAuthInfo(projectAuthInfo);
    }

    /**
     * 修改项目授权
     * 
     * @param projectAuthInfo 项目授权
     * @return 结果
     */
    @Override
    public int updateProjectAuthInfo(ProjectAuthInfo projectAuthInfo)
    {
        RsaEncryptUtils.encrypt(projectAuthInfo);
        return projectAuthInfoMapper.updateProjectAuthInfo(projectAuthInfo);
    }

    /**
     * 删除项目授权对象
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    public int deleteProjectAuthInfoByIds(String ids)
    {
        return projectAuthInfoMapper.deleteProjectAuthInfoByIds(Convert.toStrArray(ids));
    }

    /**
     * 删除项目授权信息
     * 
     * @param id 项目授权ID
     * @return 结果
     */
    @Override
    public int deleteProjectAuthInfoById(String id)
    {
        return projectAuthInfoMapper.deleteProjectAuthInfoById(id);
    }
}
