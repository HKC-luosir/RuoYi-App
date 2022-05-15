package com.ruoyi.project.front.api.controller;

import com.ruoyi.project.front.api.controller.common.BaseRespone;
import com.ruoyi.project.front.api.dto.LoginMemberInfoVO;
import com.ruoyi.project.front.api.dto.WechatUserInfoDTO;
import com.ruoyi.project.front.api.service.WeChatService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author democxy
 * @version 2022/5/15 9:46
 */
@RestController
@RequestMapping("api/wechat")
@CrossOrigin
@Api(tags = {"微信相关"})
public class WeChatController {

    @Autowired
    WeChatService weChatService;

    @PostMapping("login")
    @ApiOperation(value = "小程序登录")
    public BaseRespone<LoginMemberInfoVO> login(@RequestBody WechatUserInfoDTO wechatUserInfoDTO) {
        LoginMemberInfoVO login = weChatService.login(wechatUserInfoDTO);
        return new BaseRespone().SUCCESS(login);
    }
}
