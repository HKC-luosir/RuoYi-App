package com.ruoyi.project.front;

import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.IdGenUtil;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.redis.RedisUtil;
import com.ruoyi.project.cms.comment.domain.Comment;
import com.ruoyi.project.cms.comment.service.ICommentService;
import com.ruoyi.project.cms.downloadRecords.domain.DownloadRecords;
import com.ruoyi.project.cms.downloadRecords.service.IDownloadRecordsService;
import com.ruoyi.project.cms.lucene.ArticleIndex;
import com.ruoyi.project.cms.member.domain.Member;
import com.ruoyi.project.cms.member.service.IMemberService;
import com.ruoyi.project.cms.memberSorcesChange.domain.MemberSorcesChange;
import com.ruoyi.project.cms.memberSorcesChange.service.IMemberSorcesChangeService;
import com.ruoyi.project.cms.projectSource.domain.ProjectSource;
import com.ruoyi.project.cms.projectSource.domain.ProjectType;
import com.ruoyi.project.cms.projectSource.service.IProjectSourceService;
import com.ruoyi.project.cms.projectSource.service.IProjectTypeService;
import com.ruoyi.project.front.aspectj.annotation.WebCount;
import com.ruoyi.project.front.utils.MemberUtils;
import com.ruoyi.project.front.utils.Patterns;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.regex.Matcher;

/**
 * 前端源码控制类
 *
 * @author Administrator
 */
@Controller
@RequestMapping("/f/projects")
public class FrontController {

    private String prefix = "front/project";

    @Autowired
    private IProjectSourceService projectSourceService;

    @Autowired
    private IDownloadRecordsService downloadRecordsService;

    @Autowired
    private IMemberService memberService;
    @Autowired
    private ICommentService commentService;
    @Autowired
    private IMemberSorcesChangeService memberSorcesChangeService;
    @Autowired
    private IProjectTypeService projectTypeService;

    @Autowired
    RedisUtil redisUtil;
    @Autowired
    ArticleIndex articleIndex;

    /**
     * 跳转到项目主页
     *
     * @param model
     * @return
     */
    @WebCount
    @RequestMapping("/index.html")
    public String index(Integer pageNum, ProjectSource poProjectSource, Integer pageSize, Model model) {
        model.addAttribute("method","pro_"+poProjectSource.getProjectType());
        poProjectSource.setAuditType("1");
        ProjectType projectType = projectTypeService.selectProjectTypeById(Long.parseLong(poProjectSource.getProjectType() + ""));
		Long parentId = projectType.getParentId();
		if (parentId == 0){
			parentId = poProjectSource.getProjectType();
		}
		model.addAttribute("parentId", parentId);
        model.addAttribute("poProjectSource", poProjectSource);
        if (pageNum == null)
            pageNum = 1;
        if (pageSize == null)
            pageSize = 8;
        // 查出所有的项目数据
        PageHelper.startPage(pageNum, pageSize,"create_date desc");
        List<ProjectSource> projectSourceList = projectSourceService.selectProjectSourceList(poProjectSource);
        PageInfo<ProjectSource> page = new PageInfo<ProjectSource>(projectSourceList);
        model.addAttribute("page", page);
		String showModel = projectType.getShowModel();
		return prefix + "/"+showModel;
    }

    /**
     * 项目详情
     *
     * @param model
     * @param id
     * @return
     */
    @WebCount
    @GetMapping("/detail/{id}.html")
    public String detail(Model model, @PathVariable("id") String id) {
        ProjectSource projectSource = null;
        List<Comment> selectCommentList = null;
        //先判断缓存有没有数据
		Map<Object, Object> hmget = redisUtil.hmget("projects:"+id);
        if (hmget != null && hmget.size() > 0) {
            projectSource = JSON.parseObject(hmget.get("entity").toString(), ProjectSource.class);
            selectCommentList = JSON.parseArray(hmget.get("commonts").toString(), Comment.class);
        } else {
            projectSource = projectSourceService.selectProjectSourceById(id);
            if (projectSource!=null){
                //查出所有审核通过的评论
                Comment queryComment = new Comment();
                queryComment.setAuditType("1");
                queryComment.setTableName("cms_project_source");
                queryComment.setTableId(id);
                selectCommentList = commentService.selectCommentList(queryComment);

                Map<String, Object> map = new HashMap<String, Object>();
                map.put("entity", JSON.toJSONString(projectSource));
                map.put("commonts", JSON.toJSONString(selectCommentList));
                //将记录缓存2小时
                redisUtil.hmset("projects:" + id, map, 60 * 60 * 2);
            }else {
                // 数据库不存在记录 直接跳转到搜索页
                return "redirect:/f/projects/search.html";
            }
        }
        //缓存浏览量
        Integer lookNums = 0;
        Object hget = redisUtil.hget("lookNum:projects", projectSource.getId());
        if (hget != null) {
            lookNums = Integer.parseInt(hget.toString());
        } else {
            lookNums = projectSource.getLookNum();
        }
        redisUtil.hset("lookNum:projects", projectSource.getId(), lookNums + 1);
        projectSource.setLookNum(lookNums + 1);
        //响应数据到前台显示
        model.addAttribute("projectSource", projectSource);
        model.addAttribute("commentList", selectCommentList);
        model.addAttribute("totalComments", selectCommentList.size());
        return prefix + "/detail";
    }

