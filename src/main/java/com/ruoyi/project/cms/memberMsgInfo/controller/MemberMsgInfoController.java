package com.ruoyi.project.cms.memberMsgInfo.controller;

import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.framework.web.page.TableDataInfo;
import com.ruoyi.project.cms.memberMsgInfo.domain.MemberMsgInfo;
import com.ruoyi.project.cms.memberMsgInfo.service.IMemberMsgInfoService;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户消息信息操作处理
 * 
 * @author shiling_deng
 * @date 2020-04-01
 */
@Controller
@RequestMapping("/cms/memberMsgInfo")
public class MemberMsgInfoController extends BaseController
{
    private String prefix = "cms/memberMsgInfo";
	
	@Autowired
	private IMemberMsgInfoService memberMsgInfoService;
	
	@RequiresPermissions("cms:memberMsgInfo:view")
	@GetMapping()
	public String memberMsgInfo()
	{
	    return prefix + "/memberMsgInfo";
	}
	
	/**
	 * 查询用户消息列表
	 */
	@RequiresPermissions("cms:memberMsgInfo:list")
	@PostMapping("/list")
	@ResponseBody
	public TableDataInfo list(MemberMsgInfo memberMsgInfo)
	{
		startPage();
        List<MemberMsgInfo> list = memberMsgInfoService.selectMemberMsgInfoList(memberMsgInfo);
		return getDataTable(list);
	}
	
	
	/**
	 * 导出用户消息列表
	 */
	@RequiresPermissions("cms:memberMsgInfo:export")
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(MemberMsgInfo memberMsgInfo)
    {
    	List<MemberMsgInfo> list = memberMsgInfoService.selectMemberMsgInfoList(memberMsgInfo);
        ExcelUtil<MemberMsgInfo> util = new ExcelUtil<MemberMsgInfo>(MemberMsgInfo.class);
        return util.exportExcel(list, "memberMsgInfo");
    }
	
	/**
	 * 新增用户消息
	 */
	@GetMapping("/add")
	public String add()
	{
	    return prefix + "/add";
	}
	
	/**
	 * 新增保存用户消息
	 */
	@RequiresPermissions("cms:memberMsgInfo:add")
	@Log(title = "用户消息", businessType = BusinessType.INSERT)
	@PostMapping("/add")
	@ResponseBody
	public AjaxResult addSave(MemberMsgInfo memberMsgInfo)
	{		
		return toAjax(memberMsgInfoService.insertMemberMsgInfo(memberMsgInfo));
	}

	/**
	 * 修改用户消息
	 */
	@GetMapping("/edit/{id}")
	public String edit(@PathVariable("id") Integer id, ModelMap mmap)
	{
		MemberMsgInfo memberMsgInfo = memberMsgInfoService.selectMemberMsgInfoById(id);
		mmap.put("memberMsgInfo", memberMsgInfo);
	    return prefix + "/edit";
	}
	
	/**
	 * 修改保存用户消息
	 */
	@RequiresPermissions("cms:memberMsgInfo:edit")
	@Log(title = "用户消息", businessType = BusinessType.UPDATE)
	@PostMapping("/edit")
	@ResponseBody
	public AjaxResult editSave(MemberMsgInfo memberMsgInfo)
	{		
		return toAjax(memberMsgInfoService.updateMemberMsgInfo(memberMsgInfo));
	}
	
	/**
	 * 删除用户消息
	 */
	@RequiresPermissions("cms:memberMsgInfo:remove")
	@Log(title = "用户消息", businessType = BusinessType.DELETE)
	@PostMapping( "/remove")
	@ResponseBody
	public AjaxResult remove(String ids)
	{		
		return toAjax(memberMsgInfoService.deleteMemberMsgInfoByIds(ids));
	}
	
}
