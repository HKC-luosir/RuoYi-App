package com.ruoyi.project.monitor.job.task;

import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.IdGenUtil;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.baidu.BaiduPost;
import com.ruoyi.common.utils.file.FileUtils;
import com.ruoyi.common.utils.html.HtmlStrUtil;
import com.ruoyi.common.utils.http.HttpUtils;
import com.ruoyi.common.utils.redis.RedisUtil;
import com.ruoyi.framework.config.RuoYiConfig;
import com.ruoyi.project.cms.member.domain.Member;
import com.ruoyi.project.cms.member.service.IMemberService;
import com.ruoyi.project.cms.projectSource.domain.ProjectSource;
import com.ruoyi.project.cms.projectSource.service.IProjectSourceService;
import com.ruoyi.project.system.config.service.IConfigService;
import com.ruoyi.project.system.notice.domain.Notice;
import com.ruoyi.project.system.notice.service.INoticeService;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Component("lookNumUpdateTask")
public class LookNumUpdateTask {

	private Logger logger = LoggerFactory.getLogger(LookNumUpdateTask.class);

	@Autowired
    RedisUtil redisUtil;
	@Autowired
    IProjectSourceService projectSourceService;
	@Autowired
    INoticeService noticeService;
	@Autowired
    RuoYiConfig ruoYiConfig;
	@Autowired
    IMemberService memberService;
	@Autowired
	IConfigService configService;
	@Autowired
	HttpUtils httpUtils;

	// 推送链接到百度
	public void pushUrls(){
		List<String> list = projectSourceService.baiduPost();
        Object[] objects = list.toArray();
        if (Objects.nonNull(objects)){
			String url = configService.selectConfigByKey("siteBaiduPostUrl");
			String jsons = BaiduPost.Post(url, objects);
			Object success = JSONObject.parseObject(jsons).get("success");
			if (success != null){
				redisUtil.hset("push-url-results", DateUtils.dateTime(),success.toString());
			}
		}
	}
	
	// 更新浏览量
	public void updateLookNum() {
		Map<Object, Object> hmget = redisUtil.hmget("lookNum:projects");
		for (Map.Entry<Object, Object> m : hmget.entrySet()) {
			String key = m.getKey().toString();
			String value = m.getValue().toString();
			ProjectSource projectSource = new ProjectSource();
			projectSource.setId(key);
			projectSource.setLookNum(Integer.valueOf(value));
			projectSourceService.updateLookNum(projectSource);
		}
		
		Map<Object, Object> noticeMap = redisUtil.hmget("lookNum:notice");
		for (Map.Entry<Object, Object> m : noticeMap.entrySet()) {
			String key = m.getKey().toString();
			String value = m.getValue().toString();
			Notice notice = new Notice();
			notice.setNoticeId(Long.valueOf(key));
			notice.setLookNum(Integer.valueOf(value));
			noticeService.updateNoticeLookNum(notice);
		}
	}

