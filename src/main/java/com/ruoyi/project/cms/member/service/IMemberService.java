package com.ruoyi.project.cms.member.service;

import com.ruoyi.project.cms.member.domain.Member;

import java.util.List;
import java.util.Map;

/**
 * 会员 服务层
 * 
 * @author shiling_deng
 * @date 2019-07-30
 */
public interface IMemberService 
{
	/**
     * 查询会员信息
     * 
     * @param id 会员ID
     * @return 会员信息
     */
	public Member selectMemberById(String id);

	Member selectMemberByEamil(String email);
	
	/**
     * 查询会员列表
     * 
     * @param member 会员信息
     * @return 会员集合
     */
	public List<Member> selectMemberList(Member member);

	public List<Member> selectMemberForNotBind(Member member);


	public List<Member> countRegit(Map<String, Object> map);
	
	/**
     * 新增会员
     * 
     * @param member 会员信息
     * @return 结果
     */
	public int insertMember(Member member);
	
	/**
     * 修改会员
     * 
     * @param member 会员信息
     * @return 结果
     */
	public int updateMember(Member member);

	public int bindCpu(Member member);

	int clearMember(Member member);
		
	/**
     * 删除会员信息
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	public int deleteMemberByIds(String ids);
	
}
