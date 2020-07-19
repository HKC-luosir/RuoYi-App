package com.ruoyi.project.cms.memberOpenidRef.controller;

import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.framework.web.page.TableDataInfo;
import com.ruoyi.project.cms.memberOpenidRef.domain.MemberOpenidRef;
import com.ruoyi.project.cms.memberOpenidRef.service.IMemberOpenidRefService;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 第三方授权关系信息操作处理
 * 
 * @author shiling_deng
 * @date 2019-07-30
 */
@Controller
@RequestMapping("/cms/memberOpenidRef")
public class MemberOpenidRefController extends BaseController
{
    private String prefix = "cms/memberOpenidRef";
	
	@Autowired
	private IMemberOpenidRefService memberOpenidRefService;
	
	@RequiresPermissions("cms:memberOpenidRef:view")
	@GetMapping()
	public String memberOpenidRef()
	{
	    return prefix + "/memberOpenidRef";
	}
	
	/**
	 * 查询第三方授权关系列表
	 */
	@RequiresPermissions("cms:memberOpenidRef:list")
	@PostMapping("/list")
	@ResponseBody
	public TableDataInfo list(MemberOpenidRef memberOpenidRef)
	{
		startPage();
        List<MemberOpenidRef> list = memberOpenidRefService.selectMemberOpenidRefList(memberOpenidRef);
		return getDataTable(list);
	}
	
	
	/**
	 * 导出第三方授权关系列表
	 */
	@RequiresPermissions("cms:memberOpenidRef:export")
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(MemberOpenidRef memberOpenidRef)
    {
    	List<MemberOpenidRef> list = memberOpenidRefService.selectMemberOpenidRefList(memberOpenidRef);
        ExcelUtil<MemberOpenidRef> util = new ExcelUtil<MemberOpenidRef>(MemberOpenidRef.class);
        return util.exportExcel(list, "memberOpenidRef");
    }
	
	/**
	 * 新增第三方授权关系
	 */
	@GetMapping("/add")
	public String add()
	{
	    return prefix + "/add";
	}
	
	/**
	 * 新增保存第三方授权关系
	 */
	@RequiresPermissions("cms:memberOpenidRef:add")
	@Log(title = "第三方授权关系", businessType = BusinessType.INSERT)
	@PostMapping("/add")
	@ResponseBody
	public AjaxResult addSave(MemberOpenidRef memberOpenidRef)
	{		
		return toAjax(memberOpenidRefService.insertMemberOpenidRef(memberOpenidRef));
	}

	/**
	 * 修改第三方授权关系
	 */
	@GetMapping("/edit/{id}")
	public String edit(@PathVariable("id") String id, ModelMap mmap)
	{
		MemberOpenidRef memberOpenidRef = memberOpenidRefService.selectMemberOpenidRefById(id);
		mmap.put("memberOpenidRef", memberOpenidRef);
	    return prefix + "/edit";
	}
	
	/**
	 * 修改保存第三方授权关系
	 */
	@RequiresPermissions("cms:memberOpenidRef:edit")
	@Log(title = "第三方授权关系", businessType = BusinessType.UPDATE)
	@PostMapping("/edit")
	@ResponseBody
	public AjaxResult editSave(MemberOpenidRef memberOpenidRef)
	{		
		return toAjax(memberOpenidRefService.updateMemberOpenidRef(memberOpenidRef));
	}
	
	/**
	 * 删除第三方授权关系
	 */
	@RequiresPermissions("cms:memberOpenidRef:remove")
	@Log(title = "第三方授权关系", businessType = BusinessType.DELETE)
	@PostMapping( "/remove")
	@ResponseBody
	public AjaxResult remove(String ids)
	{		
		return toAjax(memberOpenidRefService.deleteMemberOpenidRefByIds(ids));
	}
	
}
