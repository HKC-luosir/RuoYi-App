package com.ruoyi.project.front.api.controller.common;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author 86150
 */
public class BaseRespone<T> {

    @ApiModelProperty(value = "状态码")
    private int code;
    @ApiModelProperty(value = "提示信息")
    private String msg;
    @ApiModelProperty(value = "返回数据")
    private T data;

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public BaseRespone() {
    }

    public BaseRespone(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public BaseRespone(T data) {
        this.code = 200;
        this.msg = "响应成功";
        this.data = data;
    }

    public BaseRespone<T> SUCCESS(T data){
        return new BaseRespone<T>(data);
    }

    public BaseRespone<T> ERROR(){
        return new BaseRespone<T>(500,"服务异常！",null);
    }

    public BaseRespone<T> EXPRESS(){
        return new BaseRespone<T>(4001,"用户身份过期，请重新登录！",null);
    }
}
