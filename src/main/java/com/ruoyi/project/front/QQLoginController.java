package com.ruoyi.project.front;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.captcha.generator.RandomGenerator;
import cn.hutool.crypto.SecureUtil;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.qq.connect.QQConnectException;
import com.qq.connect.api.OpenID;
import com.qq.connect.api.qzone.UserInfo;
import com.qq.connect.javabeans.AccessToken;
import com.qq.connect.javabeans.qzone.UserInfoBean;
import com.qq.connect.oauth.Oauth;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.EmailUtil;
import com.ruoyi.common.utils.IdGenUtil;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.redis.RedisUtil;
import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.LogModuleEnum;
import com.ruoyi.project.cms.comment.domain.Comment;
import com.ruoyi.project.cms.comment.service.ICommentService;
import com.ruoyi.project.cms.member.domain.Member;
import com.ruoyi.project.cms.member.service.IMemberService;
import com.ruoyi.project.cms.memberOpenidRef.domain.MemberOpenidRef;
import com.ruoyi.project.cms.memberOpenidRef.service.IMemberOpenidRefService;
import com.ruoyi.project.front.aspectj.annotation.WebCount;
import com.ruoyi.project.front.emums.OpenIdTypeEnums;
import com.ruoyi.project.front.utils.MemberUtils;
import com.ruoyi.project.system.config.service.IConfigService;
import com.ruoyi.project.system.notice.domain.Notice;
import com.ruoyi.project.system.notice.service.INoticeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/f")
public class QQLoginController {

	private String prefix = "front";
	
	private Logger logger = LoggerFactory.getLogger(QQLoginController.class);
	
	@Autowired
	private IMemberOpenidRefService memberOpenidRefService;
	@Autowired
	private IMemberService memberService;
	@Autowired
	private INoticeService noticeService;
	@Autowired
	private ICommentService commentService;
	@Autowired
	private IConfigService configService;
	@Autowired
	RedisUtil redisUtil;
	
	@WebCount
	@RequestMapping("/index.html")
	@Log(logModule = LogModuleEnum.PC_WEB, title = "PC首页")
	public String index(Integer pageNum, Integer pageSize, Notice notice, Model model, HttpServletRequest request) {
		model.addAttribute("notice", notice);
		if (pageNum == null)
			pageNum = 1;
		if (pageSize == null)
			pageSize = 5;
		// 查出所有的项目数据
		notice.setNoticeType("1");//只查系统通知
		PageHelper.startPage(pageNum, pageSize,"create_time desc");
		List<Notice> notices = noticeService.selectNoticeList(notice);
		PageInfo<Notice> page = new PageInfo<Notice>(notices);
		model.addAttribute("page", page);
		model.addAttribute("method", "main_index");
		//
		
		Member currentMember = MemberUtils.currentMember(request);
		if (currentMember!=null) {
			String date = DateUtils.dateTime();
			String redisKey = date+":"+currentMember.getId();
			Object object = redisUtil.get(redisKey);
			if (object!=null) {
				//已经签到了
				model.addAttribute("haveRegit", true);
			}else {
				model.addAttribute("haveRegit", false);
			}
		}else {
			System.out.println("未登录！！");
			model.addAttribute("haveRegit", false);
		}
		
		return prefix + "/index";
	}
	
	@RequestMapping("/notice/index.html")
	@WebCount
	@Log(logModule = LogModuleEnum.PC_WEB, title = "通知首页")
	public String projectSource(Integer pageNum, Integer pageSize, Notice notice, Model model) {
		model.addAttribute("notice", notice);
		if (pageNum == null)
			pageNum = 1;
		if (pageSize == null)
			pageSize = 10;
		// 查出所有的项目数据
		PageHelper.startPage(pageNum, pageSize,"create_time desc");
		List<Notice> notices = noticeService.selectNoticeList(notice);
		PageInfo<Notice> page = new PageInfo<Notice>(notices);
		model.addAttribute("page", page);
		model.addAttribute("method", "notice_index");
		return prefix + "/notice/index";
	}
	
