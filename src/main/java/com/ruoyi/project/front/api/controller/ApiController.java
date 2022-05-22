package com.ruoyi.project.front.api.controller;

import cn.hutool.crypto.SecureUtil;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageInfo;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.ruoyi.common.exception.AppAuthException;
import com.ruoyi.common.utils.*;
import com.ruoyi.common.utils.redis.RedisUtil;
import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.LogModuleEnum;
import com.ruoyi.project.cms.app.domain.AppInfo;
import com.ruoyi.project.cms.app.service.IAppInfoService;
import com.ruoyi.project.cms.comment.domain.Comment;
import com.ruoyi.project.cms.lucene.ArticleIndex;
import com.ruoyi.project.cms.member.domain.Member;
import com.ruoyi.project.cms.member.service.IMemberService;
import com.ruoyi.project.cms.memberSorcesChange.domain.MemberSorcesChange;
import com.ruoyi.project.cms.memberSorcesChange.service.IMemberSorcesChangeService;
import com.ruoyi.project.cms.projectSource.domain.ProjectSource;
import com.ruoyi.project.cms.projectSource.domain.ProjectType;
import com.ruoyi.project.cms.projectSource.service.IProjectSourceService;
import com.ruoyi.project.cms.projectSource.service.IProjectTypeService;
import com.ruoyi.project.cms.resources.domain.FileResources;
import com.ruoyi.project.cms.resources.service.IFileResourcesService;
import com.ruoyi.project.front.api.controller.common.BaseRespone;
import com.ruoyi.project.cms.adHref.service.IAdHrefService;
import com.ruoyi.project.front.api.dto.*;
import com.ruoyi.project.front.api.service.ProjectSourceService;
import com.ruoyi.project.front.aspectj.annotation.AppAuth;
import com.ruoyi.project.front.aspectj.annotation.WebCount;
import com.ruoyi.project.front.utils.MemberUtils;
import com.ruoyi.project.front.utils.RedisKeyUtil;
import com.ruoyi.project.front.utils.SensitiveWordUtil;
import com.ruoyi.project.system.config.service.IConfigService;
import io.swagger.annotations.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.*;

/**
 * @author 86150
 */
@Api(tags = "APP首页")
@RestController
@CrossOrigin
@RequestMapping("/api/index")
public class ApiController {

    Logger logger = LoggerFactory.getLogger(ApiController.class);

    @Autowired
    IAdHrefService adHrefService;
    @Autowired
    ProjectSourceService projectSourceService;
    @Autowired
    IProjectSourceService projectService;
    @Autowired
    IProjectTypeService projectTypeService;
    @Autowired
    ArticleIndex articleIndex;
    @Autowired
    RedisUtil redisUtil;
    @Autowired
    IConfigService configService;
    @Autowired
    IMemberService memberService;
    @Autowired
    IAppInfoService appInfoService;

    @Autowired
    IFileResourcesService fileResourcesService;

    @Autowired
    IMemberSorcesChangeService memberSorcesChangeService;

    @GetMapping("/ads/{type}")
    @ApiOperation(value = "获取AD数据")
    @ApiImplicitParam(name = "type", value = "广告类型")
    @ApiOperationSupport(order = 10)
    @Log(logModule = LogModuleEnum.APP_WEB, title = "获取AD数据")
    public BaseRespone<List<AdsVO>> getIndexImages(@PathVariable("type") String type){
        try {
            List<AdsVO> adHrefs = adHrefService.getAdsByType(type);
            return new BaseRespone().SUCCESS(adHrefs);
        } catch (Exception e) {

            return new BaseRespone().ERROR();
        }
    }

    @ApiOperation(value = "首页-猜你喜欢")
    @GetMapping("/project/likes")
    @ApiOperationSupport(order = 20)
    @Log(logModule = LogModuleEnum.APP_WEB, title = "获取推荐数据")
    public BaseRespone<List<ProjectVO>> yourLikes(){
        try {
            List<ProjectVO> indexProjects = projectSourceService.getIndexProjects();
            return new BaseRespone().SUCCESS(indexProjects);
        } catch (Exception e) {
            return new BaseRespone().ERROR();
        }
    }

