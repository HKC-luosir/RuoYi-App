package com.ruoyi.project.front;

import cn.hutool.crypto.SecureUtil;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.exception.AppAuthException;
import com.ruoyi.common.utils.*;
import com.ruoyi.common.utils.email.EmailConfig;
import com.ruoyi.common.utils.redis.RedisUtil;
import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.LogModuleEnum;
import com.ruoyi.project.cms.collectInfo.domain.CollectInfo;
import com.ruoyi.project.cms.collectInfo.service.ICollectInfoService;
import com.ruoyi.project.cms.downloadRecords.domain.DownloadRecords;
import com.ruoyi.project.cms.downloadRecords.service.IDownloadRecordsService;
import com.ruoyi.project.cms.member.domain.Member;
import com.ruoyi.project.cms.member.service.IMemberService;
import com.ruoyi.project.cms.memberMsgInfo.domain.MemberMsgInfo;
import com.ruoyi.project.cms.memberMsgInfo.service.IMemberMsgInfoService;
import com.ruoyi.project.cms.memberSorcesChange.domain.MemberSorcesChange;
import com.ruoyi.project.cms.memberSorcesChange.service.IMemberSorcesChangeService;
import com.ruoyi.project.cms.projectSource.domain.ProjectSource;
import com.ruoyi.project.cms.projectSource.service.IProjectSourceService;
import com.ruoyi.project.cms.resources.domain.FileResources;
import com.ruoyi.project.cms.resources.service.IFileResourcesService;
import com.ruoyi.project.front.api.controller.AuthAppController;
import com.ruoyi.project.front.utils.MemberUtils;
import com.ruoyi.project.system.config.service.IConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.*;

/**
 * 前端源码控制类
 * 
 * @author Administrator
 *
 */
@Controller
@RequestMapping("/f/user")
public class UserInfoController {
	Logger logger = LoggerFactory.getLogger(UserInfoController.class);

	private String prefix = "front/user";

	@Autowired
	private IMemberService memberService;
	@Autowired
	private ICollectInfoService collectInfoService;

	@Autowired
	private IDownloadRecordsService downloadRecordsService;
	@Autowired
	private IMemberSorcesChangeService memberSorcesChangeService;
	@Autowired
	private IProjectSourceService projectSourceService;
	@Autowired
	private IMemberMsgInfoService memberMsgInfoService;
	@Autowired
	private IFileResourcesService fileResourcesService;

	@Autowired
	private IConfigService configService;
	@Autowired
	private RedisUtil redisUtil;

	@GetMapping()
	@Log(logModule = LogModuleEnum.PC_WEB, title = "个人中心")
	public String projectSource(Model model) {
		model.addAttribute("user_method", "user_info");
		Member member = memberService.selectMemberById(MemberUtils.currentMember().getId());
		model.addAttribute("member", member);
		return prefix + "/userInfo";
	}

	/**
	 * 更新基本信息
	 * 
	 * @param reqString
	 * @return
	 */
	@RequestMapping("/updateUserInfo")
	@ResponseBody
	@Log(logModule = LogModuleEnum.PC_WEB, title = "更新基本信息")
	public Map<String, Object> index(@RequestBody String reqString, HttpServletRequest request) {
		Map<String, Object> map = new HashMap<String, Object>();
		try {
			Member member = JSON.parseObject(reqString, Member.class);
			memberService.updateMember(member);
			Member selectMemberById = memberService.selectMemberById(member.getId());
			request.getSession().setAttribute("member", selectMemberById);
			map.put("code", 1);
		} catch (Exception e) {
			e.printStackTrace();
			map.put("code", 500);
			map.put("msg", "服务异常");
		}
		return map;
	}

