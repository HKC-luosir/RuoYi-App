package com.ruoyi.project.system.user.controller;

import java.util.*;

import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.redis.RedisUtil;
import com.ruoyi.project.cms.downloadRecords.domain.DownloadRecords;
import com.ruoyi.project.cms.downloadRecords.service.IDownloadRecordsService;
import com.ruoyi.project.cms.member.domain.Member;
import com.ruoyi.project.cms.member.service.IMemberService;
import com.ruoyi.project.cms.projectSource.domain.ProjectSource;
import com.ruoyi.project.cms.projectSource.service.IProjectSourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import com.ruoyi.framework.config.RuoYiConfig;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.project.system.config.service.IConfigService;
import com.ruoyi.project.system.menu.domain.Menu;
import com.ruoyi.project.system.menu.service.IMenuService;
import com.ruoyi.project.system.user.domain.User;

/**
 * 首页 业务处理
 * 
 * @author ruoyi
 */
@Controller
public class IndexController extends BaseController
{
    @Autowired
    private IMenuService menuService;

    @Autowired
    private IConfigService configService;

    @Autowired
    private IMemberService memberService;
    @Autowired
    private IProjectSourceService projectSourceService;
    @Autowired
    private IDownloadRecordsService downloadRecordsService;

    @Autowired
    private RuoYiConfig ruoYiConfig;

    @Autowired
    private RedisUtil redisUtil;

    // 系统首页
    @GetMapping("/index")
    public String index(ModelMap mmap)
    {
        // 取身份信息
        User user = getSysUser();
        // 根据用户id取出菜单
        List<Menu> menus = menuService.selectMenusByUser(user);
        mmap.put("menus", menus);
        mmap.put("user", user);
        mmap.put("sideTheme", configService.selectConfigByKey("sys.index.sideTheme"));
        mmap.put("skinName", configService.selectConfigByKey("sys.index.skinName"));
        mmap.put("copyrightYear", ruoYiConfig.getCopyrightYear());
        mmap.put("demoEnabled", ruoYiConfig.isDemoEnabled());
        return "index";
    }

    // 切换主题
    @GetMapping("/system/switchSkin")
    public String switchSkin(ModelMap mmap)
    {
        return "skin";
    }

    // 系统介绍
    @GetMapping("/system/main")
    public String main(ModelMap mmap)
    {
        mmap.put("version", ruoYiConfig.getVersion());
        Map<String,Object> map = new HashMap();
        //统计注册人数
        map.put("querys","regit_time");
        /*List<Member> members = memberService.countRegit(map);//later_login_time
        List<String> regitTimeList = new ArrayList<>();
        List<Integer> totalRegits = new ArrayList<>();
        for (Member member : members) {
            regitTimeList.add(member.getActCode());
            totalRegits.add(member.getFreeDowns());
        }
        mmap.put("objects",regitTimeList.toArray());
        mmap.put("totalRegits", totalRegits.toArray());
        //统计登录人数
        map.put("querys","later_login_time");
        List<Member> loginsList = memberService.countRegit(map);//later_login_time
        List<Integer> logins = new ArrayList<>();
        for (Member member : loginsList) {
            logins.add(member.getFreeDowns());
        }
        mmap.put("logins", logins.toArray());*/
        // 查出最近30天的访问量
        Map<Object, Object> webCount = redisUtil.hmget("webCount");
        webCount.remove("total");
        TreeMap<Object, Object> treeMap = new TreeMap<Object, Object>(new Comparator<Object>() {
            @Override
            public int compare(Object o1, Object o2) {
                return String.valueOf(o2).compareTo(String.valueOf(o1));
            }
        });
        treeMap.putAll(webCount);
        int length = 31;
        Integer webLooks[] = new Integer[length];
        for (Map.Entry<Object, Object> entry : treeMap.entrySet()) {
            length --;
            if (length < 0) {
                break;
            }
            webLooks[length] = Integer.valueOf(String.valueOf(entry.getValue()));
        }
        mmap.put("webLooks", webLooks);

        //查出最近n天下载数据
        List<ProjectSource> projectSources = projectSourceService.countDownloads(30);
        mmap.put("downsPro",projectSources);
        //查出最近n条下载记录
        List<DownloadRecords> laterDowns = downloadRecordsService.getLaterDowns(12);
        mmap.put("laterDowns",laterDowns);

        //获取今日推送的数据
        Object hget = redisUtil.hget("push-url-results", DateUtils.dateTime());
        if (Objects.nonNull(hget)){
            mmap.put("pushNum",Integer.valueOf(hget.toString()));
        }else {
            mmap.put("pushNum",0);
        }

        return "main";
    }
}
