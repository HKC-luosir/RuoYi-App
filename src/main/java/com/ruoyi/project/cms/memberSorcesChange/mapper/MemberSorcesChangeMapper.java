package com.ruoyi.project.cms.memberSorcesChange.mapper;

import com.ruoyi.project.cms.memberSorcesChange.domain.MemberSorcesChange;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 积分变更记录
 数据层
 * 
 * @author shiling_deng
 * @date 2019-09-28
 */
public interface MemberSorcesChangeMapper 
{
	/**
     * 查询积分变更记录
信息
     * 
     * @param id 积分变更记录
ID
     * @return 积分变更记录
信息
     */
	public MemberSorcesChange selectMemberSorcesChangeById(String id);
	
	/**
     * 查询积分变更记录
列表
     * 
     * @param memberSorcesChange 积分变更记录
信息
     * @return 积分变更记录
集合
     */
	public List<MemberSorcesChange> selectMemberSorcesChangeList(MemberSorcesChange memberSorcesChange);
	
	/**
     * 新增积分变更记录

     * 
     * @param memberSorcesChange 积分变更记录
信息
     * @return 结果
     */
	public int insertMemberSorcesChange(MemberSorcesChange memberSorcesChange);
	
	/**
     * 修改积分变更记录

     * 
     * @param memberSorcesChange 积分变更记录
信息
     * @return 结果
     */
	public int updateMemberSorcesChange(MemberSorcesChange memberSorcesChange);

	/**
	 * 迁移账号
	 * @param newMemberId
	 * @param oldMemberId
	 * @return
	 */
	int removalMember(@Param("oldMemberId") String oldMemberId, @Param("newMemberId") String newMemberId);
	
	/**
     * 删除积分变更记录

     * 
     * @param id 积分变更记录
ID
     * @return 结果
     */
	public int deleteMemberSorcesChangeById(String id);
	
	/**
     * 批量删除积分变更记录

     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	public int deleteMemberSorcesChangeByIds(String[] ids);
	
}