	//bindCPU
	@RequestMapping("/bindCPU")
	@ResponseBody
	@Log(logModule = LogModuleEnum.PC_WEB, title = "绑定CPU")
	public Map<String, Object> bindCPU(String cpuNo, HttpServletRequest request) {
		Map<String, Object> map = new HashMap<String, Object>();
		try {
			Member member = MemberUtils.currentMember(request);
			if (member != null && !"Y".equals(member.getIsBindCpu())){
				if (StringUtils.isNotEmpty(cpuNo) && cpuNo.length() == 32){
					String accept = CpuUtils.uEncrypt(cpuNo);
					member.setIsBindCpu("Y");
					member.setCpuNo(cpuNo);
					member.setAccept(accept);
					memberService.bindCpu(member);
					map.put("code", 200);
					map.put("msg", accept);
					request.getSession().setAttribute("member",member);
				}else {
					map.put("code", 202);
					map.put("msg", "请正确输入您的机器码！");
				}
			}else {
				map.put("code", 403);
				map.put("msg", "绑定失败！原因：未登录或者已绑定过机器！");
			}
		} catch (Exception e) {
			map.put("code", 500);
			map.put("msg", "服务异常");
		}

		return map;
	}
	/**
	 * 我的下载
	 * 
	 * @param model
	 * @param request
	 * @return
	 */

	@RequestMapping("/myDownLoads")
	@Log(logModule = LogModuleEnum.PC_WEB, title = "我的下载")
	public String myDownLoads(Model model, Integer pageNum, Integer pageSize, DownloadRecords downloadRecords, HttpServletRequest request) {
		model.addAttribute("user_method", "user_down");
		Member currentMember = MemberUtils.currentMember(request);
		downloadRecords.setMemberId(currentMember.getId());
		pageNum = (pageNum!=null?pageNum:1);
		pageSize = (pageSize!=null?pageSize:10);
		PageHelper.startPage(pageNum, pageSize,"down_time desc");
		List<DownloadRecords> selectDownloadRecordsList = downloadRecordsService
				.selectDownloadRecordsList(downloadRecords);
		PageInfo<DownloadRecords> page = new PageInfo<DownloadRecords>(selectDownloadRecordsList);
		model.addAttribute("page", page);
		return prefix + "/myDownLoads";
	}
	
	/**
	 * 用户充值
	 * @param model
	 * @return
	 */
	@GetMapping("/userPay")
	@Log(logModule = LogModuleEnum.PC_WEB, title = "充值页面")
	public String userPay(Model model) {
		model.addAttribute("user_method", "user_pay");
		model.addAttribute("method","user_pay");
		return prefix + "/userPay";
	}
	
	/**
	 * 我的搜藏信息--分页查询
	 * @param model
	 * @param pageNum
	 * @param pageSize
	 * @param collectInfo
	 * @param request
	 * @return
	 */
	@RequestMapping("/myCollect/{type}")
	@Log(logModule = LogModuleEnum.PC_WEB, title = "我的收藏")
	public String myCollect(@PathVariable("type") String type, Model model, Integer pageNum, Integer pageSize, CollectInfo collectInfo, HttpServletRequest request) {
		model.addAttribute("user_method", "my_collect" + type);
		Member currentMember = MemberUtils.currentMember(request);
		collectInfo.setType(type);
		collectInfo.setMemberId(currentMember.getId());
		pageNum = (pageNum!=null?pageNum:1);
		pageSize = (pageSize!=null?pageSize:10);
		PageHelper.startPage(pageNum, pageSize,"collect_time desc");
		List<CollectInfo> selectCollectInfoList = collectInfoService.selectCollectInfoList(collectInfo);
		PageInfo<CollectInfo> page = new PageInfo<CollectInfo>(selectCollectInfoList);
		model.addAttribute("page", page);
		model.addAttribute("type", type);
		return prefix + "/myCollects";
	}

    @RequestMapping("/sourceRecord")
	@Log(logModule = LogModuleEnum.PC_WEB, title = "积分记录")
	public String sourceRecord(Model model, Integer pageNum, Integer pageSize, MemberSorcesChange memberSorcesChange, HttpServletRequest request) {
        model.addAttribute("user_method", "source_record");
        Member currentMember = MemberUtils.currentMember(request);
        memberSorcesChange.setMemberId(currentMember.getId());
        pageNum = (pageNum!=null?pageNum:1);
        pageSize = (pageSize!=null?pageSize:5);
        PageHelper.startPage(pageNum, pageSize,"change_time desc");
        List<MemberSorcesChange> memberSorcesChanges = memberSorcesChangeService.selectMemberSorcesChangeList(memberSorcesChange);
        PageInfo<MemberSorcesChange> page = new PageInfo<MemberSorcesChange>(memberSorcesChanges);
        model.addAttribute("page", page);
        return prefix + "/sourceRecord";
    }


