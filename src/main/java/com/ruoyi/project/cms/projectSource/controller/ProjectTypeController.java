package com.ruoyi.project.cms.projectSource.controller;

import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.framework.web.domain.Ztree;
import com.ruoyi.project.cms.projectSource.domain.ProjectType;
import com.ruoyi.project.cms.projectSource.service.IProjectTypeService;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 文章类型Controller
 * 
 * @author ruoyi
 * @date 2020-06-14
 */
@Controller
@RequestMapping("/cms/cms")
public class ProjectTypeController extends BaseController
{
    private String prefix = "cms/projectType";

    @Autowired
    private IProjectTypeService projectTypeService;

    @RequiresPermissions("cms:cms:view")
    @GetMapping()
    public String cms()
    {
        return prefix + "/cms";
    }

    /**
     * 查询文章类型树列表
     */
    @RequiresPermissions("cms:cms:list")
    @PostMapping("/list")
    @ResponseBody
    public List<ProjectType> list(ProjectType projectType)
    {
        List<ProjectType> list = projectTypeService.selectProjectTypeList(projectType);
        return list;
    }

    /**
     * 导出文章类型列表
     */
    @RequiresPermissions("cms:cms:export")
    @Log(title = "文章类型", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(ProjectType projectType)
    {
        List<ProjectType> list = projectTypeService.selectProjectTypeList(projectType);
        ExcelUtil<ProjectType> util = new ExcelUtil<ProjectType>(ProjectType.class);
        return util.exportExcel(list, "cms");
    }

    /**
     * 新增文章类型
     */
    @GetMapping(value = { "/add/{id}", "/add/" })
    public String add(@PathVariable(value = "id", required = false) String id, ModelMap mmap)
    {
        if (StringUtils.isNotNull(id))
        {
            mmap.put("projectType", projectTypeService.selectProjectTypeById(Long.parseLong(id)));
        }
        return prefix + "/add";
    }

    /**
     * 新增保存文章类型
     */
    @RequiresPermissions("cms:cms:add")
    @Log(title = "文章类型", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(ProjectType projectType)
    {
        return toAjax(projectTypeService.insertProjectType(projectType));
    }

    /**
     * 修改文章类型
     */
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable("id") Long id, ModelMap mmap)
    {
        ProjectType projectType = projectTypeService.selectProjectTypeById(id);
        mmap.put("projectType", projectType);
        return prefix + "/edit";
    }

    /**
     * 修改保存文章类型
     */
    @RequiresPermissions("cms:cms:edit")
    @Log(title = "文章类型", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(ProjectType projectType)
    {
        return toAjax(projectTypeService.updateProjectType(projectType));
    }

    /**
     * 删除
     */
    @RequiresPermissions("cms:cms:remove")
    @Log(title = "文章类型", businessType = BusinessType.DELETE)
    @GetMapping("/remove/{id}")
    @ResponseBody
    public AjaxResult remove(@PathVariable("id") Long id)
    {
        return toAjax(projectTypeService.deleteProjectTypeById(id));
    }

    /**
     * 选择文章类型树
     */
    @GetMapping(value = { "/selectCmsTree/{id}", "/selectCmsTree/" })
    public String selectCmsTree(@PathVariable(value = "id", required = false) Long id, ModelMap mmap)
    {
        if (StringUtils.isNotNull(id))
        {
            mmap.put("projectType", projectTypeService.selectProjectTypeById(id));
        }
        return prefix + "/tree";
    }

    /**
     * 加载文章类型树列表
     */
    @GetMapping("/treeData")
    @ResponseBody
    public List<Ztree> treeData()
    {
        List<Ztree> ztrees = projectTypeService.selectProjectTypeTree();
        return ztrees;
    }
}
