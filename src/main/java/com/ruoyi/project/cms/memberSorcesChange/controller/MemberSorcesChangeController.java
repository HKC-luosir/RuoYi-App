package com.ruoyi.project.cms.memberSorcesChange.controller;

import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.framework.web.page.TableDataInfo;
import com.ruoyi.project.cms.memberSorcesChange.domain.MemberSorcesChange;
import com.ruoyi.project.cms.memberSorcesChange.service.IMemberSorcesChangeService;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 积分变更记录
信息操作处理
 * 
 * @author shiling_deng
 * @date 2019-09-28
 */
@Controller
@RequestMapping("/cms/memberSorcesChange")
public class MemberSorcesChangeController extends BaseController
{
    private String prefix = "cms/memberSorcesChange";
	
	@Autowired
	private IMemberSorcesChangeService memberSorcesChangeService;
	
	@RequiresPermissions("cms:memberSorcesChange:view")
	@GetMapping()
	public String memberSorcesChange()
	{
	    return prefix + "/memberSorcesChange";
	}
	
	/**
	 * 查询积分变更记录
列表
	 */
	@RequiresPermissions("cms:memberSorcesChange:list")
	@PostMapping("/list")
	@ResponseBody
	public TableDataInfo list(MemberSorcesChange memberSorcesChange)
	{
		startPage();
        List<MemberSorcesChange> list = memberSorcesChangeService.selectMemberSorcesChangeList(memberSorcesChange);
		return getDataTable(list);
	}
	
	
	/**
	 * 导出积分变更记录
列表
	 */
	@RequiresPermissions("cms:memberSorcesChange:export")
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(MemberSorcesChange memberSorcesChange)
    {
    	List<MemberSorcesChange> list = memberSorcesChangeService.selectMemberSorcesChangeList(memberSorcesChange);
        ExcelUtil<MemberSorcesChange> util = new ExcelUtil<MemberSorcesChange>(MemberSorcesChange.class);
        return util.exportExcel(list, "memberSorcesChange");
    }
	
	/**
	 * 新增积分变更记录

	 */
	@GetMapping("/add")
	public String add()
	{
	    return prefix + "/add";
	}
	
	/**
	 * 新增保存积分变更记录

	 */
	@RequiresPermissions("cms:memberSorcesChange:add")
	@Log(title = "积分变更记录", businessType = BusinessType.INSERT)
	@PostMapping("/add")
	@ResponseBody
	public AjaxResult addSave(MemberSorcesChange memberSorcesChange)
	{		
		return toAjax(memberSorcesChangeService.insertMemberSorcesChange(memberSorcesChange));
	}

	/**
	 * 修改积分变更记录

	 */
	@GetMapping("/edit/{id}")
	public String edit(@PathVariable("id") String id, ModelMap mmap)
	{
		MemberSorcesChange memberSorcesChange = memberSorcesChangeService.selectMemberSorcesChangeById(id);
		mmap.put("memberSorcesChange", memberSorcesChange);
	    return prefix + "/edit";
	}
	
	/**
	 * 修改保存积分变更记录

	 */
	@RequiresPermissions("cms:memberSorcesChange:edit")
	@Log(title = "积分变更记录", businessType = BusinessType.UPDATE)
	@PostMapping("/edit")
	@ResponseBody
	public AjaxResult editSave(MemberSorcesChange memberSorcesChange)
	{		
		return toAjax(memberSorcesChangeService.updateMemberSorcesChange(memberSorcesChange));
	}
	
	/**
	 * 删除积分变更记录

	 */
	@RequiresPermissions("cms:memberSorcesChange:remove")
	@Log(title = "积分变更记录 ", businessType = BusinessType.DELETE)
	@PostMapping( "/remove")
	@ResponseBody
	public AjaxResult remove(String ids)
	{		
		return toAjax(memberSorcesChangeService.deleteMemberSorcesChangeByIds(ids));
	}
	
}
