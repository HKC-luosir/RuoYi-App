package com.ruoyi.project.front.api.controller;

import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.xiaoymin.knife4j.annotations.DynamicParameter;
import com.github.xiaoymin.knife4j.annotations.DynamicResponseParameters;
import com.google.common.collect.Lists;
import com.ruoyi.project.cms.projectSource.domain.ProjectSource;
import com.ruoyi.project.cms.projectSource.service.IProjectSourceService;
import com.ruoyi.project.cms.projectSource.service.IProjectTypeService;
import com.ruoyi.project.front.api.controller.common.BaseRespone;
import com.ruoyi.project.cms.adHref.domain.AdHref;
import com.ruoyi.project.cms.adHref.service.IAdHrefService;
import com.ruoyi.project.front.api.dto.AdsVO;
import com.ruoyi.project.front.api.dto.ProjectDetailVO;
import com.ruoyi.project.front.api.dto.ProjectVO;
import com.ruoyi.project.front.api.dto.ProjectsDTO;
import com.ruoyi.project.front.api.service.ProjectSourceService;
import io.swagger.annotations.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.naming.Name;
import java.util.ArrayList;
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

    @ApiOperation(value = "首页-猜你喜欢")
    @GetMapping("/project/likes")
    public BaseRespone<List> yourLikes(){
        try {
            List<ProjectVO> indexProjects = projectSourceService.getIndexProjects();
            return new BaseRespone().SUCCESS(indexProjects);
        } catch (Exception e) {
            e.printStackTrace();
            return new BaseRespone().ERROR();
        }
    }

    @ApiOperation(value = "分页查询")
    @PostMapping("/project/page")
    public BaseRespone<List> getProjects(@RequestBody ProjectsDTO projectsDTO){
        try {
            return new BaseRespone().SUCCESS(projectSourceService.getProjectSources(projectsDTO));
        } catch (Exception e) {
            e.printStackTrace();
            return new BaseRespone().ERROR();
        }
    }

    @ApiOperation(value = "文章详情")
    @GetMapping("/project/detail/{id}")
    public BaseRespone<ProjectDetailVO> getProjects(@PathVariable("id") String id){
        try {
            return new BaseRespone<>(projectSourceService.getById(id));
        } catch (Exception e) {
            e.printStackTrace();
            return new BaseRespone().ERROR();
        }
    }



}