	/**
	 * 邮箱绑定
	 * @param email 绑定的邮箱
	 * @param request 请求
	 * @return
	 */
	@RequestMapping("/sendCode")
	@ResponseBody
	@Log(logModule = LogModuleEnum.PC_WEB, title = "邮箱绑定-发送验证码")
	public Map<String, Object> sendCode(String email, HttpServletRequest request) {
		Map<String, Object> map = new HashMap<String, Object>();
		try {
			//生成4位随机验证码
			String randomCode = IdGenUtil.getRandomCode(4);
			// 缓存验证码到session中
			request.getSession().setAttribute("sessionCode", randomCode);
			String siteQQEmail = configService.selectConfigByKey("siteQQEmail");
			String siteQQEmailPass = configService.selectConfigByKey("siteQQEmailPass");
			//发送验证码到绑定的邮箱
			boolean type = new EmailUtil(siteQQEmail,siteQQEmailPass).sendEmail("DEMO程序园邮箱绑定操作", "您正在进行DEMO程序园邮箱绑定操作，验证码为："+randomCode+";如不是本人操作，忽略本邮件即可。", email);
			if (type){
				map.put("code", 1);
				map.put("msg", "验证码发送成功，请注意查收。");
			}else{
				map.put("code", 500);
				map.put("msg", "发送邮件失败，请确保输入的是合法且可用的邮箱地址。");
			}
		} catch (Exception e) {
			logger.error("服务异常：发送邮件失败，请确保输入的是合法且可用的邮箱地址");
			map.put("code", 500);
			map.put("msg", "发送邮件失败，请确保输入的是合法且可用的邮箱地址。");
		}
		return map;
	}

	/**
	 * 验证验证码
	 * @param code
	 * @param email
	 * @param request
	 * @return
	 */
	@RequestMapping("/checkCode")
	@ResponseBody
	public Map<String, Object> checkCode(String code,String email, String password, HttpServletRequest request) {
		Map<String, Object> map = new HashMap<String, Object>();
		try {
			Member currentMember = MemberUtils.currentMember(request);
			HttpSession session = request.getSession();
			Object sessionCode = session.getAttribute("sessionCode");
			if (Objects.nonNull(sessionCode) && code.equals(sessionCode.toString())){
				// 移除sessionCode
				session.removeAttribute("sessionCode");
				currentMember.setEmail(email);
				// 只有第一次绑定的时候赠送积分
				if (StringUtils.isEmpty(currentMember.getActCode())) {
					currentMember.setActCode("isBind");
					currentMember.setSources(currentMember.getSources()+20);//更新积分
					//保存积分变更记录
					MemberSorcesChange memberSorcesChange = new MemberSorcesChange();
					memberSorcesChange.setMemberId(currentMember.getId());
					memberSorcesChange.setOldSources(currentMember.getSources()-20);
					memberSorcesChange.setChangeSources(20);
					memberSorcesChange.setLaterSources(currentMember.getSources());
					memberSorcesChange.setChangeTime(new Date());
					memberSorcesChange.setRemark("绑定邮箱赠送积分。");
					memberSorcesChange.setId(IdGenUtil.UUID());
					memberSorcesChangeService.insertMemberSorcesChange(memberSorcesChange);
				}
				// 设置登录密码
				currentMember.setPassword(SecureUtil.md5(email+password));
				memberService.updateMember(currentMember);
				session.setAttribute("member", currentMember);
				map.put("code", 1);
			}else {
				map.put("code", 500);
				map.put("msg", "验证码不匹配");
			}

		} catch (Exception e) {
			e.printStackTrace();
			map.put("code", 500);
			map.put("msg", "服务异常");
		}
		return map;
	}


