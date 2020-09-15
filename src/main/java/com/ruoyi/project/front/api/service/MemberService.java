package com.ruoyi.project.front.api.service;

import com.alibaba.fastjson.JSONObject;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.redis.RedisUtil;
import com.ruoyi.project.cms.member.domain.Member;
import com.ruoyi.project.cms.member.service.IMemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 项目源码 服务层
 *
 * @author shiling_deng
 * @date 2020-03-01
 */
@Service("memberService")
public class MemberService {

    @Autowired
    IMemberService memberService;
    @Autowired
    RedisUtil redisUtil;

    public Member getById(String id){
        Member member = null;
        if (StringUtils.isNotEmpty(id)){
            String redisKey = "memberInfo:"+id;
            Object object = redisUtil.get(redisKey);
            if (object!=null){
                member = JSONObject.parseObject(object.toString(), Member.class);
            }else{
                member = memberService.selectMemberById(id);
                redisUtil.set(redisKey, JSONObject.toJSONString(member),60*60*2);
            }
        }else if (member == null) {
            member = new Member();
            member.setUsername("DEMO程序园");
            member.setPicture("/img/100.png");
        }
        return member;

    }
}
