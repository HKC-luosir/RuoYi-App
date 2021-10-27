package com.ruoyi.project.front;

import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.utils.AliyunOssUtil;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.IdGenUtil;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.redis.RedisUtil;
import com.ruoyi.project.cms.collectInfo.domain.CollectInfo;
import com.ruoyi.project.cms.collectInfo.service.ICollectInfoService;
import com.ruoyi.project.cms.comment.domain.Comment;
import com.ruoyi.project.cms.comment.service.ICommentService;
import com.ruoyi.project.cms.lucene.ArticleIndex;
import com.ruoyi.project.cms.member.domain.Member;
import com.ruoyi.project.cms.projectSource.domain.ProjectSource;
import com.ruoyi.project.cms.projectSource.domain.ProjectType;
import com.ruoyi.project.cms.projectSource.service.IProjectSourceService;
import com.ruoyi.project.cms.projectSource.service.IProjectTypeService;
import com.ruoyi.project.front.aspectj.annotation.WebCount;
import com.ruoyi.project.front.service.DownloadDoService;
import com.ruoyi.project.front.utils.MemberUtils;
import com.ruoyi.project.front.utils.Patterns;
import com.ruoyi.project.front.utils.RedisKeyUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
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
    private ICommentService commentService;
    @Autowired
    private IProjectTypeService projectTypeService;
    @Autowired
    private DownloadDoService downloadDoService;

    @Autowired
    RedisUtil redisUtil;
    @Autowired
    ArticleIndex articleIndex;
    @Autowired
    ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Autowired
    ICollectInfoService collectInfoService;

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
    public String detail(Model model, @PathVariable("id") String id, HttpServletRequest request) {
        ProjectSource projectSource = null;
        //先判断缓存有没有数据
		Map<Object, Object> hmget = redisUtil.hmget("projects:"+id);
        if (hmget != null && hmget.size() > 0) {
            projectSource = JSON.parseObject(hmget.get("entity").toString(), ProjectSource.class);
        } else {
            projectSource = projectSourceService.selectProjectSourceById(id);
            if (projectSource!=null){
                //查出所有审核通过的评论
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("entity", JSON.toJSONString(projectSource));
                //将记录缓存2小时
                redisUtil.hmset("projects:" + id, map, 60 * 60 * 2);
            }else {
                // 数据库不存在记录 直接跳转到搜索页
                return "redirect:/f/projects/search.html";
            }
        }
        if (!"1".equals(projectSource.getAuditType())) {
            // 如果不是审核通过的文章 直接跳转到搜索界面
            return "redirect:/f/projects/search.html";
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
        // 记录浏览记录
        Member member = MemberUtils.currentMember(request);
        if (member != null) {
            ProjectSource finalProjectSource = projectSource;
            threadPoolTaskExecutor.execute(() -> {
                CollectInfo collectInfo = new CollectInfo();
                collectInfo.setMemberId(member.getId());
                collectInfo.setTableId(finalProjectSource.getId());
                collectInfo.setType("1");
                List<CollectInfo> collectInfos = collectInfoService.selectCollectInfoList(collectInfo);
                collectInfo.setTableName("cms_project_source");
                collectInfo.setTableTitle(finalProjectSource.getTitle());
                if (collectInfos != null && collectInfos.size() > 0) {
                    CollectInfo collectInfo1 = collectInfos.get(0);
                    collectInfo.setId(collectInfo1.getId());
                    collectInfo.setCollectTime(new Date());
                    collectInfoService.updateCollectInfo(collectInfo);
                } else {
                    collectInfo.setCollectTime(new Date());
                    collectInfo.setId(IdGenUtil.UUID());
                    collectInfoService.insertCollectInfo(collectInfo);
                }
            });
        }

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
                String skyDrivePath = "";
                if ("2".equals(projectSource.getDownloadType())) {
                    // 文件下载
                    String uuid = IdGenUtil.UUID();
                    redisUtil.set("DOWNLOAD:" +uuid, projectSource.getFileUrl());
                    skyDrivePath += "<p><a href='javascript:void(0)' onclick='loadDown(\"" +uuid+ "\")' >下载</a>（链接一次有效）</p>";
                } else {
                    skyDrivePath = projectSource.getSkyDrivePath();
                    Matcher matcher = Patterns.WEB_URL.matcher(skyDrivePath);
                    if (matcher.find()) {
                        skyDrivePath += "<p><a href='" + matcher.group()
                                + "' target='_blank'>直接下载</a></p>";
                    }
                }

                String date = DateUtils.dateTime();
                String redisKey = "VIPDOUW:" + date + ":" + currentMember.getId();
                Object object = redisUtil.get(redisKey);
                boolean flag = downloadDoService.downloadDo(currentMember,projectSource,skyDrivePath,redisKey,request);
                if (flag) {
                    map.put("code", "1");
                    map.put("msg", "已成功下载，请前往个人中心我的下载处查看！");
                }else {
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
            // 记录搜索词
            redisUtil.hincr(RedisKeyUtil.SEARCH,q,1);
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
