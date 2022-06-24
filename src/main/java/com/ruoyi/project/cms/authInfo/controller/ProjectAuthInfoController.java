package com.ruoyi.project.cms.authInfo.controller;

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
import com.ruoyi.project.cms.authInfo.domain.ProjectAuthInfo;
import com.ruoyi.project.cms.authInfo.service.IProjectAuthInfoService;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.web.page.TableDataInfo;

/**
 * 项目授权Controller
 * 
 * @author democxy
 * @date 2022-06-24
 */
@Controller
@RequestMapping("/cms/authInfo")
public class ProjectAuthInfoController extends BaseController
{
    private String prefix = "cms/authInfo";

    @Autowired
    private IProjectAuthInfoService projectAuthInfoService;

    @RequiresPermissions("cms:authInfo:view")
    @GetMapping()
    public String authInfo()
    {
        return prefix + "/authInfo";
    }

    /**
     * 查询项目授权列表
     */
    @RequiresPermissions("cms:authInfo:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(ProjectAuthInfo projectAuthInfo)
    {
        startPage();
        List<ProjectAuthInfo> list = projectAuthInfoService.selectProjectAuthInfoList(projectAuthInfo);
        return getDataTable(list);
    }

    /**
     * 导出项目授权列表
     */
    @RequiresPermissions("cms:authInfo:export")
    @Log(title = "项目授权", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(ProjectAuthInfo projectAuthInfo)
    {
        List<ProjectAuthInfo> list = projectAuthInfoService.selectProjectAuthInfoList(projectAuthInfo);
        ExcelUtil<ProjectAuthInfo> util = new ExcelUtil<ProjectAuthInfo>(ProjectAuthInfo.class);
        return util.exportExcel(list, "authInfo");
    }

    /**
     * 新增项目授权
     */
    @GetMapping("/add")
    public String add()
    {
        return prefix + "/add";
    }

    /**
     * 新增保存项目授权
     */
    @RequiresPermissions("cms:authInfo:add")
    @Log(title = "项目授权", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(ProjectAuthInfo projectAuthInfo)
    {
        return toAjax(projectAuthInfoService.insertProjectAuthInfo(projectAuthInfo));
    }

    /**
     * 修改项目授权
     */
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable("id") String id, ModelMap mmap)
    {
        ProjectAuthInfo projectAuthInfo = projectAuthInfoService.selectProjectAuthInfoById(id);
        mmap.put("projectAuthInfo", projectAuthInfo);
        return prefix + "/edit";
    }

    /**
     * 修改保存项目授权
     */
    @RequiresPermissions("cms:authInfo:edit")
    @Log(title = "项目授权", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(ProjectAuthInfo projectAuthInfo)
    {
        return toAjax(projectAuthInfoService.updateProjectAuthInfo(projectAuthInfo));
    }

    /**
     * 删除项目授权
     */
    @RequiresPermissions("cms:authInfo:remove")
    @Log(title = "项目授权", businessType = BusinessType.DELETE)
    @PostMapping( "/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        return toAjax(projectAuthInfoService.deleteProjectAuthInfoByIds(ids));
    }
}
