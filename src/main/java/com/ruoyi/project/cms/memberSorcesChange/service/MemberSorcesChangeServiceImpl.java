package com.ruoyi.project.cms.memberSorcesChange.service;

import com.ruoyi.common.utils.text.Convert;
import com.ruoyi.project.cms.memberSorcesChange.domain.MemberSorcesChange;
import com.ruoyi.project.cms.memberSorcesChange.mapper.MemberSorcesChangeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 积分变更记录
 服务层实现
 * 
 * @author shiling_deng
 * @date 2019-09-28
 */
@Service
public class MemberSorcesChangeServiceImpl implements IMemberSorcesChangeService
{
	@Autowired
	private MemberSorcesChangeMapper memberSorcesChangeMapper;

	/**
     * 查询积分变更记录
信息
     * 
     * @param id 积分变更记录
ID
     * @return 积分变更记录
信息
     */
    @Override
	public MemberSorcesChange selectMemberSorcesChangeById(String id)
	{
	    return memberSorcesChangeMapper.selectMemberSorcesChangeById(id);
	}
	
	/**
     * 查询积分变更记录
列表
     * 
     * @param memberSorcesChange 积分变更记录
信息
     * @return 积分变更记录
集合
     */
	@Override
	public List<MemberSorcesChange> selectMemberSorcesChangeList(MemberSorcesChange memberSorcesChange)
	{
	    return memberSorcesChangeMapper.selectMemberSorcesChangeList(memberSorcesChange);
	}
	
    /**
     * 新增积分变更记录

     * 
     * @param memberSorcesChange 积分变更记录
信息
     * @return 结果
     */
	@Override
	public int insertMemberSorcesChange(MemberSorcesChange memberSorcesChange)
	{
	    return memberSorcesChangeMapper.insertMemberSorcesChange(memberSorcesChange);
	}
	
	/**
     * 修改积分变更记录

     * 
     * @param memberSorcesChange 积分变更记录
信息
     * @return 结果
     */
	@Override
	public int updateMemberSorcesChange(MemberSorcesChange memberSorcesChange)
	{
	    return memberSorcesChangeMapper.updateMemberSorcesChange(memberSorcesChange);
	}

	/**
     * 删除积分变更记录
对象
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	@Override
	public int deleteMemberSorcesChangeByIds(String ids)
	{
		return memberSorcesChangeMapper.deleteMemberSorcesChangeByIds(Convert.toStrArray(ids));
	}
	
}
