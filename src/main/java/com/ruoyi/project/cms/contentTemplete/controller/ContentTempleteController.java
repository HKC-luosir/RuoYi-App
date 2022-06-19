package com.ruoyi.project.cms.contentTemplete.controller;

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
import com.ruoyi.project.cms.contentTemplete.domain.ContentTemplete;
import com.ruoyi.project.cms.contentTemplete.service.IContentTempleteService;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.web.page.TableDataInfo;

/**
 * 内容模板Controller
 * 
 * @author democxy
 * @date 2022-06-19
 */
@Controller
@RequestMapping("/cms/contentTemplete")
public class ContentTempleteController extends BaseController
{
    private String prefix = "cms/contentTemplete";

    @Autowired
    private IContentTempleteService contentTempleteService;

    @RequiresPermissions("cms:contentTemplete:view")
    @GetMapping()
    public String contentTemplete()
    {
        return prefix + "/contentTemplete";
    }

    @GetMapping("/all")
    @ResponseBody
    public List<ContentTemplete> getAll() {
        return contentTempleteService.selectContentTempleteList(new ContentTemplete());
    }

    /**
     * 查询内容模板列表
     */
    @RequiresPermissions("cms:contentTemplete:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(ContentTemplete contentTemplete)
    {
        startPage();
        List<ContentTemplete> list = contentTempleteService.selectContentTempleteList(contentTemplete);
        return getDataTable(list);
    }

    /**
     * 导出内容模板列表
     */
    @RequiresPermissions("cms:contentTemplete:export")
    @Log(title = "内容模板", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(ContentTemplete contentTemplete)
    {
        List<ContentTemplete> list = contentTempleteService.selectContentTempleteList(contentTemplete);
        ExcelUtil<ContentTemplete> util = new ExcelUtil<ContentTemplete>(ContentTemplete.class);
        return util.exportExcel(list, "contentTemplete");
    }

    /**
     * 新增内容模板
     */
    @GetMapping("/add")
    public String add()
    {
        return prefix + "/add";
    }

    /**
     * 新增保存内容模板
     */
    @RequiresPermissions("cms:contentTemplete:add")
    @Log(title = "内容模板", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(ContentTemplete contentTemplete)
    {
        return toAjax(contentTempleteService.insertContentTemplete(contentTemplete));
    }

    /**
     * 修改内容模板
     */
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable("id") String id, ModelMap mmap)
    {
        ContentTemplete contentTemplete = contentTempleteService.selectContentTempleteById(id);
        mmap.put("contentTemplete", contentTemplete);
        return prefix + "/edit";
    }

    /**
     * 修改保存内容模板
     */
    @RequiresPermissions("cms:contentTemplete:edit")
    @Log(title = "内容模板", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(ContentTemplete contentTemplete)
    {
        return toAjax(contentTempleteService.updateContentTemplete(contentTemplete));
    }

    /**
     * 删除内容模板
     */
    @RequiresPermissions("cms:contentTemplete:remove")
    @Log(title = "内容模板", businessType = BusinessType.DELETE)
    @PostMapping( "/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        return toAjax(contentTempleteService.deleteContentTempleteByIds(ids));
    }
}