	/**
	 * 发布源码界面
	 * @param model
	 * @return
	 */
	@GetMapping("/publishCode")
	public String publishCode(Model model) {
		String content = "<h2 style='font-weight: 400; margin: 30px 0px 15px; padding: 0px; -webkit-tap-highlight-color: rgba(0, 0, 0, 0); color: rgb(51, 51, 51); white-space: normal; font-size: 1.3em; max-width: 100%; font-family: Optima-Regular, Optima, PingFangSC-light, PingFangTC-light, &quot;PingFang SC&quot;, Cambria, Cochin, Georgia, Times, &quot;Times New Roman&quot;, serif; background-color: rgb(255, 255, 255); border-bottom: 2px solid rgb(239, 112, 96); box-sizing: border-box !important; overflow-wrap: break-word !important;'>     <span style='margin: 0px 3px 0px 0px; padding: 3px 10px 1px; max-width: 100%; display: inline-block; background: rgb(239, 112, 96); color: rgb(255, 255, 255); border-top-right-radius: 3px; border-top-left-radius: 3px; box-sizing: border-box !important; overflow-wrap: break-word !important;'>项目简介</span><span style='margin: 0px; padding: 0px; max-width: 100%; display: inline-block; vertical-align: bottom; border-bottom: 36px solid rgb(239, 235, 233); border-right: 20px solid transparent; box-sizing: border-box !important; overflow-wrap: break-word !important;'></span> </h2> <p style='margin-top: 0px; margin-bottom: 0px; padding: 8px 0px; -webkit-tap-highlight-color: rgba(0, 0, 0, 0); color: rgb(51, 51, 51); white-space: normal; max-width: 100%; clear: both; min-height: 1em; font-family: Optima-Regular, Optima, PingFangSC-light, PingFangTC-light, &quot;PingFang SC&quot;, Cambria, Cochin, Georgia, Times, &quot;Times New Roman&quot;, serif; background-color: rgb(255, 255, 255); line-height: 26px; box-sizing: border-box !important; overflow-wrap: break-word !important;'>     <br/> </p> <h2 style='white-space: normal; font-weight: 400; margin: 30px 0px 15px; padding: 0px; -webkit-tap-highlight-color: rgba(0, 0, 0, 0); color: rgb(51, 51, 51); font-size: 1.3em; max-width: 100%; font-family: Optima-Regular, Optima, PingFangSC-light, PingFangTC-light, &quot;PingFang SC&quot;, Cambria, Cochin, Georgia, Times, &quot;Times New Roman&quot;, serif; background-color: rgb(255, 255, 255); border-bottom: 2px solid rgb(239, 112, 96); box-sizing: border-box !important; overflow-wrap: break-word !important;'>     <span style='margin: 0px 3px 0px 0px; padding: 3px 10px 1px; max-width: 100%; display: inline-block; background: rgb(239, 112, 96); color: rgb(255, 255, 255); border-top-right-radius: 3px; border-top-left-radius: 3px; box-sizing: border-box !important; overflow-wrap: break-word !important;'>项目技术</span><span style='margin: 0px; padding: 0px; max-width: 100%; display: inline-block; vertical-align: bottom; border-bottom: 36px solid rgb(239, 235, 233); border-right: 20px solid transparent; box-sizing: border-box !important; overflow-wrap: break-word !important;'></span> </h2> <p style='margin-top: 0px; margin-bottom: 0px; white-space: normal; padding: 8px 0px; -webkit-tap-highlight-color: rgba(0, 0, 0, 0); color: rgb(51, 51, 51); max-width: 100%; clear: both; min-height: 1em; font-family: Optima-Regular, Optima, PingFangSC-light, PingFangTC-light, &quot;PingFang SC&quot;, Cambria, Cochin, Georgia, Times, &quot;Times New Roman&quot;, serif; background-color: rgb(255, 255, 255); line-height: 26px; box-sizing: border-box !important; overflow-wrap: break-word !important;'></p> <h2 style='white-space: normal; font-weight: 400; margin: 30px 0px 15px; padding: 0px; -webkit-tap-highlight-color: rgba(0, 0, 0, 0); color: rgb(51, 51, 51); font-size: 1.3em; max-width: 100%; font-family: Optima-Regular, Optima, PingFangSC-light, PingFangTC-light, &quot;PingFang SC&quot;, Cambria, Cochin, Georgia, Times, &quot;Times New Roman&quot;, serif; background-color: rgb(255, 255, 255); border-bottom: 2px solid rgb(239, 112, 96); box-sizing: border-box !important; overflow-wrap: break-word !important;'>     <span style='margin: 0px 3px 0px 0px; padding: 3px 10px 1px; max-width: 100%; display: inline-block; background: rgb(239, 112, 96); color: rgb(255, 255, 255); border-top-right-radius: 3px; border-top-left-radius: 3px; box-sizing: border-box !important; overflow-wrap: break-word !important;'>运行环境</span><span style='margin: 0px; padding: 0px; max-width: 100%; display: inline-block; vertical-align: bottom; border-bottom: 36px solid rgb(239, 235, 233); border-right: 20px solid transparent; box-sizing: border-box !important; overflow-wrap: break-word !important;'></span> </h2> <p style='margin-top: 0px; margin-bottom: 0px; white-space: normal; padding: 8px 0px; -webkit-tap-highlight-color: rgba(0, 0, 0, 0); color: rgb(51, 51, 51); max-width: 100%; clear: both; min-height: 1em; font-family: Optima-Regular, Optima, PingFangSC-light, PingFangTC-light, &quot;PingFang SC&quot;, Cambria, Cochin, Georgia, Times, &quot;Times New Roman&quot;, serif; background-color: rgb(255, 255, 255); line-height: 26px; box-sizing: border-box !important; overflow-wrap: break-word !important;'>     <br/> </p> <h2 style='white-space: normal; font-weight: 400; margin: 30px 0px 15px; padding: 0px; -webkit-tap-highlight-color: rgba(0, 0, 0, 0); color: rgb(51, 51, 51); font-size: 1.3em; max-width: 100%; font-family: Optima-Regular, Optima, PingFangSC-light, PingFangTC-light, &quot;PingFang SC&quot;, Cambria, Cochin, Georgia, Times, &quot;Times New Roman&quot;, serif; background-color: rgb(255, 255, 255); border-bottom: 2px solid rgb(239, 112, 96); box-sizing: border-box !important; overflow-wrap: break-word !important;'>     <span style='margin: 0px 3px 0px 0px; padding: 3px 10px 1px; max-width: 100%; display: inline-block; background: rgb(239, 112, 96); color: rgb(255, 255, 255); border-top-right-radius: 3px; border-top-left-radius: 3px; box-sizing: border-box !important; overflow-wrap: break-word !important;'>运行截图</span><span style='margin: 0px; padding: 0px; max-width: 100%; display: inline-block; vertical-align: bottom; border-bottom: 36px solid rgb(239, 235, 233); border-right: 20px solid transparent; box-sizing: border-box !important; overflow-wrap: break-word !important;'></span> </h2> <p style='margin-top: 0px; margin-bottom: 0px; white-space: normal; padding: 8px 0px; -webkit-tap-highlight-color: rgba(0, 0, 0, 0); color: rgb(51, 51, 51); max-width: 100%; clear: both; min-height: 1em; font-family: Optima-Regular, Optima, PingFangSC-light, PingFangTC-light, &quot;PingFang SC&quot;, Cambria, Cochin, Georgia, Times, &quot;Times New Roman&quot;, serif; background-color: rgb(255, 255, 255); line-height: 26px; box-sizing: border-box !important; overflow-wrap: break-word !important;'>     <br/> </p> <p>     <br/> </p>";
		model.addAttribute("initContent",content);
		model.addAttribute("user_method", "publishCode");
		return prefix + "/publishCode";
	}

