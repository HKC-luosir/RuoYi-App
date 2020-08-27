package com.ruoyi.project.cms.projectSource.service;

import com.alibaba.fastjson.JSON;
import com.ruoyi.common.utils.IdGenUtil;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.redis.RedisUtil;
import com.ruoyi.common.utils.text.Convert;
import com.ruoyi.project.cms.comment.domain.Comment;
import com.ruoyi.project.cms.comment.mapper.CommentMapper;
import com.ruoyi.project.cms.lucene.ArticleIndex;
import com.ruoyi.project.cms.member.domain.Member;
import com.ruoyi.project.cms.member.mapper.MemberMapper;
import com.ruoyi.project.cms.projectSource.domain.ProjectSource;
import com.ruoyi.project.cms.projectSource.mapper.PaChongMapper;
import com.ruoyi.project.cms.projectSource.mapper.ProjectSourceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 项目源码 服务层实现
 *
 * @author shiling_deng
 * @date 2019-07-25
 */
@Service
public class ProjectSourceServiceImpl implements IProjectSourceService {
    @Autowired
    private ProjectSourceMapper projectSourceMapper;
    @Autowired
    private MemberMapper memberMapper;
    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private ArticleIndex articleIndex;

    /**
     * 查询项目源码信息
     *
     * @param id 项目源码ID
     * @return 项目源码信息
     */
    @Override
    public ProjectSource selectProjectSourceById(String id) {
        return projectSourceMapper.selectProjectSourceById(id);
    }

    public ProjectSource downloadPro(String id) {
        return projectSourceMapper.downloadPro(id);
    }

    /**
     * 查询项目源码列表
     *
     * @param projectSource 项目源码信息
     * @return 项目源码集合
     */
    @Override
    public List<ProjectSource> selectProjectSourceList(ProjectSource projectSource) {
        return projectSourceMapper.selectProjectSourceList(projectSource);
    }

    public List<ProjectSource> countDownloads(Integer days){
        return projectSourceMapper.countDownloads(days);
    }

    @Override
    public List<String> baiduPost() {
        return projectSourceMapper.baiduPost();
    }

    /**
     * 新增项目源码
     *
     * @param projectSource 项目源码信息
     * @return 结果
     */
    @Override
    public int insertProjectSource(ProjectSource projectSource) {

        projectSource.setId(IdGenUtil.getRandomNumr());
        int result = projectSourceMapper.insertProjectSource(projectSource);
        if ("1".equals(projectSource.getAuditType())){
            // 发布状态的才添加搜索索引
            articleIndex.addIndex(projectSource);
        }

        return result;
    }

    /**
     * 修改项目源码
     *
     * @param projectSource 项目源码信息
     * @return 结果
     */
    @Override
    public int updateProjectSource(ProjectSource projectSource) {
		int result = projectSourceMapper.updateProjectSource(projectSource);
		articleIndex.deleteIndex(projectSource.getId());
		//如果审核通过 是会员提交的  更新会员的免费下载次数
		if ("1".equals(projectSource.getAuditType())){
			/*String memberId = projectSource.getMemberId();
			if (StringUtils.isNotEmpty(memberId)){
				Member member = memberMapper.selectMemberById(memberId);
				if (member!=null){
					member.setFreeDowns(member.getFreeDowns()+1);
					memberMapper.updateMember(member);
				}
			}*/
            articleIndex.updateIndex(projectSource);
		}
        //查出所有审核通过的评论
        Comment queryComment = new Comment();
        queryComment.setAuditType("1");
        queryComment.setTableName("cms_project_source");
        queryComment.setTableId(projectSource.getId());
        List<Comment> comments = commentMapper.selectCommentList(queryComment);
        //将记录缓存2小时
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("entity", JSON.toJSONString(projectSource));
        map.put("commonts", JSON.toJSONString(comments));
        redisUtil.hmset("projects:" + projectSource.getId(), map, 60 * 60 * 2);
        return result;
    }

    /**
     * 删除项目源码对象
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    public int deleteProjectSourceByIds(String ids) {
        String[] strings = Convert.toStrArray(ids);
        int result = projectSourceMapper.deleteProjectSourceByIds(strings);
        for (String string : strings) {
            articleIndex.deleteIndex(string);
        }
        return result;
    }

    @Override
    public int getCountByAudit(){
        return projectSourceMapper.getCountByAudit();
    }


    @Autowired
    PaChongMapper paChongMapper;

    @Override
    public List<ProjectSource> findList() {
        return paChongMapper.findList();
    }

    @Override
    public int updateStaus(String id) {
        return paChongMapper.updateStaus(id);
    }

}
