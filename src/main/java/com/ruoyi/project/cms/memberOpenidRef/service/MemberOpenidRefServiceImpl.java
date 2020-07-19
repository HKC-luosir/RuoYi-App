package com.ruoyi.project.cms.memberOpenidRef.service;

import com.ruoyi.common.utils.text.Convert;
import com.ruoyi.project.cms.memberOpenidRef.domain.MemberOpenidRef;
import com.ruoyi.project.cms.memberOpenidRef.mapper.MemberOpenidRefMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 第三方授权关系 服务层实现
 * 
 * @author shiling_deng
 * @date 2019-07-30
 */
@Service
public class MemberOpenidRefServiceImpl implements IMemberOpenidRefService
{
	@Autowired
	private MemberOpenidRefMapper memberOpenidRefMapper;

	/**
     * 查询第三方授权关系信息
     * 
     * @param id 第三方授权关系ID
     * @return 第三方授权关系信息
     */
    @Override
	public MemberOpenidRef selectMemberOpenidRefById(String id)
	{
	    return memberOpenidRefMapper.selectMemberOpenidRefById(id);
	}
    
    @Override
	public MemberOpenidRef selectMemberOpenidRefByOpenId(String openId) {
		return memberOpenidRefMapper.selectMemberOpenidRefByOpenId(openId);
	}
	
	
	/**
     * 查询第三方授权关系列表
     * 
     * @param memberOpenidRef 第三方授权关系信息
     * @return 第三方授权关系集合
     */
	@Override
	public List<MemberOpenidRef> selectMemberOpenidRefList(MemberOpenidRef memberOpenidRef)
	{
	    return memberOpenidRefMapper.selectMemberOpenidRefList(memberOpenidRef);
	}
	
    /**
     * 新增第三方授权关系
     * 
     * @param memberOpenidRef 第三方授权关系信息
     * @return 结果
     */
	@Override
	public int insertMemberOpenidRef(MemberOpenidRef memberOpenidRef)
	{
	    return memberOpenidRefMapper.insertMemberOpenidRef(memberOpenidRef);
	}
	
	/**
     * 修改第三方授权关系
     * 
     * @param memberOpenidRef 第三方授权关系信息
     * @return 结果
     */
	@Override
	public int updateMemberOpenidRef(MemberOpenidRef memberOpenidRef)
	{
	    return memberOpenidRefMapper.updateMemberOpenidRef(memberOpenidRef);
	}

	/**
     * 删除第三方授权关系对象
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	@Override
	public int deleteMemberOpenidRefByIds(String ids)
	{
		return memberOpenidRefMapper.deleteMemberOpenidRefByIds(Convert.toStrArray(ids));
	}

	
}
