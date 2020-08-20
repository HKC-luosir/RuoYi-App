package com.ruoyi.project.front.service;

import com.ruoyi.common.utils.IdGenUtil;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.redis.RedisUtil;
import com.ruoyi.project.cms.downloadRecords.domain.DownloadRecords;
import com.ruoyi.project.cms.downloadRecords.mapper.DownloadRecordsMapper;
import com.ruoyi.project.cms.member.domain.Member;
import com.ruoyi.project.cms.member.mapper.MemberMapper;
import com.ruoyi.project.cms.memberSorcesChange.domain.MemberSorcesChange;
import com.ruoyi.project.cms.memberSorcesChange.mapper.MemberSorcesChangeMapper;
import com.ruoyi.project.cms.projectSource.domain.ProjectSource;
import com.ruoyi.project.cms.projectSource.mapper.ProjectSourceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;

@Service
public class DownloadDoService {

    @Autowired
    private DownloadRecordsMapper downloadRecordsMapper;
    @Autowired
    private ProjectSourceMapper projectSourceMapper;
    @Autowired
    private MemberSorcesChangeMapper memberSorcesChangeMapper;
    @Autowired
    private MemberMapper memberMapper;
    @Autowired
    private RedisUtil redisUtil;

    /**
     * 下载业务逻辑处理
     */
    @Transactional
    public void downloadDo(Member currentMember, ProjectSource projectSource, String skyDrivePath, boolean flag, String redisKey, HttpServletRequest request){
        // 添加下载记录
        DownloadRecords downloadRecords = new DownloadRecords();
        downloadRecords.setId(IdGenUtil.UUID());
        downloadRecords.setMemberId(currentMember.getId());
        downloadRecords.setTableName("cms_project_source");
        downloadRecords.setTableId(projectSource.getId());
        downloadRecords.setDownloadUrl(skyDrivePath);
        downloadRecords.setDownTime(new Date());
        downloadRecords.setRemark(projectSource.getTitle());
        DownloadRecords checkIsDown = downloadRecordsMapper.checkIsDown(downloadRecords);
        if (checkIsDown!=null){
            checkIsDown.setDownloadUrl(downloadRecords.getDownloadUrl());
            checkIsDown.setDownTime(new Date());
            downloadRecordsMapper.updateDownloadRecords(checkIsDown);
        }else {
            downloadRecordsMapper.insertDownloadRecords(downloadRecords);
            //更新下载量
            projectSource.setDownloads(projectSource.getDownloads() + 1);
            projectSourceMapper.updateProjectSource(projectSource);

            if (!flag) {
                MemberSorcesChange memberSorcesChange = new MemberSorcesChange();
                memberSorcesChange.setId(IdGenUtil.UUID());
                memberSorcesChange.setMemberId(currentMember.getId());
                memberSorcesChange.setOldSources(currentMember.getSources());
                memberSorcesChange.setChangeTime(new Date());
                // 不是会员 更新积分
                if (currentMember.getFreeDowns() > 0) {
                    // 下发通知
                    memberSorcesChange.setChangeSources(0);
                    memberSorcesChange.setLaterSources(currentMember.getSources());
                    memberSorcesChange.setRemark("使用免费下载次数下载《" + projectSource.getTitle() + "》源码，消耗一次免费下载次数。");
                    //更新免费下载次数
                    currentMember.setFreeDowns(currentMember.getFreeDowns() - 1);

                } else {//积分下载
                    // 下发通知
                    memberSorcesChange.setChangeSources(0 - projectSource.getDownloadIntegral());
                    memberSorcesChange.setLaterSources(currentMember.getSources() - projectSource.getDownloadIntegral());
                    memberSorcesChange.setRemark("下载《" + projectSource.getTitle() + "》源码时扣除积分。");
                    //更新积分
                    currentMember.setSources(currentMember.getSources() - projectSource.getDownloadIntegral());
                }
                memberSorcesChangeMapper.insertMemberSorcesChange(memberSorcesChange);
                memberMapper.updateMember(currentMember);
                //更新缓存
                request.getSession().setAttribute("member", currentMember);
            } else {
                MemberSorcesChange memberSorcesChange = new MemberSorcesChange();
                memberSorcesChange.setMemberId(currentMember.getId());
                memberSorcesChange.setOldSources(currentMember.getSources());
                memberSorcesChange.setChangeSources(0);
                memberSorcesChange.setLaterSources(currentMember.getSources());
                memberSorcesChange.setChangeTime(new Date());
                memberSorcesChange.setRemark("使用会员身份下载《" + projectSource.getTitle() + "》源码。");
                memberSorcesChange.setId(IdGenUtil.UUID());
                memberSorcesChangeMapper.insertMemberSorcesChange(memberSorcesChange);
                redisUtil.set(redisKey, 1, 60 * 60 * 24);//一天时间
            }
            // 更新被下载用户积分
            String memberId = projectSource.getMemberId();
            if (StringUtils.isNotEmpty(memberId)){
                Member member = memberMapper.selectMemberById(memberId);
                MemberSorcesChange memberSorcesChange = new MemberSorcesChange();
                memberSorcesChange.setId(IdGenUtil.UUID());
                memberSorcesChange.setMemberId(member.getId());
                memberSorcesChange.setOldSources(member.getSources());
                memberSorcesChange.setChangeTime(new Date());
                memberSorcesChange.setChangeSources(projectSource.getDownloadIntegral());
                memberSorcesChange.setLaterSources(member.getSources() + projectSource.getDownloadIntegral());
                memberSorcesChange.setRemark("用户‘"+currentMember.getUsername()+"’下载了您上传的《" + projectSource.getTitle() + "》。");
                member.setSources(member.getSources() + projectSource.getDownloadIntegral());
                memberSorcesChangeMapper.insertMemberSorcesChange(memberSorcesChange);
                memberMapper.updateMember(member);
            }
        }

    }
}
