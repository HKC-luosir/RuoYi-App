package com.ruoyi.project.cms.projectSource.controller;

import com.ruoyi.common.utils.IdGenUtil;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.html.HtmlStrUtil;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.framework.web.domain.AjaxResult;
import com.ruoyi.framework.web.page.TableDataInfo;
import com.ruoyi.project.cms.member.domain.Member;
import com.ruoyi.project.cms.member.service.IMemberService;
import com.ruoyi.project.cms.projectSource.domain.ProjectSource;
import com.ruoyi.project.cms.projectSource.service.IProjectSourceService;
import com.ruoyi.project.system.config.service.IConfigService;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 项目源码信息操作处理
 * 
 * @author shiling_deng
 * @date 2019-07-25
 */
@Controller
@RequestMapping("/cms/projectSource")
public class ProjectSourceController extends BaseController
{
    private String prefix = "cms/projectSource";
	
	@Autowired
	private IProjectSourceService projectSourceService;
	@Autowired
	private IMemberService memberService;
	@Autowired
	private IConfigService configService;
	
	@RequiresPermissions("cms:projectSource:view")
	@GetMapping()
	public String projectSource(String auditType, Model model)
	{
		model.addAttribute("auditType",auditType);
	    return prefix + "/projectSource";
	}
	
	/**
	 * 查询项目源码列表
	 */
	@RequiresPermissions("cms:projectSource:list")
	@PostMapping("/list")
	@ResponseBody
	public TableDataInfo list(ProjectSource projectSource)
	{
		startPage();
        List<ProjectSource> list = projectSourceService.selectProjectSourceList(projectSource);
		return getDataTable(list);
	}
	
	
	/**
	 * 导出项目源码列表
	 */
	@RequiresPermissions("cms:projectSource:export")
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(ProjectSource projectSource)
    {
    	List<ProjectSource> list = projectSourceService.selectProjectSourceList(projectSource);
        ExcelUtil<ProjectSource> util = new ExcelUtil<ProjectSource>(ProjectSource.class);
        return util.exportExcel(list, "projectSource");
    }
	
	/**
	 * 新增项目源码
	 */
	@GetMapping("/add")
	public String add()
	{
	    return prefix + "/add";
	}

	/**
	 * 新增保存项目源码
	 */
	@RequiresPermissions("cms:projectSource:add")
	@Log(title = "项目源码", businessType = BusinessType.INSERT)
	@PostMapping("/add")
	@ResponseBody
	public AjaxResult addSave(ProjectSource projectSource)
	{
		this.setDefaultValue(projectSource);
		return toAjax(projectSourceService.insertProjectSource(projectSource));
	}

	@GetMapping("/publish")
	public String publish(Model model)
	{
		ProjectSource projectSource = new ProjectSource();
		projectSource.setLookNum(0);
		projectSource.setDownloads(0);
		projectSource.setMemberId("1");
		projectSource.setIsRecommend("N");
		projectSource.setIsSys("N");
		projectSource.setAuditType("1");
		model.addAttribute("projectSource", projectSource);
		return prefix + "/articlePublish";
	}

	@GetMapping("/publish/{id}")
	public String edit(Model model,@PathVariable("id") String id)
	{
		model.addAttribute("projectSource",projectSourceService.downloadPro(id));
		return prefix + "/articleEdit";
	}

	/**
	 * 新增保存项目源码
	 */
	@RequiresPermissions("cms:projectSource:add")
	@Log(title = "项目源码", businessType = BusinessType.INSERT)
	@PostMapping("/publish")
	@ResponseBody
	public AjaxResult publish(ProjectSource projectSource)
	{
		int i = 0;
		try {
			this.setDefaultValue(projectSource);
			if (StringUtils.isEmpty(projectSource.getId())){
				if ("Y".equals(projectSource.getMemberId())){
					List<Member> members = memberService.selectMemberForNotBind(new Member());
					if (members != null && members.size() >0){
						String memberId = members.get(IdGenUtil.getRandomInt(members.size())).getId();
						projectSource.setMemberId(memberId);
					}
				} else {
					String bindMemberId = configService.selectConfigByKey("bind_memberId");
					projectSource.setMemberId(bindMemberId);
				}
				i = projectSourceService.insertProjectSource(projectSource);
				return success("添加成功！");
			}else {
				i = projectSourceService.updateProjectSource(projectSource);
				return success("更新成功！");
			}

		} catch (Exception e) {
			e.printStackTrace();
			return error("添加失败，带*号为必填项");
		}

	}

	/**
	 * 修改项目源码
	 */
	@GetMapping("/edit/{id}")
	public String edit(@PathVariable("id") String id, ModelMap mmap)
	{
		ProjectSource projectSource = projectSourceService.downloadPro(id);
		mmap.put("projectSource", projectSource);
	    return prefix + "/edit";
	}
	
	/**
	 * 修改保存项目源码
	 */
	@RequiresPermissions("cms:projectSource:edit")
	@Log(title = "项目源码", businessType = BusinessType.UPDATE)
	@PostMapping("/edit")
	@ResponseBody
	public AjaxResult editSave(ProjectSource projectSource)
	{
		this.setDefaultValue(projectSource);
		return toAjax(projectSourceService.updateProjectSource(projectSource));
	}
	
	/**
	 * 删除项目源码
	 */
	@RequiresPermissions("cms:projectSource:remove")
	@Log(title = "项目源码", businessType = BusinessType.DELETE)
	@PostMapping( "/remove")
	@ResponseBody
	public AjaxResult remove(String ids)
	{		
		return toAjax(projectSourceService.deleteProjectSourceByIds(ids));
	}
	
	private String getLogoUrl(String logoUrls,String delUrls) {
		if (delUrls!=null && delUrls !="") {
			String[] logoArr = logoUrls.split("\\|");
			String[] delArr = delUrls.split("\\|");
			List<String> logoList = Arrays.asList(logoArr);
			List<String> delList =  Arrays.asList(delArr);
			String reString = "";
			for (String string : logoList) {
				if (delList.contains(string)) {
					continue;
				}
				if (reString!=null && reString !="") {
					reString += "|";
				} 
				reString +=string;
			}
			return reString;
		}else {
			return logoUrls;
		}
	}


	private void setDefaultValue(ProjectSource projectSource){
		if (StringUtils.isEmpty(projectSource.getMainPic())){
			List<String> imgStr = HtmlStrUtil.getImgStr(projectSource.getFuctionContent());
			if (imgStr.size()>0) {
				projectSource.setMainPic(imgStr.get(0));
			}else {
				projectSource.setMainPic("https://img.democxy.com/upload/image/default.jpg");
			}
		}
		if (StringUtils.isEmpty(projectSource.getProjectContent())) {

			String html2Text = HtmlStrUtil.stripHtml(projectSource.getFuctionContent());
//			String html2Text = HtmlStrUtil.Html2Text(projectSource.getFuctionContent());
			if (html2Text.length()<200) {
				projectSource.setProjectContent(html2Text);
			}else {
				projectSource.setProjectContent(html2Text.substring(0, 200));
			}
		}

		String isBlog = projectSource.getIsBlog();
		if ("Y".equals(isBlog)){
			// 如果是博客 初始化默认值
			projectSource.setIsVipFree("N");
			projectSource.setDownloadIntegral(0);
			projectSource.setIsCheck("N");
			projectSource.setSkyDrivePath("N");
			projectSource.setFileUrl("N");
		}
	}

}
