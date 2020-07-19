package com.ruoyi.project.cms.memberOpenidRef.service;

import com.ruoyi.project.cms.memberOpenidRef.domain.MemberOpenidRef;

import java.util.List;

/**
 * 第三方授权关系 服务层
 * 
 * @author shiling_deng
 * @date 2019-07-30
 */
public interface IMemberOpenidRefService 
{
	/**
     * 查询第三方授权关系信息
     * 
     * @param id 第三方授权关系ID
     * @return 第三方授权关系信息
     */
	public MemberOpenidRef selectMemberOpenidRefById(String id);
	
	
	public MemberOpenidRef selectMemberOpenidRefByOpenId(String openId);
	
	/**
     * 查询第三方授权关系列表
     * 
     * @param memberOpenidRef 第三方授权关系信息
     * @return 第三方授权关系集合
     */
	public List<MemberOpenidRef> selectMemberOpenidRefList(MemberOpenidRef memberOpenidRef);
	
	/**
     * 新增第三方授权关系
     * 
     * @param memberOpenidRef 第三方授权关系信息
     * @return 结果
     */
	public int insertMemberOpenidRef(MemberOpenidRef memberOpenidRef);
	
	/**
     * 修改第三方授权关系
     * 
     * @param memberOpenidRef 第三方授权关系信息
     * @return 结果
     */
	public int updateMemberOpenidRef(MemberOpenidRef memberOpenidRef);
		
	/**
     * 删除第三方授权关系信息
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	public int deleteMemberOpenidRefByIds(String ids);
	
}