	/**
	 *
	 * 提交源码
	 *
	 * @param projectSource
	 * @param request
	 * @return
	 */
	@RequestMapping("/saveCode")
	@ResponseBody
	@Log(logModule = LogModuleEnum.PC_WEB, title = "提交源码")
	public Map<String, Object> saveCode(@RequestBody ProjectSource projectSource, HttpServletRequest request) {
		Map<String, Object> map = new HashMap<String, Object>();
		String key = projectSource.getTitle() + projectSource.getProjectType() + projectSource.getSkyDrivePath() + projectSource.getProjectContent();
		String redisKey = SecureUtil.md5(key);//幂等性处理
		Object o = redisUtil.get(redisKey);
		if (o!=null){
			//重复提交了
			map.put("code","500");
			map.put("msg", "请勿重复提交");
		}else {
			redisUtil.set(redisKey,redisKey,10); //缓存10秒
			try {
				//设置默认的参数
				projectSource.setMainPic("http://img.democxy.com/upload/image/default.jpg");//设置默认的主图
				projectSource.setLookNum(0);//初始化浏览量
				projectSource.setDownloadIntegral(50);//设置下载积分
				projectSource.setDownloads(0);//设置下载次数
				projectSource.setCreateDate(new Date());//设置发布时间
				projectSource.setIsCheck("N");//是否验证  没有
				projectSource.setIsRecommend("N");//是否推荐
				projectSource.setAuditType("0");//待审核
				projectSource.setIsSys("N");//是否系统发布 否
				//保存发布人
				//保存信息
				projectSourceService.insertProjectSource(projectSource);
				map.put("code","1");
				map.put("msg", "后台已成功接收到您的提交审核，审核通过后即可获取一次下载机会。");
				//发送邮件
				String siteQQEmail = configService.selectConfigByKey("siteQQEmail");
				String siteQQEmailPass = configService.selectConfigByKey("siteQQEmailPass");
				String content = String.format(EmailConfig.AUDIT_CONTENT_MODEL, projectSource.getTitle(), projectSource.getProjectLable(),
						projectSource.getSkyDrivePath(), projectSource.getProjectContent());
				String siteReceiveEmail = StringUtils.isEmpty(configService.selectConfigByKey("siteReceiveEmail")) ? siteQQEmail : configService.selectConfigByKey("siteReceiveEmail");
				new EmailUtil(siteQQEmail,siteQQEmailPass).sendEmail("代码审核通知",content, siteReceiveEmail);
			} catch (Exception e) {
				e.printStackTrace();
				map.put("code","500");
				map.put("msg", "服务异常");
			}
		}


		return map;

	}


