package com.ruoyi.project.cms.projectSource.mapper;

import com.ruoyi.project.cms.projectSource.domain.ProjectSource;
import com.ruoyi.project.front.api.dto.ProjectDetailVO;
import com.ruoyi.project.front.api.dto.ProjectVO;
import com.ruoyi.project.front.api.dto.ProjectsDTO;

import java.util.List;

/**
 * 项目源码 数据层
 * 
 * @author shiling_deng
 * @date 2019-07-25
 */
public interface ProjectSourceMapper 
{
	/**
     * 查询项目源码信息
     * 
     * @param id 项目源码ID
     * @return 项目源码信息
     */
	public ProjectSource selectProjectSourceById(String id);
	
	/**
	 * 下载资源
	 * @param id
	 * @return
	 */
	public ProjectSource downloadPro(String id);

	/**
	 * 获取首页推荐数据
	 * @return
	 */
	List<ProjectVO> getIndexProjects();

	/**
	 * 前端条件查询
	 * @param projectsDTO
	 * @return
	 */
	List<ProjectVO> selectFrontDatas(ProjectsDTO projectsDTO);

	ProjectDetailVO getById(String id);
	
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
	
	/**
     * 删除项目源码
     * 
     * @param id 项目源码ID
     * @return 结果
     */
	public int deleteProjectSourceById(String id);
	
	/**
     * 批量删除项目源码
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	public int deleteProjectSourceByIds(String[] ids);


	public int getCountByAudit();
	
}