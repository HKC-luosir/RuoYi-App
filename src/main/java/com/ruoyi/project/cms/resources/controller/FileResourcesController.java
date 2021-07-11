package com.ruoyi.project.cms.resources.controller;

import java.io.IOException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import com.alibaba.fastjson.JSONObject;
import com.ruoyi.common.utils.AliyunOssUtil;
import com.ruoyi.common.utils.IdGenUtil;
import com.sun.org.apache.regexp.internal.RE;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.ruoyi.project.cms.resources.domain.FileResources;
import com.ruoyi.project.cms.resources.service.IFileResourcesService;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.web.page.TableDataInfo;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 资源管理Controller
 * 
 * @author democxy
 * @date 2021-05-26
 */
@Controller
@RequestMapping("/cms/resources")
public class FileResourcesController extends BaseController
{
    private String prefix = "cms/resources";

    @Autowired
    private IFileResourcesService fileResourcesService;

    @RequiresPermissions("cms:resources:view")
    @GetMapping()
    public String resources()
    {
        return prefix + "/resources";
    }

    /**
     * 查询资源管理列表
     */
    @RequiresPermissions("cms:resources:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(FileResources fileResources)
    {
        startPage();
        List<FileResources> list = fileResourcesService.selectFileResourcesList(fileResources);
        return getDataTable(list);
    }

    /**
     * 导出资源管理列表
     */
    @RequiresPermissions("cms:resources:export")
    @Log(title = "资源管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(FileResources fileResources)
    {
        List<FileResources> list = fileResourcesService.selectFileResourcesList(fileResources);
        ExcelUtil<FileResources> util = new ExcelUtil<FileResources>(FileResources.class);
        return util.exportExcel(list, "resources");
    }

    /**
     * 新增资源管理
     */
    @GetMapping("/add")
    public String add()
    {
        return prefix + "/add";
    }

    /**
     * 新增保存资源管理
     */
    @RequiresPermissions("cms:resources:add")
    @Log(title = "资源管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(FileResources fileResources)
    {
        return toAjax(1);
    }

    /**
     * 修改资源管理
     */
    @GetMapping("/edit/{id}")
    @ResponseBody
    public void edit(@PathVariable("id") String id, ModelMap mmap)
    {
        FileResources fileResources = fileResourcesService.selectFileResourcesById(id);
        AliyunOssUtil.download(fileResources.getFilePath(), fileResources.getOriginalName());
    }

    /**
     * 修改保存资源管理
     */
    @RequiresPermissions("cms:resources:edit")
    @Log(title = "资源管理", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(FileResources fileResources)
    {
        return toAjax(fileResourcesService.updateFileResources(fileResources));
    }

    /**
     * 删除资源管理
     */
    @RequiresPermissions("cms:resources:remove")
    @Log(title = "资源管理", businessType = BusinessType.DELETE)
    @PostMapping( "/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        return toAjax(fileResourcesService.deleteFileResourcesByIds(ids));
    }


    @RequestMapping(value = "/upload")
    @ResponseBody
    public String upload(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Map<String,Object> resultMap = new HashMap<String,Object>();
        try {
            MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
            /** 页面控件的文件流* */
            MultipartFile multipartFile = null;
            Map map = multipartRequest.getFileMap();
            for (Iterator i = map.keySet().iterator(); i.hasNext();) {
                Object obj = i.next();
                multipartFile = (MultipartFile) map.get(obj);
                String upload = AliyunOssUtil.upload(multipartFile);
                FileResources fileResources = JSONObject.parseObject(upload, FileResources.class);
                fileResources.setId(IdGenUtil.getRandomNumr());
                fileResourcesService.insertFileResources(fileResources);
                System.out.println(fileResources.getId());
                resultMap.put("status", true);
                resultMap.put("message", "应用上传成功");
                resultMap.put("oldName", fileResources.getOriginalName());
                resultMap.put("newVersionName", fileResources.getFileName());
                resultMap.put("fileMd5", "");
                resultMap.put("fileType", "");
                resultMap.put("filePath", fileResources.getId());
            }
        } catch (Exception e) {
            resultMap.put("status", false);
        }

        return JSONObject.toJSONString(resultMap);
    }
}
