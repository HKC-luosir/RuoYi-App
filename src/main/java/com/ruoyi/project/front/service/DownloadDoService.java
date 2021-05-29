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
import java.util.Objects;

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
    @Transactional(rollbackFor = Exception.class)
    public boolean downloadDo(Member currentMember, ProjectSource projectSource, String skyDrivePath, String redisKey, HttpServletRequest request) {
        boolean downResult = false;
        DownloadRecords downloadRecords = new DownloadRecords();
        downloadRecords.setId(IdGenUtil.UUID());
        downloadRecords.setMemberId(currentMember.getId());
        downloadRecords.setTableName("cms_project_source");
        downloadRecords.setTableId(projectSource.getId());
        downloadRecords.setDownloadUrl(skyDrivePath);
        downloadRecords.setDownTime(new Date());
        downloadRecords.setRemark(projectSource.getTitle());
        DownloadRecords checkIsDown = downloadRecordsMapper.checkIsDown(downloadRecords);
        if (checkIsDown != null) {
            checkIsDown.setDownloadUrl(downloadRecords.getDownloadUrl());
            checkIsDown.setDownTime(new Date());
            downloadRecordsMapper.updateDownloadRecords(checkIsDown);
            downResult = true;
        } else {
            boolean hasVipDown = false;
            Object object = redisUtil.get(redisKey);
            if (Objects.nonNull(object)) {
                hasVipDown = true;
            }
            if (currentMember.getFreeDowns() > 0) {
                MemberSorcesChange memberSorcesChange = new MemberSorcesChange();
                memberSorcesChange.setMemberId(currentMember.getId());
                memberSorcesChange.setOldSources(currentMember.getSources());
                memberSorcesChange.setChangeSources(0);
                memberSorcesChange.setLaterSources(currentMember.getSources());
                memberSorcesChange.setChangeTime(new Date());
                memberSorcesChange.setRemark("使用免费次数下载源码《" + projectSource.getTitle() + "》");
                memberSorcesChange.setId(IdGenUtil.UUID());
                memberSorcesChangeMapper.insertMemberSorcesChange(memberSorcesChange);
                // 更新免费次数
                currentMember.setFreeDowns(currentMember.getFreeDowns() - 1);
                memberMapper.updateMember(currentMember);
                request.getSession().setAttribute("member", currentMember);
                downResult = true;
            } else if ("1".equals(currentMember.getGrade()) && "1".equals(projectSource.getIsVipFree()) && !hasVipDown) {
                //如果是会员免费并且是会员并且还没有使用过会员下载次数
                MemberSorcesChange memberSorcesChange = new MemberSorcesChange();
                memberSorcesChange.setMemberId(currentMember.getId());
                memberSorcesChange.setOldSources(currentMember.getSources());
                memberSorcesChange.setChangeSources(0);
                memberSorcesChange.setLaterSources(currentMember.getSources());
                memberSorcesChange.setChangeTime(new Date());
                memberSorcesChange.setRemark("使用会员身份下载VIP免费源码《" + projectSource.getTitle() + "》");
                memberSorcesChange.setId(IdGenUtil.UUID());
                memberSorcesChangeMapper.insertMemberSorcesChange(memberSorcesChange);
                redisUtil.set(redisKey, 1, 60 * 60 * 24);//一天时间
                downResult = true;
            } else if ("1".equals(currentMember.getGrade()) && ("2".equals(projectSource.getIsVipFree()) || (hasVipDown && "1".equals(projectSource.getIsVipFree())))) {
                // 半价资源 会员积分X2大于 资源积分允许下载
                if (currentMember.getSources() * 2 > projectSource.getDownloadIntegral()) {
                    // 更新下载会员积分
                    MemberSorcesChange memberSorcesChange = new MemberSorcesChange();
                    memberSorcesChange.setId(IdGenUtil.UUID());
                    memberSorcesChange.setMemberId(currentMember.getId());
                    memberSorcesChange.setOldSources(currentMember.getSources());
                    memberSorcesChange.setChangeTime(new Date());
                    memberSorcesChange.setChangeSources(0 - projectSource.getDownloadIntegral() / 2);
                    memberSorcesChange.setLaterSources(currentMember.getSources() - projectSource.getDownloadIntegral() / 2);
                    memberSorcesChange.setRemark("使用会员身份下载半价下载资源《" + projectSource.getTitle() + "》扣除积分。");
                    //更新积分
                    currentMember.setSources(memberSorcesChange.getLaterSources());
                    memberSorcesChangeMapper.insertMemberSorcesChange(memberSorcesChange);
                    memberMapper.updateMember(currentMember);
                    //更新缓存
                    request.getSession().setAttribute("member", currentMember);
                    // 更新上传会员积分
                    // 更新被下载用户积分
                    String memberId = projectSource.getMemberId();
                    if (StringUtils.isNotEmpty(memberId)) {
                        Member member = memberMapper.selectMemberById(memberId);
                        MemberSorcesChange uploadMemberChange = new MemberSorcesChange();
                        uploadMemberChange.setId(IdGenUtil.UUID());
                        uploadMemberChange.setMemberId(member.getId());
                        uploadMemberChange.setOldSources(member.getSources());
                        uploadMemberChange.setChangeTime(new Date());
                        uploadMemberChange.setChangeSources(projectSource.getDownloadIntegral() / 2);
                        uploadMemberChange.setLaterSources(member.getSources() + projectSource.getDownloadIntegral() / 2);
                        uploadMemberChange.setRemark("用户‘" + currentMember.getUsername() + "’下载了您上传的VIP半价资源《" + projectSource.getTitle() + "》。");
                        member.setSources(member.getSources() + projectSource.getDownloadIntegral());
                        memberSorcesChangeMapper.insertMemberSorcesChange(uploadMemberChange);
                        memberMapper.updateMember(member);
                    }
                    downResult = true;
                }
            } else if ("0".equals(currentMember.getGrade()) || "0".equals(projectSource.getIsVipFree())) {
                // 全积分下载
                if (currentMember.getSources() > projectSource.getDownloadIntegral()) {
                    // 更新下载会员积分
                    MemberSorcesChange memberSorcesChange = new MemberSorcesChange();
                    memberSorcesChange.setId(IdGenUtil.UUID());
                    memberSorcesChange.setMemberId(currentMember.getId());
                    memberSorcesChange.setOldSources(currentMember.getSources());
                    memberSorcesChange.setChangeTime(new Date());
                    memberSorcesChange.setChangeSources(0 - projectSource.getDownloadIntegral());
                    memberSorcesChange.setLaterSources(currentMember.getSources() - projectSource.getDownloadIntegral());
                    memberSorcesChange.setRemark("下载资源《" + projectSource.getTitle() + "》扣除积分。");
                    //更新积分
                    currentMember.setSources(memberSorcesChange.getLaterSources());
                    memberSorcesChangeMapper.insertMemberSorcesChange(memberSorcesChange);
                    memberMapper.updateMember(currentMember);
                    //更新缓存
                    request.getSession().setAttribute("member", currentMember);
                    // 更新上传会员积分
                    // 更新被下载用户积分
                    String memberId = projectSource.getMemberId();
                    if (StringUtils.isNotEmpty(memberId)) {
                        Member member = memberMapper.selectMemberById(memberId);
                        MemberSorcesChange uploadMemberChange = new MemberSorcesChange();
                        uploadMemberChange.setId(IdGenUtil.UUID());
                        uploadMemberChange.setMemberId(member.getId());
                        uploadMemberChange.setOldSources(member.getSources());
                        uploadMemberChange.setChangeTime(new Date());
                        uploadMemberChange.setChangeSources(projectSource.getDownloadIntegral());
                        uploadMemberChange.setLaterSources(member.getSources() + projectSource.getDownloadIntegral());
                        uploadMemberChange.setRemark("用户‘" + currentMember.getUsername() + "’下载了您上传的VIP资源《" + projectSource.getTitle() + "》。");
                        member.setSources(member.getSources() + projectSource.getDownloadIntegral());
                        memberSorcesChangeMapper.insertMemberSorcesChange(uploadMemberChange);
                        memberMapper.updateMember(member);
                    }
                    downResult = true;
                }
            }
            if (downResult) {
                downloadRecordsMapper.insertDownloadRecords(downloadRecords);
            }
        }
        return downResult;
    }
}
