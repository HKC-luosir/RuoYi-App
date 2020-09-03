package com.ruoyi.project.cms.member.controller;

import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.IdGenUtil;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.framework.web.page.TableDataInfo;
import com.ruoyi.project.cms.member.domain.Member;
import com.ruoyi.project.cms.member.service.IMemberService;
import com.ruoyi.project.cms.memberSorcesChange.domain.MemberSorcesChange;
import com.ruoyi.project.cms.memberSorcesChange.service.IMemberSorcesChangeService;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 会员信息操作处理
 * 
 * @author shiling_deng
 * @date 2019-07-30
 */
@Controller
@RequestMapping("/cms/member")
public class MemberController extends BaseController
{
    private String prefix = "cms/member";
	
	@Autowired
	private IMemberService memberService;
	@Autowired
	private IMemberSorcesChangeService memberSorcesChangeService;
	
	@RequiresPermissions("cms:member:view")
	@GetMapping()
	public String member()
	{
	    return prefix + "/member";
	}
	
	/**
	 * 查询会员列表
	 */
	@RequiresPermissions("cms:member:list")
	@PostMapping("/list")
	@ResponseBody
	public TableDataInfo list(Member member)
	{
		startPage();
        List<Member> list = memberService.selectMemberList(member);
		return getDataTable(list);
	}


	@RequiresPermissions("cms:member:view")
	@GetMapping("/notBind")
	public String memberNotBind()
	{
		return prefix + "/memberNotBind";
	}

	@RequiresPermissions("cms:member:list")
	@PostMapping("/listNotBind")
	@ResponseBody
	public TableDataInfo selectMemberForNotBind(Member member)
	{
		startPage();
		List<Member> list = memberService.selectMemberForNotBind(member);
		return getDataTable(list);
	}
	
	/**
	 * 导出会员列表
	 */
	@RequiresPermissions("cms:member:export")
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(Member member)
    {
    	List<Member> list = memberService.selectMemberList(member);
        ExcelUtil<Member> util = new ExcelUtil<Member>(Member.class);
        return util.exportExcel(list, "member");
    }
	
	/**
	 * 新增会员
	 */
	@GetMapping("/add")
	public String add()
	{
	    return prefix + "/add";
	}
	
	/**
	 * 新增保存会员
	 */
	@RequiresPermissions("cms:member:add")
	@Log(title = "会员", businessType = BusinessType.INSERT)
	@PostMapping("/add")
	@ResponseBody
	public AjaxResult addSave(Member member)
	{		
		return toAjax(memberService.insertMember(member));
	}

	/**
	 * 修改会员
	 */
	@GetMapping("/edit/{id}")
	public String edit(@PathVariable("id") String id, ModelMap mmap)
	{
		Member member = memberService.selectMemberById(id);
		mmap.put("member", member);
	    return prefix + "/edit";
	}
	
	/**
	 * 修改保存会员
	 */
	@RequiresPermissions("cms:member:edit")
	@Log(title = "会员", businessType = BusinessType.UPDATE)
	@PostMapping("/edit")
	@ResponseBody
	public AjaxResult editSave(Member member)
	{		
		Integer sources = member.getSources();
		Member update = memberService.selectMemberById(member.getId());
		if (sources!=null && sources>0) {
			// 下发通知
			MemberSorcesChange memberSorcesChange = new MemberSorcesChange();
			memberSorcesChange.setMemberId(update.getId());
			memberSorcesChange.setOldSources(update.getSources());
			memberSorcesChange.setChangeSources(sources);
			memberSorcesChange.setLaterSources(update.getSources() + sources);
			memberSorcesChange.setChangeTime(new Date());
			memberSorcesChange.setRemark("后台充值"+sources+"积分。");
			memberSorcesChange.setId(IdGenUtil.UUID());
			memberSorcesChangeService.insertMemberSorcesChange(memberSorcesChange);
			//更新积分
			update.setSources(update.getSources()+sources);
		}
		update.setGrade(member.getGrade());
		update.setStatus(member.getStatus());
		update.setFreeDowns(update.getFreeDowns()+member.getFreeDowns());
		if ("1".equals(member.getGrade())) {
			Date arriveTime = update.getArriveTime();
			if (arriveTime != null) {
				update.setArriveTime(DateUtils.addDays(arriveTime, 30));//
			}else {
				update.setArriveTime(DateUtils.addDays(new Date(), 30));//
			}
		}
		return toAjax(memberService.updateMember(update));
	}
	
	/**
	 * 删除会员
	 */
	@RequiresPermissions("cms:member:remove")
	@Log(title = "会员", businessType = BusinessType.DELETE)
	@PostMapping( "/remove")
	@ResponseBody
	public AjaxResult remove(String ids)
	{		
		return toAjax(memberService.deleteMemberByIds(ids));
	}
	
}