	@GetMapping("/notice/detail/{id}.html")
	@WebCount
	@Log(logModule = LogModuleEnum.PC_WEB, title = "通知详情")
	public String detail(Model model, @PathVariable("id") Long id) {
		Notice selectNoticeById = null;
		List<Comment> selectCommentList = null;
		
		Map<Object, Object> hmget = redisUtil.hmget("notices:"+id);
		if (hmget!=null && hmget.size()>0) {
			selectNoticeById = JSON.parseObject(hmget.get("entity").toString(), Notice.class);
			selectCommentList = JSON.parseArray(hmget.get("commonts").toString(), Comment.class);
		}else {
			//查出文章详情
			selectNoticeById = noticeService.selectNoticeById(id);
			//查出所有审核通过的评论
			Comment queryComment = new Comment();
			queryComment.setAuditType("1");
			queryComment.setTableName("sys_notice");
			queryComment.setTableId(id+"");
			selectCommentList = commentService.selectCommentList(queryComment);
			//将记录缓存2小时
			Map<String, Object> map = new HashMap<String, Object>();
			map.put("entity", JSON.toJSONString(selectNoticeById));
			map.put("commonts", JSON.toJSONString(selectCommentList));
			redisUtil.hmset("notices:"+id, map,60*60*2);
		}
		//缓存浏览量
		Integer lookNums = 0;
		Object hget = redisUtil.hget("lookNum:notice", selectNoticeById.getNoticeId()+"");
		if (hget!=null) {
			lookNums = Integer.parseInt(hget.toString());
		}else {
			lookNums = selectNoticeById.getLookNum();
		}
		redisUtil.hset("lookNum:notice", selectNoticeById.getNoticeId()+"", lookNums+1);
		selectNoticeById.setLookNum(lookNums+1);
		//响应数据到页面显示
		model.addAttribute("notice", selectNoticeById);
		model.addAttribute("commentList", selectCommentList);
		return prefix + "/notice/detail";
	}
	
	
	/**
     * qq登录 带参数发送服务器
     * @param request
     * @param response
     * @throws Exception
     */
	
	@RequestMapping("/qqLogin")
    public void qqLogin(HttpServletRequest request, HttpServletResponse response)throws Exception{
        response.setContentType("text/html;charset=utf-8");
        try {
			//调用QQ授权登录
			String authorizeURL = new Oauth().getAuthorizeURL(request);
			response.sendRedirect(authorizeURL);
        } catch (QQConnectException e) {
            e.printStackTrace();
        }
    }
	
