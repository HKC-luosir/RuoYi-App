package com.ruoyi.project.cms.memberMsgInfo.service;

import com.ruoyi.common.utils.text.Convert;
import com.ruoyi.project.cms.memberMsgInfo.domain.MemberMsgInfo;
import com.ruoyi.project.cms.memberMsgInfo.mapper.MemberMsgInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 用户消息 服务层实现
 * 
 * @author shiling_deng
 * @date 2020-04-01
 */
@Service
public class MemberMsgInfoServiceImpl implements IMemberMsgInfoService
{
	@Autowired
	private MemberMsgInfoMapper memberMsgInfoMapper;

	/**
     * 查询用户消息信息
     * 
     * @param id 用户消息ID
     * @return 用户消息信息
     */
    @Override
	public MemberMsgInfo selectMemberMsgInfoById(Integer id)
	{
	    return memberMsgInfoMapper.selectMemberMsgInfoById(id);
	}
	
	/**
     * 查询用户消息列表
     * 
     * @param memberMsgInfo 用户消息信息
     * @return 用户消息集合
     */
	@Override
	public List<MemberMsgInfo> selectMemberMsgInfoList(MemberMsgInfo memberMsgInfo)
	{
	    return memberMsgInfoMapper.selectMemberMsgInfoList(memberMsgInfo);
	}
	
    /**
     * 新增用户消息
     * 
     * @param memberMsgInfo 用户消息信息
     * @return 结果
     */
	@Override
	public int insertMemberMsgInfo(MemberMsgInfo memberMsgInfo)
	{
		memberMsgInfo.setSendTime(new Date());
	    return memberMsgInfoMapper.insertMemberMsgInfo(memberMsgInfo);
	}
	
	/**
     * 修改用户消息
     * 
     * @param memberMsgInfo 用户消息信息
     * @return 结果
     */
	@Override
	public int updateMemberMsgInfo(MemberMsgInfo memberMsgInfo)
	{
	    return memberMsgInfoMapper.updateMemberMsgInfo(memberMsgInfo);
	}


	public int updateMemberMsgInfoByReceiveUser(MemberMsgInfo memberMsgInfo){
		return memberMsgInfoMapper.updateMemberMsgInfoByReceiveUser(memberMsgInfo);
	}

	/**
     * 删除用户消息对象
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	@Override
	public int deleteMemberMsgInfoByIds(String ids)
	{
		return memberMsgInfoMapper.deleteMemberMsgInfoByIds(Convert.toStrArray(ids));
	}

	@Override
	public  int deleteMemberMsgInfoByMember(MemberMsgInfo memberMsgInfo){
		return memberMsgInfoMapper.deleteMemberMsgInfoByMember(memberMsgInfo);
	}

	@Override
	public int contTotal(String receiveUser){
		return  memberMsgInfoMapper.contTotal(receiveUser);
	}
}
