package com.ruoyi.project.cms.app.service.impl;

import java.util.Date;
import java.util.List;

import com.ruoyi.common.utils.IdGenUtil;
import com.ruoyi.project.front.api.dto.AppUpdateDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.project.cms.app.mapper.AppInfoMapper;
import com.ruoyi.project.cms.app.domain.AppInfo;
import com.ruoyi.project.cms.app.service.IAppInfoService;
import com.ruoyi.common.utils.text.Convert;

/**
 * 安装包管理Service业务层处理
 * 
 * @author democxy
 * @date 2022-03-28
 */
@Service
public class AppInfoServiceImpl implements IAppInfoService 
{
    @Autowired
    private AppInfoMapper appInfoMapper;

    /**
     * 查询安装包管理
     * 
     * @param id 安装包管理ID
     * @return 安装包管理
     */
    @Override
    public AppInfo selectAppInfoById(Long id)
    {
        return appInfoMapper.selectAppInfoById(id);
    }

    /**
     * 获取最新版本信息
     *
     * @param appUpdateDTO
     * @return
     */
    @Override
    public AppInfo getLastVersion(AppUpdateDTO appUpdateDTO) {
        return appInfoMapper.getLastVersion(appUpdateDTO);
    }

    /**
     * 查询安装包管理列表
     * 
     * @param appInfo 安装包管理
     * @return 安装包管理
     */
    @Override
    public List<AppInfo> selectAppInfoList(AppInfo appInfo)
    {
        return appInfoMapper.selectAppInfoList(appInfo);
    }

    /**
     * 新增安装包管理
     * 
     * @param appInfo 安装包管理
     * @return 结果
     */
    @Override
    public int insertAppInfo(AppInfo appInfo)
    {
        appInfo.setId(System.currentTimeMillis());
        appInfo.setUploadTime(new Date());
        appInfo.setDowns(0l);
        return appInfoMapper.insertAppInfo(appInfo);
    }

    /**
     * 修改安装包管理
     * 
     * @param appInfo 安装包管理
     * @return 结果
     */
    @Override
    public int updateAppInfo(AppInfo appInfo)
    {
        return appInfoMapper.updateAppInfo(appInfo);
    }

    /**
     * 删除安装包管理对象
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    public int deleteAppInfoByIds(String ids)
    {
        return appInfoMapper.deleteAppInfoByIds(Convert.toStrArray(ids));
    }

    /**
     * 删除安装包管理信息
     * 
     * @param id 安装包管理ID
     * @return 结果
     */
    @Override
    public int deleteAppInfoById(Long id)
    {
        return appInfoMapper.deleteAppInfoById(id);
    }
}