    @ApiOperation(value = "分页查询")
    @PostMapping("/project/page")
    @ApiOperationSupport(order = 40)
    @Log(logModule = LogModuleEnum.APP_WEB, title = "分页查询")
    public BaseRespone<PageInfo<ProjectVO>> getProjects(@RequestBody ProjectsDTO projectsDTO){
        try {
            return new BaseRespone().SUCCESS(projectSourceService.getProjectSources(projectsDTO));
        } catch (Exception e) {
            return new BaseRespone().ERROR();
        }
    }

    @ApiOperation(value = "文章详情")
    @GetMapping("/project/detail/{id}")
    @ApiOperationSupport(order = 30)
    @WebCount
    @Log(logModule = LogModuleEnum.APP_WEB, title = "文章详情")
    public BaseRespone<ProjectDetailVO> getProjects(@RequestHeader(value = "accessToken") String accessToken, @PathVariable("id") String id){
        try {
            return new BaseRespone<>(projectSourceService.getById(id, accessToken));
        } catch (Exception e) {
            return new BaseRespone().ERROR();
        }
    }

    @ApiOperation(value = "文章评论信息")
    @PostMapping("/project/commons")
    @ApiOperationSupport(order = 40)
    public BaseRespone<PageResponseVO<CommentVO>> getCommentsByProId(@RequestBody PageQueryDTO<String> pageQueryDTO) {
        return new BaseRespone(projectSourceService.getCommons(pageQueryDTO));
    }

    @ApiOperation(value = "新增评论")
    @PostMapping("/project/commons/add")
    @Log(logModule = LogModuleEnum.APP_WEB, title = "新增评论")
    @AppAuth
    public BaseRespone<CommentVO> addComment(@RequestHeader(value = "accessToken") String accessToken, @RequestBody @Valid CommentDTO commentDTO) {
        if (SensitiveWordUtil.contains(commentDTO.getContent().replace(" ", ""))){
            throw new AppAuthException(500, "评论失败，内容包含敏感词，系统已记录您的行为！");
        }
        Comment comment = new Comment();
        BeanUtils.copyProperties(commentDTO, comment);
        MemberInfoVO memberInfoVO = MemberUtils.currentMember(accessToken);
        comment.setCreateUserId(memberInfoVO.getId());
        comment.setCreateUser(memberInfoVO.getUsername());
        comment.setCreateUserPic(memberInfoVO.getPicture());
        comment.setCreateDate(new Date());
        comment.setAuditType("0");
        return new BaseRespone<>(projectSourceService.addComment(comment));
    }

    @ApiOperation(value = "根据父级类目ID获取类目列表")
    @GetMapping("/getTypes/{parentId}")
    @ApiOperationSupport(order = 50)
    @ApiImplicitParam(name = "parentId", value = "父级类目ID", defaultValue = "0")
    @Log(logModule = LogModuleEnum.APP_WEB, title = "获取类目数据")
    public BaseRespone<List<ProjectTypeVO>> getTypes(@PathVariable("parentId") long parentId) {
        try {
            List<ProjectType> types = projectSourceService.getTypes(parentId);
            List<ProjectTypeVO> projectTypeVOS = JSON.parseArray(JSON.toJSONString(types), ProjectTypeVO.class);
            return new BaseRespone().SUCCESS(projectTypeVOS);
        } catch (Exception e) {
            return new BaseRespone().ERROR();
        }
    }

