package com.ruoyi.project.front.api.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.xiaoymin.knife4j.annotations.DynamicParameter;
import com.github.xiaoymin.knife4j.annotations.DynamicResponseParameters;
import com.ruoyi.project.cms.projectSource.domain.ProjectSource;
import com.ruoyi.project.cms.projectSource.service.IProjectSourceService;
import com.ruoyi.project.cms.projectSource.service.IProjectTypeService;
import com.ruoyi.project.front.api.controller.common.BaseRespone;
import com.ruoyi.project.cms.adHref.domain.AdHref;
import com.ruoyi.project.cms.adHref.service.IAdHrefService;
import com.ruoyi.project.front.api.dto.AdsVO;
import com.ruoyi.project.front.api.service.ProjectSourceService;
import io.swagger.annotations.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.naming.Name;
import java.util.List;

/**
 * @author 86150
 */
@Api(tags = "APP首页")
@RestController
@CrossOrigin
@RequestMapping("/api/index")
public class ApiController {

    @Autowired
    IAdHrefService adHrefService;

    @Autowired
    ProjectSourceService projectSourceService;
    @Autowired
    IProjectSourceService projectService;
    @Autowired
    IProjectTypeService projectTypeService;

    @GetMapping("/ads/{type}")
    @ApiOperation(value = "获取AD数据")
    @ApiImplicitParam(name = "type", value = "广告类型")
    public BaseRespone<List> getIndexImages(@PathVariable("type") String type){
        try {
            List<AdsVO> adHrefs = adHrefService.getAdsByType(type);
            return new BaseRespone().SUCCESS(adHrefs);
        } catch (Exception e) {
            e.printStackTrace();
            return new BaseRespone().ERROR();
        }
    }

    @GetMapping("/get/project/{pageSize}/{orderBy}")
    public BaseRespone<List> getProjects(@PathVariable("pageSize") Integer pageSize,@PathVariable("orderBy") String orderBy ){
        try {
            return new BaseRespone().SUCCESS(projectSourceService.getProjectSources("mobile",pageSize,orderBy));
        } catch (Exception e) {
            e.printStackTrace();
            return new BaseRespone().ERROR();
        }
    }


    @PostMapping("/get/project/{pageNo}/{pageSize}")
    public BaseRespone<PageInfo> getProjects(@PathVariable("pageNo") Integer pageNo,@PathVariable("pageSize") Integer pageSize,@RequestBody ProjectSource projectSource){
        try {
            if (projectSource == null) {
                projectSource = new ProjectSource();
            }
            projectSource.setAuditType("1");
            PageHelper.startPage(pageNo, pageSize);
            List<ProjectSource> selectProjectSourceList = projectService.selectProjectSourceList(projectSource);
            PageInfo<ProjectSource> pageInfo = new PageInfo<ProjectSource>(selectProjectSourceList);
            return new BaseRespone().SUCCESS(pageInfo);
        } catch (Exception e) {
            e.printStackTrace();
            return new BaseRespone().ERROR();
        }
    }

    @GetMapping("/get/project/{id}")
    public BaseRespone<ProjectSource> getProjects(@PathVariable("id") String id){
        try {
            return new BaseRespone<>(projectService.selectProjectSourceById(id));
        } catch (Exception e) {
            e.printStackTrace();
            return new BaseRespone().ERROR();
        }
    }



}
