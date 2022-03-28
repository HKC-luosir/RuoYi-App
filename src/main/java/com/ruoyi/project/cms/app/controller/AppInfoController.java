package com.ruoyi.project.cms.app.controller;

import java.util.List;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.ruoyi.project.cms.app.domain.AppInfo;
import com.ruoyi.project.cms.app.service.IAppInfoService;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.web.page.TableDataInfo;

/**
 * 安装包管理Controller
 * 
 * @author democxy
 * @date 2022-03-28
 */
@Controller
@RequestMapping("/cms/app")
public class AppInfoController extends BaseController
{
    private String prefix = "cms/app";

    @Autowired
    private IAppInfoService appInfoService;

    @RequiresPermissions("cms:app:view")
    @GetMapping()
    public String app()
    {
        return prefix + "/app";
    }

    /**
     * 查询安装包管理列表
     */
    @RequiresPermissions("cms:app:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(AppInfo appInfo)
    {
        startPage();
        List<AppInfo> list = appInfoService.selectAppInfoList(appInfo);
        return getDataTable(list);
    }

    /**
     * 导出安装包管理列表
     */
    @RequiresPermissions("cms:app:export")
    @Log(title = "安装包管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(AppInfo appInfo)
    {
        List<AppInfo> list = appInfoService.selectAppInfoList(appInfo);
        ExcelUtil<AppInfo> util = new ExcelUtil<AppInfo>(AppInfo.class);
        return util.exportExcel(list, "app");
    }

    /**
     * 新增安装包管理
     */
    @GetMapping("/add")
    public String add()
    {
        return prefix + "/add";
    }

    /**
     * 新增保存安装包管理
     */
    @RequiresPermissions("cms:app:add")
    @Log(title = "安装包管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(AppInfo appInfo)
    {
        return toAjax(appInfoService.insertAppInfo(appInfo));
    }

    /**
     * 修改安装包管理
     */
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable("id") Long id, ModelMap mmap)
    {
        AppInfo appInfo = appInfoService.selectAppInfoById(id);
        mmap.put("appInfo", appInfo);
        return prefix + "/edit";
    }

    /**
     * 修改保存安装包管理
     */
    @RequiresPermissions("cms:app:edit")
    @Log(title = "安装包管理", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(AppInfo appInfo)
    {
        return toAjax(appInfoService.updateAppInfo(appInfo));
    }

    /**
     * 删除安装包管理
     */
    @RequiresPermissions("cms:app:remove")
    @Log(title = "安装包管理", businessType = BusinessType.DELETE)
    @PostMapping( "/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        return toAjax(appInfoService.deleteAppInfoByIds(ids));
    }
}
