package com.ruoyi.project.cms.app.mapper;

import java.util.List;
import com.ruoyi.project.cms.app.domain.AppInfo;
import com.ruoyi.project.front.api.dto.AppUpdateDTO;

/**
 * 安装包管理Mapper接口
 * 
 * @author democxy
 * @date 2022-03-28
 */
public interface AppInfoMapper 
{
    /**
     * 查询安装包管理
     * 
     * @param id 安装包管理ID
     * @return 安装包管理
     */
    public AppInfo selectAppInfoById(Long id);

    /**
     * 获取最新版本信息
     * @param appUpdateDTO
     * @return
     */
    AppInfo getLastVersion(AppUpdateDTO appUpdateDTO);

    /**
     * 查询安装包管理列表
     * 
     * @param appInfo 安装包管理
     * @return 安装包管理集合
     */
    public List<AppInfo> selectAppInfoList(AppInfo appInfo);

    /**
     * 新增安装包管理
     * 
     * @param appInfo 安装包管理
     * @return 结果
     */
    public int insertAppInfo(AppInfo appInfo);

    /**
     * 修改安装包管理
     * 
     * @param appInfo 安装包管理
     * @return 结果
     */
    public int updateAppInfo(AppInfo appInfo);

    /**
     * 删除安装包管理
     * 
     * @param id 安装包管理ID
     * @return 结果
     */
    public int deleteAppInfoById(Long id);

    /**
     * 批量删除安装包管理
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deleteAppInfoByIds(String[] ids);
}
