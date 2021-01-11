package com.ruoyi.project.cms.member.domain;

import com.ruoyi.framework.web.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.Date;

/**
 * 会员表 cms_member
 * 
 * @author shiling_deng
 * @date 2019-07-30
 */
public class Member extends BaseEntity
{
	private static final long serialVersionUID = 1L;
	
	/** 编号 */
	private String id;
	/** 邮箱 */
	private String email;
	/** 昵称 */
	private String username;
	/** 密码 */
	private String password;
	/** 联系电话 */
	private String tel;
	/** 性别 */
	private String sex;
	/** 头像 */
	private String picture;
	/** 生日 */
	private Date birthday;
	/** 积分 */
	private Integer sources;
	/** 个性签名 */
	private String signature;
	/** 注册时间 */
	private Date regitTime;
	/** 活跃度 */
	private Integer activeValue;
	/** 活跃等级 */
	private String activeGrade;
	/** 会员级别 */
	private String grade;
	/** 会员过期时间 */
	private Date arriveTime;
	/** 账号状态 */
	private String status;
	/** 激活码 */
	private String actCode;
	/**  */
	private Date laterLoginTime;

	private Integer freeDowns;

	private String isBindCpu; // 是否绑定机器

	private String cpuNo; //绑定的机器码

	private String accept; //生成的授权码

	public void setId(String id) 
	{
		this.id = id;
	}

	public String getId() 
	{
		return id;
	}
	public void setEmail(String email) 
	{
		this.email = email;
	}

	public String getEmail() 
	{
		return email;
	}
	public void setUsername(String username) 
	{
		this.username = username;
	}

	public String getUsername() 
	{
		return username;
	}
	public void setPassword(String password) 
	{
		this.password = password;
	}

	public String getPassword() 
	{
		return password;
	}
	public void setTel(String tel) 
	{
		this.tel = tel;
	}

	public String getTel() 
	{
		return tel;
	}
	public void setSex(String sex) 
	{
		this.sex = sex;
	}

	public String getSex() 
	{
		return sex;
	}
	public void setPicture(String picture) 
	{
		this.picture = picture;
	}

	public String getPicture() 
	{
		return picture;
	}
	public void setBirthday(Date birthday) 
	{
		this.birthday = birthday;
	}

	public Date getBirthday() 
	{
		return birthday;
	}
	public void setSources(Integer sources) 
	{
		this.sources = sources;
	}

	public Integer getSources() 
	{
		return sources;
	}
	public void setSignature(String signature) 
	{
		this.signature = signature;
	}

	public String getSignature() 
	{
		return signature;
	}
	public void setRegitTime(Date regitTime) 
	{
		this.regitTime = regitTime;
	}

	public Date getRegitTime() 
	{
		return regitTime;
	}
	public void setActiveValue(Integer activeValue) 
	{
		this.activeValue = activeValue;
	}

	public Integer getActiveValue() 
	{
		return activeValue;
	}
	public void setActiveGrade(String activeGrade) 
	{
		this.activeGrade = activeGrade;
	}

	public String getActiveGrade() 
	{
		return activeGrade;
	}
	public void setGrade(String grade) 
	{
		this.grade = grade;
	}

	public String getGrade() 
	{
		return grade;
	}
	public void setArriveTime(Date arriveTime) 
	{
		this.arriveTime = arriveTime;
	}

	public Date getArriveTime() 
	{
		return arriveTime;
	}
	public void setStatus(String status) 
	{
		this.status = status;
	}

	public String getStatus() 
	{
		return status;
	}
	public void setActCode(String actCode) 
	{
		this.actCode = actCode;
	}

	public String getActCode() 
	{
		return actCode;
	}
	public void setLaterLoginTime(Date laterLoginTime) 
	{
		this.laterLoginTime = laterLoginTime;
	}

	public Date getLaterLoginTime() 
	{
		return laterLoginTime;
	}

	public Integer getFreeDowns() {
		return freeDowns;
	}

	public void setFreeDowns(Integer freeDowns) {
		this.freeDowns = freeDowns;
	}

	public String getIsBindCpu() {
		return isBindCpu;
	}

	public void setIsBindCpu(String isBindCpu) {
		this.isBindCpu = isBindCpu;
	}

	public String getCpuNo() {
		return cpuNo;
	}

	public void setCpuNo(String cpuNo) {
		this.cpuNo = cpuNo;
	}

	public String getAccept() {
		return accept;
	}

	public void setAccept(String accept) {
		this.accept = accept;
	}

	public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("email", getEmail())
            .append("username", getUsername())
            .append("password", getPassword())
            .append("tel", getTel())
            .append("sex", getSex())
            .append("picture", getPicture())
            .append("birthday", getBirthday())
            .append("sources", getSources())
            .append("signature", getSignature())
            .append("regitTime", getRegitTime())
            .append("activeValue", getActiveValue())
            .append("activeGrade", getActiveGrade())
            .append("grade", getGrade())
            .append("arriveTime", getArriveTime())
            .append("status", getStatus())
            .append("actCode", getActCode())
            .append("laterLoginTime", getLaterLoginTime())
            .toString();
    }


}