	@GetMapping("/mianze")
	@Log(logModule = LogModuleEnum.PC_WEB, title = "免责声明")
	public String mianze(Model model) {
		model.addAttribute("user_method", "mian_ze");
		return prefix + "/mianze";
	}


	/**
	 * 我的消息
	 * @param model
	 * @return
	 */
	@RequestMapping("/myMsgs")
	@Log(logModule = LogModuleEnum.PC_WEB, title = "我的消息")
	public String myMsgs(Model model,HttpServletRequest request,Integer pageNum,Integer pageSize) {
		MemberMsgInfo memberMsgInfo = new MemberMsgInfo();
		Member currentMember = MemberUtils.currentMember(request);
		memberMsgInfo.setReceiveUser(currentMember.getId());
		pageNum = (pageNum!=null?pageNum:1);
		pageSize = (pageSize!=null?pageSize:6);
		PageHelper.startPage(pageNum, pageSize,"send_time desc");
		List<MemberMsgInfo> memberMsgInfoList = memberMsgInfoService
				.selectMemberMsgInfoList(memberMsgInfo);
		PageInfo<MemberMsgInfo> page = new PageInfo<MemberMsgInfo>(memberMsgInfoList);
		model.addAttribute("page", page);
		model.addAttribute("user_method", "myMsgs");

		//更新消息为已读
		memberMsgInfoService.updateMemberMsgInfoByReceiveUser(memberMsgInfo);
		return prefix + "/myMsgs";
	}

	@GetMapping("/delMsgs")
	@Log(logModule = LogModuleEnum.PC_WEB, title = "删除我的消息")
	public String delMsgs(Model model, HttpServletRequest request, MemberMsgInfo memberMsgInfo) {

		Member currentMember = MemberUtils.currentMember(request);
		if (currentMember!=null){
			memberMsgInfo.setReceiveUser(currentMember.getId());
			memberMsgInfoService.deleteMemberMsgInfoByMember(memberMsgInfo);
			model.addAttribute("msg","删除成功");
		}else{
			model.addAttribute("msg","删除失败");
		}

		return "redirect:/f/user/myMsgs";
	}

	@GetMapping("/download/{id}")
	@ResponseBody
	@Log(logModule = LogModuleEnum.PC_WEB, title = "下载资源")
	public void edit(@PathVariable("id") String id)
	{
		String key = "DOWNLOAD:" + id;
		Object o = redisUtil.get(key);
		if (Objects.isNull(o)) {
			throw new AppAuthException(500, "链接失效！");
		}
		redisUtil.del(key);
		FileResources fileResources = fileResourcesService.selectFileResourcesById(o.toString());
		AliyunOssUtil.download(fileResources.getFilePath(), fileResources.getOriginalName());
	}

	@GetMapping("/check/{id}")
	@ResponseBody
	public boolean checkId(@PathVariable("id") String id)
	{
		String key = "DOWNLOAD:" + id;
		Object o = redisUtil.get(key);
		if (o != null) {
			return true;
		}
		return false;
	}

}
