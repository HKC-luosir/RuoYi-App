package com.ruoyi.project.front.api.controller;

import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.utils.JwtUtil;
import com.ruoyi.project.cms.collectInfo.domain.CollectInfo;
import com.ruoyi.project.cms.collectInfo.service.ICollectInfoService;
import com.ruoyi.project.cms.member.domain.Member;
import com.ruoyi.project.front.api.controller.common.BaseRespone;
import com.ruoyi.project.front.api.dto.*;
import com.ruoyi.project.front.api.service.AuthAppServiceImpl;
import com.ruoyi.project.front.api.utils.CurrentMemberUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * @author democxy
 * @version 2022/3/13 19:13
 */
@RestController
@RequestMapping("api/auth")
@CrossOrigin
@Api(tags = {"用户授权"})
public class AuthAppController {

    @Autowired
    private AuthAppServiceImpl authAppService;

    @Autowired
    private ICollectInfoService collectInfoService;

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
    public BaseRespone<MemberInfoVO> info(String accessToken) {
        String subject = JwtUtil.parseToken(accessToken).getSubject();
        Member member = JSON.parseObject(subject, Member.class);
        MemberInfoVO memberInfoVO = new MemberInfoVO();
        BeanUtils.copyProperties(member, memberInfoVO);
        return new BaseRespone().SUCCESS(memberInfoVO);
    }

    @PostMapping("myFootMark")
    @ApiOperation(value = "我的足迹")
    public BaseRespone<PageResponseVO<FootMarkVO>> myCollect(@RequestHeader(value = "accessToken") String accessToken, @RequestBody PageQueryDTO<FootMarkQueryDTO> query) {
        CollectInfo collectInfo = new CollectInfo();
        collectInfo.setType(query.getQueryParam().getType());
        collectInfo.setMemberId(CurrentMemberUtil.currentMember(accessToken).getId());
        PageHelper.startPage(query.getPageNum(), query.getPageSize(), "collect_time desc");
        List<CollectInfo> collectInfos = collectInfoService.selectCollectInfoList(collectInfo);
        PageInfo<CollectInfo> pageInfo = new PageInfo<>(collectInfos);
        PageResponseVO<FootMarkVO> pageResponseVO = new PageResponseVO<>();
        BeanUtils.copyProperties(pageInfo, pageResponseVO);
        return new BaseRespone().SUCCESS(pageResponseVO);
    }
}
