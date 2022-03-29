package com.ruoyi.project.front.api.controller;

import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.IdGenUtil;
import com.ruoyi.common.utils.JwtUtil;
import com.ruoyi.common.utils.redis.RedisUtil;
import com.ruoyi.project.cms.collectInfo.domain.CollectInfo;
import com.ruoyi.project.cms.collectInfo.service.ICollectInfoService;
import com.ruoyi.project.cms.downloadRecords.domain.DownloadRecords;
import com.ruoyi.project.cms.downloadRecords.service.IDownloadRecordsService;
import com.ruoyi.project.cms.member.domain.Member;
import com.ruoyi.project.cms.member.service.IMemberService;
import com.ruoyi.project.cms.memberSorcesChange.domain.MemberSorcesChange;
import com.ruoyi.project.cms.memberSorcesChange.service.IMemberSorcesChangeService;
import com.ruoyi.project.cms.projectSource.domain.ProjectSource;
import com.ruoyi.project.cms.projectSource.service.IProjectSourceService;
import com.ruoyi.project.front.api.controller.common.BaseRespone;
import com.ruoyi.project.front.api.dto.*;
import com.ruoyi.project.front.api.service.AuthAppServiceImpl;
import com.ruoyi.project.front.aspectj.annotation.WebCount;
import com.ruoyi.project.front.base.BaseRsponse;
import com.ruoyi.project.front.service.DownloadDoService;
import com.ruoyi.project.front.utils.MemberUtils;
import com.ruoyi.project.front.utils.Patterns;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;

/**
 * @author democxy
 * @version 2022/3/13 19:13
 */
@RestController
@RequestMapping("api/auth")
@CrossOrigin
@Api(tags = {"用户授权"})
public class AuthAppController {

    Logger logger = LoggerFactory.getLogger(AuthAppController.class);

    @Autowired
    private AuthAppServiceImpl authAppService;
    @Autowired
    private ICollectInfoService collectInfoService;
    @Autowired
    private IMemberSorcesChangeService memberSorcesChangeService;
    @Autowired
    private IDownloadRecordsService downloadRecordsService;
    @Autowired
    private IMemberService memberService;

    @PostMapping("login")
    @ApiOperation(value = "用户登录")
    public BaseRespone<LoginMemberInfoVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        return new BaseRespone().SUCCESS(authAppService.login(loginDTO));
    }

    @GetMapping("logout")
    @ApiOperation(value = "安全退出")
    public BaseRespone logout() {
        return new BaseRespone().SUCCESS("安全退出");
    }

    @GetMapping("info")
    @ApiOperation(value = "登录用户信息")
    public BaseRespone<MemberInfoVO> info(@RequestHeader(value = "accessToken") String accessToken) {
        MemberInfoVO memberInfoVO = MemberUtils.currentMember(accessToken);
        Member member = memberService.selectMemberById(memberInfoVO.getId());
        BeanUtils.copyProperties(member, memberInfoVO);
        return new BaseRespone().SUCCESS(memberInfoVO);
    }

    @PostMapping("myFootMark")
    @ApiOperation(value = "我的足迹")
    public BaseRespone<PageResponseVO<FootMarkVO>> myCollect(@RequestHeader(value = "accessToken") String accessToken, @RequestBody PageQueryDTO<FootMarkQueryDTO> query) {
        CollectInfo collectInfo = new CollectInfo();
        collectInfo.setType(query.getQueryParam().getType());
        collectInfo.setMemberId(MemberUtils.currentMember(accessToken).getId());
        PageHelper.startPage(query.getPageNum(), query.getPageSize(), "collect_time desc");
        List<CollectInfo> collectInfos = collectInfoService.selectCollectInfoList(collectInfo);
        PageInfo<CollectInfo> pageInfo = new PageInfo<>(collectInfos);
        PageResponseVO<FootMarkVO> pageResponseVO = new PageResponseVO<>();
        BeanUtils.copyProperties(pageInfo, pageResponseVO);
        return new BaseRespone().SUCCESS(pageResponseVO);
    }

    @PostMapping("myScoreRecord")
    @ApiOperation(value = "我的积分明细")
    public BaseRespone<PageResponseVO<MemberSorcesChange>> myScoreRecord(@RequestHeader(value = "accessToken") String accessToken, @RequestBody PageQueryDTO queryDTO) {
        MemberSorcesChange queryMemberScore = new MemberSorcesChange();
        queryMemberScore.setMemberId(MemberUtils.currentMember(accessToken).getId());
        PageHelper.startPage(queryDTO.getPageNum(), queryDTO.getPageSize(), "change_time desc");
        List<MemberSorcesChange> memberSorcesChanges = memberSorcesChangeService.selectMemberSorcesChangeList(queryMemberScore);
        PageInfo<MemberSorcesChange> pageInfo = new PageInfo<>(memberSorcesChanges);
        PageResponseVO<MemberSorcesChange> pageResponseVO = new PageResponseVO<>();
        BeanUtils.copyProperties(pageInfo, pageResponseVO);
        return new BaseRespone().SUCCESS(pageResponseVO);
    }

    @PostMapping("myDownload")
    @ApiOperation(value = "我的下载")
    public BaseRespone<PageResponseVO<DownloadRecords>> myDownload(@RequestHeader(value = "accessToken") String accessToken, @RequestBody PageQueryDTO queryDTO) {
        DownloadRecords downloadRecords = new DownloadRecords();
        downloadRecords.setMemberId(MemberUtils.currentMember(accessToken).getId());
        PageHelper.startPage(queryDTO.getPageNum(), queryDTO.getPageSize(), "down_time desc");
        List<DownloadRecords> downloadRecordsList = downloadRecordsService.selectDownloadRecordsList(downloadRecords);
        PageInfo<DownloadRecords> pageInfo = new PageInfo<>(downloadRecordsList);
        PageResponseVO<DownloadRecords> pageResponseVO = new PageResponseVO<>();
        BeanUtils.copyProperties(pageInfo, pageResponseVO);
        return new BaseRespone().SUCCESS(pageResponseVO);
    }

    @PostMapping("/saveCollect")
    @ApiOperation(value = "收藏")
    public BaseRespone<String> saveCollect(@RequestHeader(value = "accessToken") String accessToken, @RequestBody FootMarkVO footMarkVO) {
        MemberInfoVO memberInfoVO = MemberUtils.currentMember(accessToken);
        if (memberInfoVO!=null) {
            CollectInfo collectInfo = new CollectInfo();
            BeanUtils.copyProperties(footMarkVO, collectInfo);
            try {
                collectInfo.setMemberId(memberInfoVO.getId());
                collectInfo.setType("0");
                List<CollectInfo> selectCollectInfoList = collectInfoService.selectCollectInfoList(collectInfo);
                if (selectCollectInfoList!=null && selectCollectInfoList.size()>0) {
                    //已经搜藏过
                    return new BaseRespone(4002, "收藏失败！，已经收藏过了！", null);
                }else {
                    collectInfo.setId(IdGenUtil.UUID());
                    collectInfo.setCollectTime(new Date());
                    collectInfo.setType("0");
                    collectInfoService.insertCollectInfo(collectInfo);
                    return new BaseRespone().SUCCESS("收藏成功！");
                }
            } catch (Exception e) {
                logger.error("服务异常：", e);
                return new BaseRespone().ERROR();
            }
        }else {
            return new BaseRespone(4001, "请先登录！", null);
        }
    }
}
