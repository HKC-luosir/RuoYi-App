package com.ruoyi.project.front.api.service;

import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.ruoyi.common.utils.IdGenUtil;
import com.ruoyi.common.utils.JwtUtil;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.redis.RedisUtil;
import com.ruoyi.project.cms.comment.domain.Comment;
import com.ruoyi.project.cms.comment.mapper.CommentMapper;
import com.ruoyi.project.cms.projectSource.domain.ProjectSource;
import com.ruoyi.project.cms.projectSource.domain.ProjectType;
import com.ruoyi.project.cms.projectSource.mapper.ProjectSourceMapper;
import com.ruoyi.project.cms.projectSource.service.IProjectSourceService;
import com.ruoyi.project.cms.projectSource.service.IProjectTypeService;
import com.ruoyi.project.front.api.dto.*;
import com.ruoyi.project.front.utils.CacheUtil;
import com.ruoyi.project.front.utils.MemberUtils;
import com.ruoyi.project.front.utils.RedisKeyUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 项目源码 服务层
 * 
 * @author shiling_deng
 * @date 2019-07-25
 */
@Service("projectSource")
public class ProjectSourceService{
	
	@Autowired
	IProjectSourceService projectSourceService;
	@Autowired
	IProjectTypeService projectTypeService;
	@Autowired
	CommentMapper commentMapper;
	@Autowired
	ProjectSourceMapper projectSourceMapper;

	@Autowired
	RedisUtil redisUtil;

	@Autowired
	CacheUtil cacheUtil;

	/**
	 * 分页获取数据
	 * @param projectsDTO
	 * @return
	 */
	public PageInfo<ProjectVO> getProjectSources(ProjectsDTO projectsDTO){
		PageHelper.startPage(projectsDTO.getPageNum(), projectsDTO.getPageSize());
		List<ProjectVO> selectProjectSourceList = projectSourceMapper.selectFrontDatas(projectsDTO);
		PageInfo<ProjectVO> pageInfo = new PageInfo<>(selectProjectSourceList);
		return pageInfo;
	}

	/**
	 * 分页获取评论信息
	 * @param pageQueryDTO
	 * @return
	 */
	public PageResponseVO<CommentVO> getCommons(PageQueryDTO<String> pageQueryDTO){
		Comment comment = new Comment();
		comment.setTableId("cms_project_source");
		comment.setTableId(pageQueryDTO.getQueryParam());
		comment.setAuditType("1");
		PageHelper.startPage(pageQueryDTO.getPageNum(), pageQueryDTO.getPageSize(), "create_date desc");
		List<Comment> comments = commentMapper.selectCommentList(comment);
		List<CommentVO> list = Lists.newArrayList();
		comments.forEach(item -> {
			CommentVO commentVO = new CommentVO();
			BeanUtils.copyProperties(item, commentVO);
			list.add(commentVO);
		});
		PageInfo<CommentVO> pageInfo = new PageInfo<>(list);
		PageResponseVO<CommentVO> pageResponseVO = new PageResponseVO<>();
		BeanUtils.copyProperties(pageInfo, pageResponseVO);
		return pageResponseVO;
	}

	/**
	 * PC端 标签使用
	 * @param redisKey
	 * @param pageSize
	 * @param orderBy
	 * @return
	 */
	public List<ProjectSource> getProjectSources(String redisKey,Integer pageSize,String orderBy){
		String key = RedisKeyUtil.PRO_PREFIX+orderBy+":"+redisKey;

		//定义接收返回的数据集合
		List<ProjectSource> reList = new ArrayList<ProjectSource>();
		//先从缓存获取数据，缓存没有再从数据库获取数据
		Object object = redisUtil.get(key);
		if (object!=null) {
			reList = JSON.parseArray(object.toString(), ProjectSource.class);
		}else {
			ProjectSource querProjectSource = new ProjectSource();
			querProjectSource.setAuditType("1");
			PageHelper.startPage(1, pageSize,orderBy);
			List<ProjectSource> selectProjectSourceList = projectSourceService.selectProjectSourceList(querProjectSource);
			PageInfo<ProjectSource> pageInfo = new PageInfo<ProjectSource>(selectProjectSourceList);
			reList = pageInfo.getList();
			//将数据缓存2小时
			redisUtil.set(key, JSON.toJSONString(reList), 60*60*2);
		}
		return reList;
	}

