package com.ruoyi.project.front.api.controller;

import com.ruoyi.project.front.api.controller.common.BaseRespone;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

/**
 * @author democxy
 * @version 2022/3/13 19:13
 */
@RestController
@RequestMapping("api/auth")
@CrossOrigin
@Api(tags = {"用户授权"})
public class AuthAppController {

    @PostMapping("login")
    @ApiOperation(value = "用户登录")
    public BaseRespone login() {

        return new BaseRespone().SUCCESS("登录成功");
    }

    @GetMapping("logout")
    @ApiOperation(value = "安全退出")
    public BaseRespone logout() {

        return new BaseRespone().SUCCESS("安全退出");
    }

    @GetMapping("info")
    @ApiOperation(value = "登录用户信息")
    public BaseRespone info() {

        return new BaseRespone().SUCCESS("安全退出");
    }
}