	// 同步爬虫到的数据
	public void syncArticle(){

		// 查出不能登录的账号
		List<Member> members = memberService.selectMemberForNotBind(new Member());
		CloseableHttpClient client = HttpClients.createDefault();
		PageHelper.startPage(1, IdGenUtil.getRandomInt(15));
		List<ProjectSource> list = projectSourceService.findList();
		PageInfo<ProjectSource> page = new PageInfo<ProjectSource>(list);
		for (ProjectSource projectSource : page.getList()) {
			String fuctionContent = projectSource.getFuctionContent();
			Document dom = Jsoup.parse(fuctionContent);
			Elements imgs = dom.getElementsByTag("img");
			for (Element img : imgs) {
				String oldPic = img.attr("src");
				String title = img.attr("alt");
				String src = "http://download.java1234.com/" + oldPic;
				String substring = src.substring(src.lastIndexOf("."));
				String filePath = ruoYiConfig.getProfile() + "temp/" + IdGenUtil.getRandomNumr() + substring;
				filePath = HttpUtils.downloadImg(src,client, filePath);
				MultipartFile multipartFile = FileUtils.getMulFileByPath(filePath,title);
				String url = configService.selectConfigByKey("siteImgServer")+"/upload/fileUpload";
				Map<String, Object> mapParm = new HashMap<String, Object>();
				mapParm.put("file", multipartFile.getResource());
				mapParm.put("appId",  configService.selectConfigByKey("siteImgAppId"));
				mapParm.put("appKey", configService.selectConfigByKey("siteImgAppKey"));
				mapParm.put("folderName", "pic"); //上传到爬虫同步专有目录
				String doPost = httpUtils.doPost(url, mapParm);

				JSONObject jsonObject = JSONObject.parseObject(doPost);
				if ("200".equals(jsonObject.get("code"))){
					JSONObject data = JSONObject.parseObject(jsonObject.get("data").toString());
					String imgUrl = configService.selectConfigByKey("siteImgServer") + data.get("filePath");
//					fuctionContent.replace(oldPic,imgUrl);
					img.attr("src",imgUrl);
				}

				FileUtils.deleteFile(filePath);

			}

			String body = dom.getElementsByTag("body").html();

			projectSource.setFuctionContent(body);

			this.setDefaultValue(projectSource);
			projectSource.setIsBlog("N");

			String title = projectSource.getTitle();
			long projectType = 19;
			if (title.contains("视频")){
				projectType = 7;
			}
			if (title.contains("PDF")){
				projectType = 5;
			}
			if (title.contains("前端") || title.contains("VUE") || title.contains("html")){
				projectType = 16;
			}
			String memberId = members.get(IdGenUtil.getRandomInt(members.size())).getId();
			Member member = memberService.selectMemberById(memberId);
			member.setLaterLoginTime(new Date());
			Integer activeValue = Objects.nonNull(member.getActiveValue()) ? member.getActiveValue() : 0;
			member.setActiveValue(activeValue +1);
			memberService.updateMember(member);// 模拟更新会员登录信息

			projectSource.setProjectType(projectType);
			projectSource.setProjectLable("资料下载,视频下载");
			projectSource.setIsCheck("N");
			projectSource.setDownloadIntegral(20);
			projectSource.setIsVipFree("Y");
			projectSource.setCreateDate(new Date());
			projectSource.setIsSys("N");
			projectSource.setAuditType("1");
			projectSource.setIsRecommend("N");
			projectSource.setDownloads(0);
			projectSource.setLookNum(IdGenUtil.getRandomInt(200));
			projectSource.setMemberId(memberId);
			String articleId = projectSource.getId();
			projectSourceService.insertProjectSource(projectSource);
			//更新
			projectSourceService.updateStaus(articleId);
			// 随机休眠多少秒

			try {
				Thread.sleep(Integer.toUnsignedLong(5000+ IdGenUtil.getRandomInt(1000*60*5)));
			} catch (InterruptedException e) {
				logger.error("sleep error ",e);
			}
		}

	}

	// 同步VIP用户信息是否过期
	public void suncMemberVIP(){
		long currentTime = new Date().getTime();
		Member queryMember = new Member();
		queryMember.setGrade("1");
		List<Member> members = memberService.selectMemberList(queryMember);
		members.forEach(member -> {
			Date arriveTime = member.getArriveTime();
			if (arriveTime!=null){
				long time = arriveTime.getTime();
				if (currentTime > time){
					member.setArriveTime(null);
					member.setGrade("0");
					memberService.updateMember(member);
				}
			}

		});
	}


	private void setDefaultValue(ProjectSource projectSource){
		if (StringUtils.isEmpty(projectSource.getMainPic())){
			List<String> imgStr = HtmlStrUtil.getImgStr(projectSource.getFuctionContent());
			if (imgStr.size()>0) {
				projectSource.setMainPic(imgStr.get(0));
			}else {
				projectSource.setMainPic("https://img.democxy.com/upload/image/default.jpg");
			}
		}
		if (StringUtils.isEmpty(projectSource.getProjectContent())) {

			String html2Text = HtmlStrUtil.stripHtml(projectSource.getFuctionContent());
//			String html2Text = HtmlStrUtil.Html2Text(projectSource.getFuctionContent());
			if (html2Text.length()<200) {
				projectSource.setProjectContent(html2Text);
			}else {
				projectSource.setProjectContent(html2Text.substring(0, 200));
			}
		}

		String isBlog = projectSource.getIsBlog();
		if ("Y".equals(isBlog)){
			// 如果是博客 初始化默认值
			projectSource.setIsVipFree("N");
			projectSource.setDownloadIntegral(0);
			projectSource.setIsCheck("N");
			projectSource.setSkyDrivePath("N");
			projectSource.setFileUrl("N");
		}
	}

}
