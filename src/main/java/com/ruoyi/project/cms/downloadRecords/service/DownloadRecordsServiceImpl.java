package com.ruoyi.project.cms.downloadRecords.service;

import com.ruoyi.common.utils.text.Convert;
import com.ruoyi.project.cms.downloadRecords.domain.DownloadRecords;
import com.ruoyi.project.cms.downloadRecords.mapper.DownloadRecordsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 下载记录 服务层实现
 * 
 * @author shiling_deng
 * @date 2019-07-31
 */
@Service
public class DownloadRecordsServiceImpl implements IDownloadRecordsService 
{
	@Autowired
	private DownloadRecordsMapper downloadRecordsMapper;

	/**
     * 查询下载记录信息
     * 
     * @param id 下载记录ID
     * @return 下载记录信息
     */
    @Override
	public DownloadRecords selectDownloadRecordsById(String id)
	{
	    return downloadRecordsMapper.selectDownloadRecordsById(id);
	}
	
	/**
     * 查询下载记录列表
     * 
     * @param downloadRecords 下载记录信息
     * @return 下载记录集合
     */
	@Override
	public List<DownloadRecords> selectDownloadRecordsList(DownloadRecords downloadRecords)
	{
	    return downloadRecordsMapper.selectDownloadRecordsList(downloadRecords);
	}

	public List<DownloadRecords> getLaterDowns(Integer pageSize){
		return downloadRecordsMapper.getLaterDowns(pageSize);
	}
	
    /**
     * 新增下载记录
     * 
     * @param downloadRecords 下载记录信息
     * @return 结果
     */
	@Override
	public int insertDownloadRecords(DownloadRecords downloadRecords)
	{
	    return downloadRecordsMapper.insertDownloadRecords(downloadRecords);
	}
	
	/**
     * 修改下载记录
     * 
     * @param downloadRecords 下载记录信息
     * @return 结果
     */
	@Override
	public int updateDownloadRecords(DownloadRecords downloadRecords)
	{
	    return downloadRecordsMapper.updateDownloadRecords(downloadRecords);
	}

	/**
     * 删除下载记录对象
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	@Override
	public int deleteDownloadRecordsByIds(String ids)
	{
		return downloadRecordsMapper.deleteDownloadRecordsByIds(Convert.toStrArray(ids));
	}
	
}
