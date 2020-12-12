package com.ruoyi.project.wechat.followinfo.controller;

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
import com.ruoyi.project.wechat.followinfo.domain.FollowInfo;
import com.ruoyi.project.wechat.followinfo.service.IFollowInfoService;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.web.page.TableDataInfo;

/**
 * 关注详情Controller
 * 
 * @author democxy
 * @date 2020-12-12
 */
@Controller
@RequestMapping("/wechat/followinfo")
public class FollowInfoController extends BaseController
{
    private String prefix = "wechat/followinfo";

    @Autowired
    private IFollowInfoService followInfoService;

    @RequiresPermissions("wechat:followinfo:view")
    @GetMapping()
    public String followinfo()
    {
        return prefix + "/followinfo";
    }

    /**
     * 查询关注详情列表
     */
    @RequiresPermissions("wechat:followinfo:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(FollowInfo followInfo)
    {
        startPage();
        List<FollowInfo> list = followInfoService.selectFollowInfoList(followInfo);
        return getDataTable(list);
    }

    /**
     * 导出关注详情列表
     */
    @RequiresPermissions("wechat:followinfo:export")
    @Log(title = "关注详情", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(FollowInfo followInfo)
    {
        List<FollowInfo> list = followInfoService.selectFollowInfoList(followInfo);
        ExcelUtil<FollowInfo> util = new ExcelUtil<FollowInfo>(FollowInfo.class);
        return util.exportExcel(list, "followinfo");
    }

    /**
     * 新增关注详情
     */
    @GetMapping("/add")
    public String add()
    {
        return prefix + "/add";
    }

    /**
     * 新增保存关注详情
     */
    @RequiresPermissions("wechat:followinfo:add")
    @Log(title = "关注详情", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @ResponseBody
    public AjaxResult addSave(FollowInfo followInfo)
    {
        return toAjax(followInfoService.insertFollowInfo(followInfo));
    }

    /**
     * 修改关注详情
     */
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable("id") Long id, ModelMap mmap)
    {
        FollowInfo followInfo = followInfoService.selectFollowInfoById(id);
        mmap.put("followInfo", followInfo);
        return prefix + "/edit";
    }

    /**
     * 修改保存关注详情
     */
    @RequiresPermissions("wechat:followinfo:edit")
    @Log(title = "关注详情", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    @ResponseBody
    public AjaxResult editSave(FollowInfo followInfo)
    {
        return toAjax(followInfoService.updateFollowInfo(followInfo));
    }

    /**
     * 删除关注详情
     */
    @RequiresPermissions("wechat:followinfo:remove")
    @Log(title = "关注详情", businessType = BusinessType.DELETE)
    @PostMapping( "/remove")
    @ResponseBody
    public AjaxResult remove(String ids)
    {
        return toAjax(followInfoService.deleteFollowInfoByIds(ids));
    }
}