    @ResponseBody
    @RequestMapping(value = "downloadProject")
    @WebCount
    public Map<String, String> downloadProject(String id, HttpServletRequest request) {
        ProjectSource projectSource = projectSourceService.downloadPro(id);
        Member currentMember = MemberUtils.currentMember(request);
        Map<String, String> map = new HashMap<String, String>();
        try {
            if (currentMember != null) {
                String skyDrivePath = projectSource.getSkyDrivePath();
                Matcher matcher = Patterns.WEB_URL.matcher(skyDrivePath);
                if (matcher.find()) {
                    skyDrivePath += "<p><a href='" + matcher.group()
                            + "' target='_blank'>直接下载</a></p>";
                }
                String date = DateUtils.dateTime();
                String redisKey = "VIPDOUW:" + date + ":" + currentMember.getId();
                Object object = redisUtil.get(redisKey);
                boolean flag = "1".equals(currentMember.getGrade()) && object == null && "Y".equals(projectSource.getIsVipFree());
                if (flag || currentMember.getFreeDowns() > 0 || projectSource.getDownloadIntegral() <= currentMember.getSources()) {
                    map.put("code", "1");
                    map.put("msg", "已成功下载，请前往个人中心我的下载处查看！");
                    // 添加下载记录
                    DownloadRecords downloadRecords = new DownloadRecords();
                    downloadRecords.setId(IdGenUtil.UUID());
                    downloadRecords.setMemberId(currentMember.getId());
                    downloadRecords.setTableName("cms_project_source");
                    downloadRecords.setTableId(projectSource.getId());
                    downloadRecords.setDownloadUrl(skyDrivePath);
                    downloadRecords.setDownTime(new Date());
                    downloadRecords.setRemark(projectSource.getTitle());
                    downloadRecordsService.insertDownloadRecords(downloadRecords);
                    //更新下载量
                    projectSource.setDownloads(projectSource.getDownloads() + 1);
                    projectSourceService.updateProjectSource(projectSource);

                    if (!flag) {
                        MemberSorcesChange memberSorcesChange = new MemberSorcesChange();
                        memberSorcesChange.setId(IdGenUtil.UUID());
                        memberSorcesChange.setMemberId(currentMember.getId());
                        memberSorcesChange.setOldSources(currentMember.getSources());
                        memberSorcesChange.setChangeTime(new Date());
                        // 不是会员 更新积分
                        if (currentMember.getFreeDowns() > 0) {
                            // 下发通知
                            memberSorcesChange.setChangeSources(0);
                            memberSorcesChange.setLaterSources(currentMember.getSources());
                            memberSorcesChange.setRemark("使用免费下载次数下载《" + projectSource.getTitle() + "》源码，消耗一次免费下载次数。");
                            //更新免费下载次数
                            currentMember.setFreeDowns(currentMember.getFreeDowns() - 1);

                        } else {//积分下载
                            // 下发通知
                            memberSorcesChange.setChangeSources(0 - projectSource.getDownloadIntegral());
                            memberSorcesChange.setLaterSources(currentMember.getSources() - projectSource.getDownloadIntegral());
                            memberSorcesChange.setRemark("下载《" + projectSource.getTitle() + "》源码时扣除积分。");
                            //更新积分
                            currentMember.setSources(currentMember.getSources() - projectSource.getDownloadIntegral());
                        }
                        memberSorcesChangeService.insertMemberSorcesChange(memberSorcesChange);
                        memberService.updateMember(currentMember);
                        //更新缓存
                        request.getSession().setAttribute("member", currentMember);
                    } else {
                        MemberSorcesChange memberSorcesChange = new MemberSorcesChange();
                        memberSorcesChange.setMemberId(currentMember.getId());
                        memberSorcesChange.setOldSources(currentMember.getSources());
                        memberSorcesChange.setChangeSources(0);
                        memberSorcesChange.setLaterSources(currentMember.getSources());
                        memberSorcesChange.setChangeTime(new Date());
                        memberSorcesChange.setRemark("使用会员身份下载《" + projectSource.getTitle() + "》源码。");
                        memberSorcesChange.setId(IdGenUtil.UUID());
                        memberSorcesChangeService.insertMemberSorcesChange(memberSorcesChange);
                        redisUtil.set(redisKey, 1, 60 * 60 * 24);//一天时间
                    }
                } else {
                    map.put("code", "0");
                    String string = "";
                    if (object != null) {
                        string = "；<br>2:会员一天只能免费下载1次源码，您今日已经下载过一次。";
                    }
                    map.put("msg", "<span>1:积分不足，下载需要" + projectSource.getDownloadIntegral() + "积分;"
                            + "您目前只有" + currentMember.getSources() + "积分" + string + "</span>");
                }
            } else {
                map.put("code", "0");
                map.put("msg", "<span style='color:red;'>请先登录！</span>");
            }
        } catch (Exception e) {
            e.printStackTrace();
            map.put("code", "0");
            map.put("msg", "<span style='color:red;'>服务异常！</span>");
        }
        return map;
    }

    @RequestMapping(value = "search.html")
    public String search(String q,Integer pageNo,Model model){
        model.addAttribute("method","search");
        int total = 0;
        if (StringUtils.isNotEmpty(q)){
            try {
                if (Objects.isNull(pageNo)) pageNo = 1;
                model.addAttribute("pageNo",pageNo);
                model.addAttribute("q",q);
                List<ProjectSource> search = articleIndex.search(q);

                total = search.size(); //总记录数

                int totalPage = (total - 1)/10 +1; // 计算总页数
                model.addAttribute("totalPage",totalPage);

                Integer toIndex = total>=pageNo*10 ? pageNo*10 : total;

                List<ProjectSource> projectSources = search.subList((pageNo - 1) * 10, toIndex);
                model.addAttribute("list",projectSources);
                model.addAttribute("hasData",true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }else{
            model.addAttribute("hasData",false);
        }
        model.addAttribute("total",total);
        return prefix + "/search";
    }

}
