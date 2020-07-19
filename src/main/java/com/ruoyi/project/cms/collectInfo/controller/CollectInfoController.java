package com.ruoyi.project.cms.collectInfo.controller;

import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.framework.web.page.TableDataInfo;
import com.ruoyi.project.cms.collectInfo.domain.CollectInfo;
import com.ruoyi.project.cms.collectInfo.service.ICollectInfoService;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 搜藏信息操作处理
 * 
 * @author shiling_deng
 * @date 2019-09-28
 */
@Controller
@RequestMapping("/cms/collectInfo")
public class CollectInfoController extends BaseController
{
    private String prefix = "cms/collectInfo";
	
	@Autowired
	private ICollectInfoService collectInfoService;
	
	@RequiresPermissions("cms:collectInfo:view")
	@GetMapping()
	public String collectInfo()
	{
	    return prefix + "/collectInfo";
	}
	
	/**
	 * 查询搜藏列表
	 */
	@RequiresPermissions("cms:collectInfo:list")
	@PostMapping("/list")
	@ResponseBody
	public TableDataInfo list(CollectInfo collectInfo)
	{
		startPage();
        List<CollectInfo> list = collectInfoService.selectCollectInfoList(collectInfo);
		return getDataTable(list);
	}
	
	
	/**
	 * 导出搜藏列表
	 */
	@RequiresPermissions("cms:collectInfo:export")
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(CollectInfo collectInfo)
    {
    	List<CollectInfo> list = collectInfoService.selectCollectInfoList(collectInfo);
        ExcelUtil<CollectInfo> util = new ExcelUtil<CollectInfo>(CollectInfo.class);
        return util.exportExcel(list, "collectInfo");
    }
	
	/**
	 * 新增搜藏
	 */
	@GetMapping("/add")
	public String add()
	{
	    return prefix + "/add";
	}
	
	/**
	 * 新增保存搜藏
	 */
	@RequiresPermissions("cms:collectInfo:add")
	@Log(title = "搜藏", businessType = BusinessType.INSERT)
	@PostMapping("/add")
	@ResponseBody
	public AjaxResult addSave(CollectInfo collectInfo)
	{		
		return toAjax(collectInfoService.insertCollectInfo(collectInfo));
	}

	/**
	 * 修改搜藏
	 */
	@GetMapping("/edit/{id}")
	public String edit(@PathVariable("id") String id, ModelMap mmap)
	{
		CollectInfo collectInfo = collectInfoService.selectCollectInfoById(id);
		mmap.put("collectInfo", collectInfo);
	    return prefix + "/edit";
	}
	
	/**
	 * 修改保存搜藏
	 */
	@RequiresPermissions("cms:collectInfo:edit")
	@Log(title = "搜藏", businessType = BusinessType.UPDATE)
	@PostMapping("/edit")
	@ResponseBody
	public AjaxResult editSave(CollectInfo collectInfo)
	{		
		return toAjax(collectInfoService.updateCollectInfo(collectInfo));
	}
	
	/**
	 * 删除搜藏
	 */
	@RequiresPermissions("cms:collectInfo:remove")
	@Log(title = "搜藏", businessType = BusinessType.DELETE)
	@PostMapping( "/remove")
	@ResponseBody
	public AjaxResult remove(String ids)
	{		
		return toAjax(collectInfoService.deleteCollectInfoByIds(ids));
	}
	
}
