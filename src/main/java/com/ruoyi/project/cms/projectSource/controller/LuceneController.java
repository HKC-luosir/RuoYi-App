package com.ruoyi.project.cms.projectSource.controller;

import com.ruoyi.project.cms.lucene.ArticleIndex;
import com.ruoyi.project.cms.projectSource.domain.ProjectSource;
import com.ruoyi.project.cms.projectSource.service.IProjectSourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * Lucene 全文索引请求处理类
 */

@Controller
@RequestMapping("/lucene")
public class LuceneController {

    @Autowired
    IProjectSourceService projectSourceService;
    @Autowired
    ArticleIndex articleIndex;

    @ResponseBody
    @RequestMapping("/genIndex")
    public String genIndex(){
        List<ProjectSource> projectSources = projectSourceService.selectProjectSourceList(new ProjectSource());
        for (ProjectSource projectSource : projectSources) {
            ProjectSource projectSource1 = projectSourceService.selectProjectSourceById(projectSource.getId());
            projectSource.setFuctionContent(projectSource1.getFuctionContent());
        }
        articleIndex.addIndexAll(projectSources);
        return "success";
    }

}
