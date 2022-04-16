package com.ruoyi.project.front;

import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.IdGenUtil;
import com.ruoyi.common.utils.redis.RedisUtil;
import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.LogModuleEnum;
import com.ruoyi.project.cms.collectInfo.domain.CollectInfo;
import com.ruoyi.project.cms.collectInfo.service.ICollectInfoService;
import com.ruoyi.project.cms.comment.domain.Comment;
import com.ruoyi.project.cms.comment.service.ICommentService;
import com.ruoyi.project.cms.member.domain.Member;
import com.ruoyi.project.cms.member.service.IMemberService;
import com.ruoyi.project.cms.memberSorcesChange.domain.MemberSorcesChange;
import com.ruoyi.project.cms.memberSorcesChange.service.IMemberSorcesChangeService;
import com.ruoyi.project.front.base.BaseRsponse;
import com.ruoyi.project.front.utils.MemberUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping("/f/public")
public class PublicController {

	@Autowired
	private ICommentService commentService;
	@Autowired
	private ICollectInfoService collectInfoService;
	@Autowired
	private IMemberService memberService;
	@Autowired
	private IMemberSorcesChangeService memberSorcesChangeService;
	@Autowired
	private RedisUtil redisUtil;
	
	
	@RequestMapping("/saveComment")
	@ResponseBody
	@Log(logModule = LogModuleEnum.PC_WEB, title = "新增评论")
	public BaseRsponse save(@RequestBody String requString,  HttpServletRequest request) {
		BaseRsponse baseRsponse = new BaseRsponse();
		Member currentMember = MemberUtils.currentMember(request);
		if (currentMember!=null) {
			Comment comment = JSON.parseObject(requString, Comment.class);
			try {
				comment.setId(IdGenUtil.UUID());
				comment.setAuditType("0");//待审核
				comment.setCreateDate(new Date());
				comment.setCreateUserId(currentMember.getId());
				comment.setCreateUser(currentMember.getUsername());
				comment.setCreateUserPic(currentMember.getPicture());
				commentService.insertComment(comment);
				baseRsponse.setCode("1");
			} catch (Exception e) {
				e.printStackTrace();
				baseRsponse.setCode("0");
				baseRsponse.setMsg("服务异常");
			}
		}else {
			baseRsponse.setCode("0");
			baseRsponse.setMsg("请先登录");
		}
		
		return baseRsponse;
	}

	@RequestMapping("/getComments")
	@ResponseBody
	@Log(logModule = LogModuleEnum.PC_WEB, title = "获取评论")
	public BaseRsponse getComments(Comment comment,Integer pageNum, Integer pageSize){
		BaseRsponse baseRsponse = new BaseRsponse();
		comment.setAuditType("1");
		PageHelper.startPage(pageNum, pageSize,"create_date desc");
		List<Comment> comments = commentService.selectCommentList(comment);
		PageInfo<Comment> page = new PageInfo<Comment>(comments);
		baseRsponse.getDataMap().put("page",page);
		baseRsponse.setCode("1");
		return baseRsponse;
	}

	/**
	 * 保存搜藏信息
	 * @param requString
	 * @param request
	 * @return
	 */
	@RequestMapping("/saveCollect")
	@ResponseBody
	@Log(logModule = LogModuleEnum.PC_WEB, title = "收藏文章")
	public BaseRsponse saveCollect(@RequestBody String requString,  HttpServletRequest request) {
		BaseRsponse baseRsponse = new BaseRsponse();
		Member currentMember = MemberUtils.currentMember(request);
		if (currentMember!=null) {
			CollectInfo collectInfo = JSON.parseObject(requString, CollectInfo.class);
			try {
				collectInfo.setMemberId(currentMember.getId());
				collectInfo.setType("0");
				List<CollectInfo> selectCollectInfoList = collectInfoService.selectCollectInfoList(collectInfo);
				if (selectCollectInfoList!=null && selectCollectInfoList.size()>0) {
					//已经搜藏过
					baseRsponse.setCode("0");
					baseRsponse.setMsg("您已经搜藏过啦！");
				}else {
					collectInfo.setId(IdGenUtil.UUID());
					collectInfo.setCollectTime(new Date());
					collectInfo.setType("0");
					collectInfoService.insertCollectInfo(collectInfo);
					baseRsponse.setCode("1");
				}
			} catch (Exception e) {
				e.printStackTrace();
				baseRsponse.setCode("0");
				baseRsponse.setMsg("服务异常");
			}
		}else {
			baseRsponse.setCode("0");
			baseRsponse.setMsg("请先登录");
		}
		
		return baseRsponse;
	}
	
	/**
	 * 签到
	 * @param request
	 * @return
	 */
	@RequestMapping("/regitLogin")
	@ResponseBody
	@Log(logModule = LogModuleEnum.PC_WEB, title = "每日签到")
	public BaseRsponse regitLogin(HttpServletRequest request) {
		BaseRsponse baseRsponse = new BaseRsponse();
		Member currentMember = MemberUtils.currentMember(request);
		if (currentMember!=null) {
			String date = DateUtils.dateTime();
			String redisKey = date+":"+currentMember.getId();
			Object object = redisUtil.get(redisKey);
			if (object!=null) {
				baseRsponse.setCode("0");
				baseRsponse.setMsg("今日已经签到，不可贪心哦！！！");
			}else {
				redisUtil.set(redisKey, 1, 60*60*24);//一天时间
				// 下发通知
				MemberSorcesChange memberSorcesChange = new MemberSorcesChange();
				memberSorcesChange.setMemberId(currentMember.getId());
				memberSorcesChange.setOldSources(currentMember.getSources());
				memberSorcesChange.setChangeSources(5);
				memberSorcesChange.setLaterSources(currentMember.getSources() + 5);
				memberSorcesChange.setChangeTime(new Date());
				memberSorcesChange.setRemark("签到积分奖励。");
				memberSorcesChange.setId(IdGenUtil.UUID());
				memberSorcesChangeService.insertMemberSorcesChange(memberSorcesChange);
				//添加签到积分奖励
				currentMember.setSources(currentMember.getSources()+5);
				memberService.updateMember(currentMember);
				//更新缓存
				request.getSession().setAttribute("member",currentMember);
				baseRsponse.setCode("1");
			}
		}else {
			baseRsponse.setCode("0");
			baseRsponse.setMsg("请先登录");
		}
		
		return baseRsponse;
	}
}
