package com.ruoyi.project.cms.downloadRecords.mapper;

import com.ruoyi.project.cms.downloadRecords.domain.DownloadRecords;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 下载记录 数据层
 * 
 * @author shiling_deng
 * @date 2019-07-31
 */
public interface DownloadRecordsMapper 
{
	/**
     * 查询下载记录信息
     * 
     * @param id 下载记录ID
     * @return 下载记录信息
     */
	public DownloadRecords selectDownloadRecordsById(String id);

	DownloadRecords checkIsDown(DownloadRecords downloadRecords);
	
	/**
     * 查询下载记录列表
     * 
     * @param downloadRecords 下载记录信息
     * @return 下载记录集合
     */
	public List<DownloadRecords> selectDownloadRecordsList(DownloadRecords downloadRecords);

	public List<DownloadRecords> getLaterDowns(Integer pageSize);

	/**
	 * 迁移账号
	 * @param newMemberId
	 * @param oldMemberId
	 * @return
	 */
	int removalMember(@Param("oldMemberId") String oldMemberId, @Param("newMemberId") String newMemberId);
	
	/**
     * 新增下载记录
     * 
     * @param downloadRecords 下载记录信息
     * @return 结果
     */
	public int insertDownloadRecords(DownloadRecords downloadRecords);
	
	/**
     * 修改下载记录
     * 
     * @param downloadRecords 下载记录信息
     * @return 结果
     */
	public int updateDownloadRecords(DownloadRecords downloadRecords);
	
	/**
     * 删除下载记录
     * 
     * @param id 下载记录ID
     * @return 结果
     */
	public int deleteDownloadRecordsById(String id);
	
	/**
     * 批量删除下载记录
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	public int deleteDownloadRecordsByIds(String[] ids);
	
}