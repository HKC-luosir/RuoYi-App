package com.ruoyi.project.front.api.dto;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author democxy
 * @version 2022/3/15 22:38
 */
public class MemberVO {
    /**
     * 会员ID
     */
    @ApiModelProperty(value = "作者ID")
    private String memberId;
    /**
     * 会员名称
     */
    @ApiModelProperty(value = "作者名字")
    private String memberName;
    /**
     * 会员头像
     */
    @ApiModelProperty(value = "作者头像")
    private String memberHeader;

    public String getMemberId() {
        return memberId;
    }

    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }

    public String getMemberHeader() {
        return memberHeader;
    }

    public void setMemberHeader(String memberHeader) {
        this.memberHeader = memberHeader;
    }
}
