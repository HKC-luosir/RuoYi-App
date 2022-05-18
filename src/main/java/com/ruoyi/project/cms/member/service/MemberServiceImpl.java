package com.ruoyi.project.cms.member.service;

import com.ruoyi.common.utils.text.Convert;
import com.ruoyi.project.cms.member.domain.Member;
import com.ruoyi.project.cms.member.mapper.MemberMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 会员 服务层实现
 * 
 * @author shiling_deng
 * @date 2019-07-30
 */
@Service
public class MemberServiceImpl implements IMemberService
{
	@Autowired
	private MemberMapper memberMapper;

	/**
     * 查询会员信息
     * 
     * @param id 会员ID
     * @return 会员信息
     */
    @Override
	public Member selectMemberById(String id)
	{
	    return memberMapper.selectMemberById(id);
	}

	@Override
	public Member selectMemberByEamil(String email) {
		return memberMapper.selectMemberByEamil(email);
	}
	/**
     * 查询会员列表
     * 
     * @param member 会员信息
     * @return 会员集合
     */
	@Override
	public List<Member> selectMemberList(Member member)
	{
	    return memberMapper.selectMemberList(member);
	}

	public List<Member> selectMemberForNotBind(Member member){
		return memberMapper.selectMemberForNotBind(member);
	}


	public List<Member> countRegit(Map<String,Object> map){
		return memberMapper.countRegit(map);
	}
    /**
     * 新增会员
     * 
     * @param member 会员信息
     * @return 结果
     */
	@Override
	public int insertMember(Member member)
	{
	    return memberMapper.insertMember(member);
	}
	
	/**
     * 修改会员
     * 
     * @param member 会员信息
     * @return 结果
     */
	@Override
	public int updateMember(Member member)
	{
	    return memberMapper.updateMember(member);
	}

	@Override
	public int bindCpu(Member member) {
		return memberMapper.bindCpu(member);
	}

	@Override
	public int clearMember(Member member) {
		return memberMapper.clearMember(member);
	}

	/**
     * 删除会员对象
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	@Override
	public int deleteMemberByIds(String ids)
	{
		return memberMapper.deleteMemberByIds(Convert.toStrArray(ids));
	}
	
}