    @PostMapping("search")
    @ApiOperation(value = "全站搜索")
    @Log(logModule = LogModuleEnum.APP_WEB, title = "全局搜索")
    public BaseRespone<PageResponseVO<ProjectSource>> search(PageQueryDTO<String> pageQueryDTO) {
        Integer pageNum = pageQueryDTO.getPageNum();
        int total = 0;
        if (StringUtils.isNotEmpty(pageQueryDTO.getQueryParam())){
            if (SensitiveWordUtil.contains(pageQueryDTO.getQueryParam())) {
                return new BaseRespone(500, "关键词不合法！", "系统已记录您的行为，请规范操作！");
            }
            // 记录搜索词
            redisUtil.zSetIncrScore(RedisKeyUtil.SEARCH, pageQueryDTO.getQueryParam(),1);
            try {
                if (Objects.isNull(pageNum)) pageNum = 1;
                List<ProjectSource> search = articleIndex.search(pageQueryDTO.getQueryParam());
                //总记录数
                total = search.size();
                // 计算总页数
                int totalPage = (total - 1)/pageQueryDTO.getPageSize() + 1;
                int toIndex = Math.min(total, pageNum * pageQueryDTO.getPageSize());
                List<ProjectSource> projectSources = search.subList((pageNum - 1) * pageQueryDTO.getPageSize(), toIndex);
                PageResponseVO<ProjectSource> pageResponseVO = new PageResponseVO<>();
                pageResponseVO.setList(projectSources);
                pageResponseVO.setPageNum(pageNum);
                pageResponseVO.setPageSize(pageQueryDTO.getPageSize());
                pageResponseVO.setPages(totalPage);
                pageResponseVO.setHasNextPage(totalPage > pageQueryDTO.getPageNum());
                return new BaseRespone().SUCCESS(pageResponseVO);
            } catch (Exception e) {
                return new BaseRespone().ERROR();
            }
        }else{
            return new BaseRespone(500, "请输入关键字！！", "");
        }
    }

    @GetMapping("/getHotQ")
    @ApiOperation("获取热门搜索")
    public BaseRespone<Object> getHotQ() {
        Set<Object> objects = redisUtil.zSetRevRange(RedisKeyUtil.SEARCH, 0, 10);
        return new BaseRespone<>().SUCCESS(objects);
    }

    @PostMapping("/sendCode")
    @ApiImplicitParam(name = "email", value = "邮箱地址")
    @ApiOperation("发送验证码")
    @Log(logModule = LogModuleEnum.APP_WEB, title = "发送验证码")
    public BaseRespone<CheckCodeVO> sendCode(String email) {
        try {
            //生成4位随机验证码
            String randomCode = IdGenUtil.getRandomCode(4);
            //发送验证码到绑定的邮箱
            String siteQQEmail = configService.selectConfigByKey("siteQQEmail");
            String siteQQEmailPass = configService.selectConfigByKey("siteQQEmailPass");
            boolean sendResult = new EmailUtil(siteQQEmail,siteQQEmailPass).sendRegitCode(randomCode, email);// 将验证码保存到redis中 120秒有效
            redisUtil.hset("email_code_cache", email, randomCode, 300);
            if (sendResult){
                CheckCodeVO checkCodeVO = new CheckCodeVO();
                checkCodeVO.setCodeKey(email);
                return new BaseRespone().SUCCESS(checkCodeVO);
            }else{
                return new BaseRespone(4003, "发送邮件失败，请确保输入的是合法且可用的邮箱地址。", "");
            }

        } catch (Exception e) {
            logger.error("服务异常：邮件发送失败", e);
            return new BaseRespone().ERROR();

        }
    }


    @ApiOperation(value = "用户注册")
    @PostMapping(value = "register")
    public BaseRespone<String> register(@Valid @RequestBody RegitDTO regitDTO){
        try {
            Object emailCodeCahe = redisUtil.hget("email_code_cache", regitDTO.getEmailCodeInfo().getCodeKey());
            if (emailCodeCahe!=null){
                if (regitDTO.getEmailCodeInfo().getCodeValue().equals(emailCodeCahe.toString())){
                    Member checkMember = memberService.selectMemberByEamil(regitDTO.getEamil());
                    if (Objects.nonNull(checkMember)){
                        return new BaseRespone(4004, "注册失败，该邮箱已经注册过！", "");
                    }else {
                        //验证码验证通过
                        Member member = new Member();
                        member.setId(IdGenUtil.getRandomNumr());
                        member.setEmail(regitDTO.getEamil());
                        member.setPicture("/front/images/header/header01.jpg");//设置默认头像
                        member.setUsername(regitDTO.getUsername());
                        member.setPassword(SecureUtil.md5(regitDTO.getEamil()+regitDTO.getPassword()));
                        member.setSources(0);
                        member.setRegitTime(new Date());
                        member.setStatus("1");
                        member.setActiveGrade("L0");
                        member.setGrade("0");
                        memberService.insertMember(member);
                        redisUtil.hdel("email_code_cache", regitDTO.getEamil());
                        return new BaseRespone().SUCCESS("注册成功！");
                    }
                } else {
                    return new BaseRespone(4005, "验证码不匹配！注册失败！", "");
                }
            }else {
                return new BaseRespone(4005, "验证码无效或已过期，请重新获取验证码！", "");
            }
        } catch (Exception e) {
            return new BaseRespone().ERROR();
        }
    }

