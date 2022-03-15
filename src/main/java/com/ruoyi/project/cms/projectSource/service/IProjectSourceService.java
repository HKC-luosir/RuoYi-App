package com.ruoyi.project.cms.projectSource.service;

import com.ruoyi.project.cms.projectSource.domain.ProjectSource;
import com.ruoyi.project.front.api.dto.ProjectVO;

import java.util.List;

/**
 * 项目源码 服务层
 * 
 * @author shiling_deng
 * @date 2019-07-25
 */
public interface IProjectSourceService 
{
	/**
     * 查询项目源码信息
     * 
     * @param id 项目源码ID
     * @return 项目源码信息
     */
	public ProjectSource selectProjectSourceById(String id);
	
	
	public ProjectSource downloadPro(String id);

	List<ProjectVO> getIndexProjects();
	/**
     * 查询项目源码列表
     * 
     * @param projectSource 项目源码信息
     * @return 项目源码集合
     */
	public List<ProjectSource> selectProjectSourceList(ProjectSource projectSource);

	public List<ProjectSource> countDownloads(Integer days);

	List<String> baiduPost();
	
	/**
     * 新增项目源码
     * 
     * @param projectSource 项目源码信息
     * @return 结果
     */
	public int insertProjectSource(ProjectSource projectSource);
	
	/**
     * 修改项目源码
     * 
     * @param projectSource 项目源码信息
     * @return 结果
     */
	public int updateProjectSource(ProjectSource projectSource);

	int updateLookNum(ProjectSource projectSource);
		
	/**
     * 删除项目源码信息
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	public int deleteProjectSourceByIds(String ids);


	public int getCountByAudit();


	// 爬虫的两个方法start
	List<ProjectSource> findList();

	int updateStaus(String id);
	// 爬虫的两个方法end


}
