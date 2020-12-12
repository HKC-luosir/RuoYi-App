package com.ruoyi.project.wechat.keywordinfo.controller;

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
import com.ruoyi.project.wechat.keywordinfo.domain.KeywordInfo;
import com.ruoyi.project.wechat.keywordinfo.service.IKeywordInfoService;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.web.page.TableDataInfo;

/**
 * 关键词回复Controller
 * 
 * @author democxy
 * @date 2020-12-12
 */
@Controller
@RequestMapping("/wechat/keywordinfo")
public class KeywordInfoController extends BaseController
{
    private String prefix = "wechat/keywordinfo";

    @Autowired
    private IKeywordInfoService keywordInfoService;

    @RequiresPermissions("wechat:keywordinfo:view")
    @GetMapping()
    public String keywordinfo()
    {
        return prefix + "/keywordinfo";
    }

    /**
     * 查询关键词回复列表
     */
    @RequiresPermissions("wechat:keywordinfo:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(KeywordInfo keywordInfo)
    {
        startPage();
        List<KeywordInfo> list = keywordInfoService.selectKeywordInfoList(keywordInfo);
        return getDataTable(list);
    }

    /**
     * 导出关键词回复列表
     */
    @RequiresPermissions("wechat:keywordinfo:export")
    @Log(title = "关键词回复", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(KeywordInfo keywordInfo)
    {
        List<KeywordInfo> list = keywordInfoService.selectKeywordInfoList(keywordInfo);
        ExcelUtil<KeywordInfo> util = new ExcelUtil<KeywordInfo>(KeywordInfo.class);
        return util.exportExcel(list, "keywordinfo");
    }

    /**
     * 新增关键词回复
     */
    @GetMapping("/add")
    public String add()
    {
        return prefix + "/add";
    }

    /**
     * 新增保存关键词回复
     */
    @RequiresPermissions("wechat:keywordinfo:add")
    @Log(title = "关键词回复", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(KeywordInfo keywordInfo)
    {
        return toAjax(keywordInfoService.insertKeywordInfo(keywordInfo));
    }

    /**
     * 修改关键词回复
     */
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable("id") Long id, ModelMap mmap)
    {
        KeywordInfo keywordInfo = keywordInfoService.selectKeywordInfoById(id);
        mmap.put("keywordInfo", keywordInfo);
        return prefix + "/edit";
    }

    /**
     * 修改保存关键词回复
     */
    @RequiresPermissions("wechat:keywordinfo:edit")
    @Log(title = "关键词回复", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(KeywordInfo keywordInfo)
    {
        return toAjax(keywordInfoService.updateKeywordInfo(keywordInfo));
    }

    /**
     * 删除关键词回复
     */
    @RequiresPermissions("wechat:keywordinfo:remove")
    @Log(title = "关键词回复", businessType = BusinessType.DELETE)
    @PostMapping( "/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        return toAjax(keywordInfoService.deleteKeywordInfoByIds(ids));
    }
}
