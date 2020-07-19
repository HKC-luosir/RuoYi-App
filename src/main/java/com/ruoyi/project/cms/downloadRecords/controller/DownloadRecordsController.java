package com.ruoyi.project.cms.downloadRecords.controller;

import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.framework.web.page.TableDataInfo;
import com.ruoyi.project.cms.downloadRecords.domain.DownloadRecords;
import com.ruoyi.project.cms.downloadRecords.service.IDownloadRecordsService;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 下载记录信息操作处理
 * 
 * @author shiling_deng
 * @date 2019-07-31
 */
@Controller
@RequestMapping("/cms/downloadRecords")
public class DownloadRecordsController extends BaseController
{
    private String prefix = "cms/downloadRecords";
	
	@Autowired
	private IDownloadRecordsService downloadRecordsService;
	
	@RequiresPermissions("cms:downloadRecords:view")
	@GetMapping()
	public String downloadRecords()
	{
	    return prefix + "/downloadRecords";
	}
	
	/**
	 * 查询下载记录列表
	 */
	@RequiresPermissions("cms:downloadRecords:list")
	@PostMapping("/list")
	@ResponseBody
	public TableDataInfo list(DownloadRecords downloadRecords)
	{
		startPage();
        List<DownloadRecords> list = downloadRecordsService.selectDownloadRecordsList(downloadRecords);
		return getDataTable(list);
	}
	
	
	/**
	 * 导出下载记录列表
	 */
	@RequiresPermissions("cms:downloadRecords:export")
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(DownloadRecords downloadRecords)
    {
    	List<DownloadRecords> list = downloadRecordsService.selectDownloadRecordsList(downloadRecords);
        ExcelUtil<DownloadRecords> util = new ExcelUtil<DownloadRecords>(DownloadRecords.class);
        return util.exportExcel(list, "downloadRecords");
    }
	
	/**
	 * 新增下载记录
	 */
	@GetMapping("/add")
	public String add()
	{
	    return prefix + "/add";
	}
	
	/**
	 * 新增保存下载记录
	 */
	@RequiresPermissions("cms:downloadRecords:add")
	@Log(title = "下载记录", businessType = BusinessType.INSERT)
	@PostMapping("/add")
	@ResponseBody
	public AjaxResult addSave(DownloadRecords downloadRecords)
	{		
		return toAjax(downloadRecordsService.insertDownloadRecords(downloadRecords));
	}

	/**
	 * 修改下载记录
	 */
	@GetMapping("/edit/{id}")
	public String edit(@PathVariable("id") String id, ModelMap mmap)
	{
		DownloadRecords downloadRecords = downloadRecordsService.selectDownloadRecordsById(id);
		mmap.put("downloadRecords", downloadRecords);
	    return prefix + "/edit";
	}
	
	/**
	 * 修改保存下载记录
	 */
	@RequiresPermissions("cms:downloadRecords:edit")
	@Log(title = "下载记录", businessType = BusinessType.UPDATE)
	@PostMapping("/edit")
	@ResponseBody
	public AjaxResult editSave(DownloadRecords downloadRecords)
	{		
		return toAjax(downloadRecordsService.updateDownloadRecords(downloadRecords));
	}
	
	/**
	 * 删除下载记录
	 */
	@RequiresPermissions("cms:downloadRecords:remove")
	@Log(title = "下载记录", businessType = BusinessType.DELETE)
	@PostMapping( "/remove")
	@ResponseBody
	public AjaxResult remove(String ids)
	{		
		return toAjax(downloadRecordsService.deleteDownloadRecordsByIds(ids));
	}
	
}
