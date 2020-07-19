package com.ruoyi.project.cms.memberMsgInfo.mapper;

import com.ruoyi.project.cms.memberMsgInfo.domain.MemberMsgInfo;

import java.util.List;

/**
 * 用户消息 数据层
 * 
 * @author shiling_deng
 * @date 2020-04-01
 */
public interface MemberMsgInfoMapper 
{
	/**
     * 查询用户消息信息
     * 
     * @param id 用户消息ID
     * @return 用户消息信息
     */
	public MemberMsgInfo selectMemberMsgInfoById(Integer id);
	
	/**
     * 查询用户消息列表
     * 
     * @param memberMsgInfo 用户消息信息
     * @return 用户消息集合
     */
	public List<MemberMsgInfo> selectMemberMsgInfoList(MemberMsgInfo memberMsgInfo);
	
	/**
     * 新增用户消息
     * 
     * @param memberMsgInfo 用户消息信息
     * @return 结果
     */
	public int insertMemberMsgInfo(MemberMsgInfo memberMsgInfo);
	
	/**
     * 修改用户消息
     * 
     * @param memberMsgInfo 用户消息信息
     * @return 结果
     */
	public int updateMemberMsgInfo(MemberMsgInfo memberMsgInfo);

	public int updateMemberMsgInfoByReceiveUser(MemberMsgInfo memberMsgInfo);
	
	/**
     * 删除用户消息
     * 
     * @param id 用户消息ID
     * @return 结果
     */
	public int deleteMemberMsgInfoById(Integer id);
	
	/**
     * 批量删除用户消息
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	public int deleteMemberMsgInfoByIds(String[] ids);


	public  int deleteMemberMsgInfoByMember(MemberMsgInfo memberMsgInfo);

	public int contTotal(String receiveUser);
	
}