	@RequestMapping("/qqLoginTest")
    public String qqLoginTest(HttpServletRequest request, HttpServletResponse response)throws Exception{
	 
		 Member selectMemberById = memberService.selectMemberById("03A61DB986A14FC1B3AC7B76D6993BCE");
		 request.getSession().setAttribute("member", selectMemberById);
		Object befor_login_url = request.getSession().getAttribute("befor_login_url");
		if (befor_login_url!=null){
			request.getSession().removeAttribute("befor_login_url");
			return "redirect:"+befor_login_url.toString();
		}else{
			return "redirect:/f/index.html";
		}
    }
	 
	
	 /**
     * 回调
     * @param request
     * @param response
     * @throws Exception
     */
    @RequestMapping("/getQQUserInfo")
    public String getQQUserInfo(HttpServletRequest request, HttpServletResponse response)throws Exception{
        response.setContentType("text/html; charset=utf-8");
        PrintWriter out = response.getWriter();
        try {
            AccessToken accessTokenObj = (new Oauth()).getAccessTokenByRequest(request);
            String accessToken   = null,
                    openID        = null;
            long tokenExpireIn = 0L;
            if (accessTokenObj.getAccessToken().equals("")) {
//                我们的网站被CSRF攻击了或者用户取消了授权
//                做一些数据统计工作
                logger.info("授权失败");
            } else {
                accessToken = accessTokenObj.getAccessToken();
                tokenExpireIn = accessTokenObj.getExpireIn();
                request.getSession().setAttribute("demo_access_token", accessToken);
                request.getSession().setAttribute("demo_token_expirein", String.valueOf(tokenExpireIn));
                // 利用获取到的accessToken 去获取当前用的openid -------- start
                OpenID openIDObj =  new OpenID(accessToken);
                openID = openIDObj.getUserOpenID();
                MemberOpenidRef selectMemberOpenidRefByOpenId = memberOpenidRefService.selectMemberOpenidRefByOpenId(openID);
                if (selectMemberOpenidRefByOpenId!=null) {
					//
                	logger.info("已经注册");
                	Member member = memberService.selectMemberById(selectMemberOpenidRefByOpenId.getMemberId());
                	if ("1".equals(member.getStatus())) {
                		member.setLaterLoginTime(new Date());
                    	if (member.getActiveValue()!=null) {
    						member.setActiveValue(member.getActiveValue()+1);
    					}else {
    						member.setActiveValue(1);
    					}
                    	memberService.updateMember(member);
                    	request.getSession().setAttribute("member", member);
					}else {
						
					}
                	
				}else {
					logger.info("未注册！");
					UserInfo qzoneUserInfo = new UserInfo(accessToken, openID);
	                UserInfoBean userInfoBean = qzoneUserInfo.getUserInfo();
	                if (userInfoBean.getRet() == 0) {
	                    Member inserMember = new Member();
						inserMember.setUsername(userInfoBean.getNickname());
						inserMember.setSex(userInfoBean.getGender());
						String avatarURL100 = userInfoBean.getAvatar().getAvatarURL100().replace("http://","https://");
						inserMember.setPicture(avatarURL100);
						inserMember.setSources(0);
						inserMember.setStatus("1");
						inserMember.setRegitTime(new Date());
						inserMember.setGrade("0");
						inserMember.setId(IdGenUtil.snowflakeId());
						inserMember.setLaterLoginTime(new Date());
						inserMember.setActiveValue(1);
						inserMember.setActiveGrade("LV1");
						inserMember.setFreeDowns(0);//设置默认的免费下载次数为0
						memberService.insertMember(inserMember);
						//插入关系表
						MemberOpenidRef insertMemberOpenidRef = new MemberOpenidRef();
						insertMemberOpenidRef.setOpenId(openID);
						insertMemberOpenidRef.setMemberId(inserMember.getId());
						insertMemberOpenidRef.setType(OpenIdTypeEnums.QQ.getType());
						insertMemberOpenidRef.setId(IdGenUtil.snowflakeId());
						memberOpenidRefService.insertMemberOpenidRef(insertMemberOpenidRef);
						//
						request.getSession().setAttribute("member", inserMember);
	                } else {
	                    out.println("很抱歉，我们没能正确获取到您的信息，原因是： " + userInfoBean.getMsg());
	                }
				}
				Object befor_login_url = request.getSession().getAttribute("befor_login_url");
				if (befor_login_url!=null){
					request.getSession().removeAttribute("befor_login_url");
					return "redirect:"+befor_login_url.toString();
				}else{
					return "redirect:/f/index.html";
				}
            }
        } catch (QQConnectException e) {
        }
        
        return "redirect:/f/index.html";
    }
    
    
	@RequestMapping(value = "flogout")
	@Log(logModule = LogModuleEnum.PC_WEB, title = "安全退出")
	public String logout(HttpServletRequest request) {
		request.getSession().removeAttribute("member");
		String referer = request.getHeader("referer");
		return "redirect:"+referer;
	}
    
    /**
	 * qq登录回调地址
	 * @param
	 * @return
	 */
	/*
	 * @RequestMapping(value = "getQQUserInfo") public String getQQUserInfo(Model
	 * model) { return "front/reback"; }
	 */


	/**
	 * 跳转到登录界面
	 * @return
	 */
	@GetMapping(value = "login.html")
	public String loginPage(HttpServletRequest request) {
		//缓存当前页面路径，方便登录成功后回调
		String referer = request.getHeader("referer");
		if (StringUtils.isNotEmpty(referer) && !(referer.contains("login.html") || referer.contains("/regit.html"))){
			request.getSession().setAttribute("befor_login_url",referer);
		}
		return prefix + "/login";
	}

	/**
	 * 跳转到登录界面
	 * @return
	 */
	@GetMapping(value = "regit.html")
	public String regit() {
		return prefix + "/regit";
	}

	@ResponseBody
	@PostMapping(value = "sendCode")
	@Log(logModule = LogModuleEnum.PC_WEB, title = "获取验证码")
	public Map<String,String> sendCode(String email){
		Map<String,String> map = new HashMap<>();
		try {
			String randomCode = IdGenUtil.getRandomCode(4);
			redisUtil.set("REGIT_CODE:"+email,randomCode,60*5);//缓存验证码
			String siteQQEmail = configService.selectConfigByKey("siteQQEmail");
			String siteQQEmailPass = configService.selectConfigByKey("siteQQEmailPass");
			boolean sendResult = new EmailUtil(siteQQEmail,siteQQEmailPass).sendRegitCode(randomCode, email);
			if (sendResult){
				map.put("code","200");
				map.put("msg","验证码发送至邮箱，请在5分钟内完成注册！");
			}else {
				map.put("code","500");
				map.put("msg","邮件发送失败，请确定输入的邮箱是否正确！");
			}
		} catch (Exception e) {
			map.put("code","500");
			map.put("msg","服务异常！请反馈在线客服，谢谢支持！");
		}
		return map;
	}