	public ProjectDetailVO getById(String id, String accessToken) {
		ProjectDetailVO projectDetailVO = projectSourceMapper.getById(id);
		projectDetailVO.setLookNum(cacheUtil.cacheLooks(id));
		if (StringUtils.isNotBlank(accessToken) && JwtUtil.validateToken(accessToken)) {
			MemberInfoVO memberInfoVO = MemberUtils.currentMember(accessToken);
			if (Objects.nonNull(memberInfoVO)) {
				cacheUtil.cacheLooks(projectDetailVO.getId(), projectDetailVO.getTitle(), memberInfoVO.getId());
			}
		}
		return projectDetailVO;
	}

	public int getCountByAudit(){
		return projectSourceService.getCountByAudit();
	}

	/**
	 * 获取评论待审核数据
	 * @return
	 */
	public int getCommentAuditsNeeds(){
		return commentMapper.getAuditsNeeds();
	}

	/**
	 * 获取所有的父级类目 头部展示
	 * @return
	 */
	public List<ProjectType> getTypes(long parentId){
		ProjectType projectType = new ProjectType();
		projectType.setParentId(parentId);
		projectType.setIsTop("Y");
		List<ProjectType> projectTypes = projectTypeService.selectProjectTypeList(projectType);
		return projectTypes;
	}

	public String getTypeName(long id){
		ProjectType projectType = projectTypeService.selectProjectTypeById(id);
		String name = projectTypeService.selectProjectTypeById(projectType.getParentId()).getName();
		return name;
	}

	/**
	 * 获取推荐文章
	 * @param pageSize
	 * @param orderBy
	 * @return
	 */
	public List<ProjectSource> getRecommend(long projectType,Integer pageSize,String orderBy){
		String key = RedisKeyUtil.PRO_PREFIX+"recommend_"+projectType+pageSize+":" +orderBy;
		//定义接收返回的数据集合
		List<ProjectSource> reList = new ArrayList<ProjectSource>();
		//先从缓存获取数据，缓存没有再从数据库获取数据
		Object object = redisUtil.get(key);
		if (object!=null) {
			reList = JSON.parseArray(object.toString(), ProjectSource.class);
		}else {
			ProjectSource querProjectSource = new ProjectSource();
			querProjectSource.setProjectType(projectType);
			querProjectSource.setAuditType("1");
			querProjectSource.setIsRecommend("Y"); //只查询推荐的
			PageHelper.startPage(1, pageSize,orderBy);
			List<ProjectSource> selectProjectSourceList = projectSourceService.selectProjectSourceList(querProjectSource);
			PageInfo<ProjectSource> pageInfo = new PageInfo<ProjectSource>(selectProjectSourceList);
			reList = pageInfo.getList();
			//将数据缓存2小时
			redisUtil.set(key, JSON.toJSONString(reList), 60*60*2);
		}
		return reList;
	}

	public List<ProjectVO> getIndexProjects(){
		String key = RedisKeyUtil.PRO_PREFIX+"recommend_index";
		//定义接收返回的数据集合
		List<ProjectVO> reList = new ArrayList<ProjectVO>();
		//先从缓存获取数据，缓存没有再从数据库获取数据
		Object object = redisUtil.get(key);
		if (object!=null) {
			reList = JSON.parseArray(object.toString(), ProjectVO.class);
		}else {
			reList = projectSourceService.getIndexProjects();
			//将数据缓存2小时
			redisUtil.set(key, JSON.toJSONString(reList), 60*60*2);
		}
		return reList;
	}

	public CommentVO addComment(Comment comment) {
		comment.setId(IdGenUtil.snowflakeId());
		comment.setTableName("cms_project_source");
		commentMapper.insertComment(comment);
		CommentVO commentVO = new CommentVO();
		BeanUtils.copyProperties(comment, commentVO);
		return commentVO;
	}
}