    @ApiOperation(value = "获取App当前版本之后的最新版本")
    @PostMapping(value = "appVersion")
    @Log(logModule = LogModuleEnum.APP_WEB, title = "获取APP版本号")
    public BaseRespone<AppUpdateVO> appVersion(@RequestBody AppUpdateDTO appUpdateDTO) {
        AppInfo lastVersion = appInfoService.getLastVersion(appUpdateDTO);
        AppUpdateVO appUpdateVO = new AppUpdateVO();
        if (Objects.nonNull(lastVersion)) {
            appUpdateVO.setCurrentVersion(lastVersion.getAppVersion());
            appUpdateVO.setUpdate(true);
            appUpdateVO.setDownloadUrl(String.valueOf(lastVersion.getId()));
        } else {
            appUpdateVO.setUpdate(false);
        }
        return new BaseRespone().SUCCESS(appUpdateVO);
    }

    @ApiOperation(value = "下载APK")
    @GetMapping(value = "downloadApp/{id}")
    @Log(logModule = LogModuleEnum.APP_WEB, title = "下载APK")
    public void downloadApp(@PathVariable("id") long id) {
        AppInfo appInfo = appInfoService.selectAppInfoById(id);
        FileResources fileResources = fileResourcesService.selectFileResourcesById(appInfo.getFileUrl());
        // 更新下载次数
        appInfo.setDowns(appInfo.getDowns() + 1);
        appInfoService.updateAppInfo(appInfo);
        AliyunOssUtil.download(fileResources.getFilePath(), fileResources.getOriginalName());
    }

    /**
     * 签到
     * @param accessToken
     * @return
     */
    @GetMapping("/signIn")
    @ApiOperation(value = "签到")
    @AppAuth
    @Log(logModule = LogModuleEnum.APP_WEB, title = "每日签到")
    public BaseRespone signIn(@RequestHeader(value = "accessToken") String accessToken) {
        MemberInfoVO memberInfoVO = MemberUtils.currentMember(accessToken);
        if (memberInfoVO != null) {
            String date = DateUtils.dateTime();
            String redisKey = date+":"+ memberInfoVO.getId();
            Object object = redisUtil.get(redisKey);
            if (object!=null) {
                return new BaseRespone(4002, "签到失败", "今日已签到");
            }else {
                //一天时间
                redisUtil.set(redisKey, 1, 60*60*24);
                // 下发通知
                MemberSorcesChange memberSorcesChange = new MemberSorcesChange();
                memberSorcesChange.setMemberId(memberInfoVO.getId());
                memberSorcesChange.setOldSources(memberInfoVO.getSources());
                memberSorcesChange.setChangeSources(10);
                memberSorcesChange.setLaterSources(memberInfoVO.getSources() + 10);
                memberSorcesChange.setChangeTime(new Date());
                memberSorcesChange.setRemark("app签到积分奖励。");
                memberSorcesChange.setId(IdGenUtil.UUID());
                memberSorcesChangeService.insertMemberSorcesChange(memberSorcesChange);
                //添加签到积分奖励
                Member member = memberService.selectMemberById(memberInfoVO.getId());
                member.setSources(member.getSources() + 10);
                memberService.updateMember(member);
                //更新缓存
                return new BaseRespone().SUCCESS("签到成功！");
            }
        }else {
            return new BaseRespone().EXPRESS();
        }
    }

}
