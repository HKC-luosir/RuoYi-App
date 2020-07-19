package com.ruoyi.project.cms.adHref.controller;

import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.framework.web.page.TableDataInfo;
import com.ruoyi.project.cms.adHref.domain.AdHref;
import com.ruoyi.project.cms.adHref.service.IAdHrefService;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 广告信息操作处理
 * 
 * @author shiling_deng
 * @date 2019-08-02
 */
@Controller
@RequestMapping("/cms/adHref")
public class AdHrefController extends BaseController
{
    private String prefix = "cms/adHref";
	
	@Autowired
	private IAdHrefService adHrefService;
	
	@RequiresPermissions("cms:adHref:view")
	@GetMapping()
	public String adHref()
	{
	    return prefix + "/adHref";
	}
	
	/**
	 * 查询广告列表
	 */
	@RequiresPermissions("cms:adHref:list")
	@PostMapping("/list")
	@ResponseBody
	public TableDataInfo list(AdHref adHref)
	{
		startPage();
        List<AdHref> list = adHrefService.selectAdHrefList(adHref);
		return getDataTable(list);
	}
	
	
	/**
	 * 导出广告列表
	 */
	@RequiresPermissions("cms:adHref:export")
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(AdHref adHref)
    {
    	List<AdHref> list = adHrefService.selectAdHrefList(adHref);
        ExcelUtil<AdHref> util = new ExcelUtil<AdHref>(AdHref.class);
        return util.exportExcel(list, "adHref");
    }
	
	/**
	 * 新增广告
	 */
	@GetMapping("/add")
	public String add()
	{
	    return prefix + "/add";
	}
	
	/**
	 * 新增保存广告
	 */
	@RequiresPermissions("cms:adHref:add")
	@Log(title = "广告", businessType = BusinessType.INSERT)
	@PostMapping("/add")
	@ResponseBody
	public AjaxResult addSave(AdHref adHref)
	{		
		return toAjax(adHrefService.insertAdHref(adHref));
	}

	/**
	 * 修改广告
	 */
	@GetMapping("/edit/{id}")
	public String edit(@PathVariable("id") String id, ModelMap mmap)
	{
		AdHref adHref = adHrefService.selectAdHrefById(id);
		mmap.put("adHref", adHref);
	    return prefix + "/edit";
	}
	
	/**
	 * 修改保存广告
	 */
	@RequiresPermissions("cms:adHref:edit")
	@Log(title = "广告", businessType = BusinessType.UPDATE)
	@PostMapping("/edit")
	@ResponseBody
	public AjaxResult editSave(AdHref adHref)
	{		
		return toAjax(adHrefService.updateAdHref(adHref));
	}
	
	/**
	 * 删除广告
	 */
	@RequiresPermissions("cms:adHref:remove")
	@Log(title = "广告", businessType = BusinessType.DELETE)
	@PostMapping( "/remove")
	@ResponseBody
	public AjaxResult remove(String ids)
	{		
		return toAjax(adHrefService.deleteAdHrefByIds(ids));
	}
	
}