	@ResponseBody
	@RequestMapping(value = "doRegit")
	public Map<String,String> doRegit(String email,String username,String emailCode,String password){
		Map<String,String> map = new HashMap<>();
		try {
			Object emailCodeCahe = redisUtil.get("REGIT_CODE:" + email);
			if (emailCodeCahe!=null){
				if (emailCode.equals(emailCodeCahe.toString())){
					Member checkMember = memberService.selectMemberByEamil(email);
					if (checkMember!=null){
						map.put("code","500");
						map.put("msg","注册失败，该邮箱已经注册！");
					}else {
						//验证码验证通过
						Member member = new Member();
						member.setId(IdGenUtil.getRandomNumr());
						member.setEmail(email);
						member.setPicture("/front/images/header/header01.jpg");//设置默认头像
						member.setUsername(username);
						member.setPassword(SecureUtil.md5(email+password));
						member.setSources(0);
						member.setRegitTime(new Date());
						member.setStatus("1");
						member.setActiveGrade("L0");
						member.setGrade("0");
						memberService.insertMember(member);
						map.put("code","200");
						map.put("msg","注册成功！");
						redisUtil.del("REGIT_CODE:" + email);
					}
				}
			}else {
				map.put("code","500");
				map.put("msg","验证码无效或已过期，请重新获取验证码！");
			}
		} catch (Exception e) {
			map.put("code","500");
			map.put("msg","服务异常！请反馈在线客服，谢谢支持！");
			logger.error("注册异常：",e);
		}
		return map;
	}

	@ResponseBody
	@PostMapping(value = "login")
	public Map<String,String> login(String email,String code,String password,HttpServletRequest request){

		Map<String,String> map = new HashMap<>();
		Object loginCode = request.getSession().getAttribute("loginCode");
		if (loginCode!=null){
			if (loginCode.toString().equals(code)){
				Member member = memberService.selectMemberByEamil(email);
				if (member!=null){
					String status = member.getStatus();
					if(StringUtils.isNotEmpty(status) && "0".equals(status)){
						//封号了
						map.put("code","500");
						map.put("msg","服务异常！请稍后再试！");
					}else if (member.getPassword().equals(SecureUtil.md5(email+password))){
						member.setLaterLoginTime(new Date());
						Integer activeValue = member.getActiveValue() == null ? 0 : member.getActiveValue();
						member.setActiveValue(activeValue +1);
						memberService.updateMember(member);
						//登录成功
						request.getSession().setAttribute("member", member);
						map.put("code","200");
						map.put("msg","登录成功！");
						Object befor_login_url = request.getSession().getAttribute("befor_login_url");
						if (befor_login_url!=null){
							request.getSession().removeAttribute("befor_login_url");
							map.put("url",befor_login_url.toString());
						}else{
							map.put("url","/f/index.html");
						}
					}else {
						//密码不存在
						map.put("code","500");
						map.put("msg","密码错误！");
					}
				}else {
					//该邮箱未注册
					map.put("code","500");
					map.put("msg","该邮箱未注册！");
				}
			}else {
				//验证码错误
				map.put("code","500");
				map.put("msg","验证码不匹配！");
			}
		}else {
			//验证码失效
			map.put("code","500");
			map.put("msg","验证码已失效！");
		}

		return map;
	}

	@GetMapping(value = "reCode")
	public void reCode(HttpServletRequest request,HttpServletResponse response) throws Exception{
		//刷新验证码
//		LineCaptcha lineCaptcha = CaptchaUtil.createLineCaptcha(100, 30);
		//输出到浏览器
		// 自定义纯数字的验证码（随机4位数字，可重复）
		RandomGenerator randomGenerator = new RandomGenerator("0123456789", 4);
		LineCaptcha lineCaptcha = CaptchaUtil.createLineCaptcha(100, 30);
		lineCaptcha.setGenerator(randomGenerator);
		// 重新生成code
		lineCaptcha.createCode();
		String code = lineCaptcha.getCode();
		request.getSession().setAttribute("loginCode",code);//缓存验证码
		lineCaptcha.write(response.getOutputStream());
	}
}
