package com.ruoyi.project.front.api.controller;

import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageInfo;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.ruoyi.project.cms.projectSource.domain.ProjectType;
import com.ruoyi.project.cms.projectSource.service.IProjectSourceService;
import com.ruoyi.project.cms.projectSource.service.IProjectTypeService;
import com.ruoyi.project.front.api.controller.common.BaseRespone;
import com.ruoyi.project.cms.adHref.service.IAdHrefService;
import com.ruoyi.project.front.api.dto.*;
import com.ruoyi.project.front.api.service.ProjectSourceService;
import io.swagger.annotations.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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
    @ApiOperationSupport(order = 10)
    public BaseRespone<List<AdsVO>> getIndexImages(@PathVariable("type") String type){
        try {
            List<AdsVO> adHrefs = adHrefService.getAdsByType(type);
            return new BaseRespone().SUCCESS(adHrefs);
        } catch (Exception e) {

            return new BaseRespone().ERROR();
        }
    }

    @ApiOperation(value = "首页-猜你喜欢")
    @GetMapping("/project/likes")
    @ApiOperationSupport(order = 20)
    public BaseRespone<List<ProjectVO>> yourLikes(){
        try {
            List<ProjectVO> indexProjects = projectSourceService.getIndexProjects();
            return new BaseRespone().SUCCESS(indexProjects);
        } catch (Exception e) {
            return new BaseRespone().ERROR();
        }
    }

    @ApiOperation(value = "分页查询")
    @PostMapping("/project/page")
    @ApiOperationSupport(order = 40)
    public BaseRespone<PageInfo<ProjectVO>> getProjects(@RequestBody ProjectsDTO projectsDTO){
        try {
            return new BaseRespone().SUCCESS(projectSourceService.getProjectSources(projectsDTO));
        } catch (Exception e) {
            return new BaseRespone().ERROR();
        }
    }

    @ApiOperation(value = "文章详情")
    @GetMapping("/project/detail/{id}")
    @ApiOperationSupport(order = 30)
    public BaseRespone<ProjectDetailVO> getProjects(@PathVariable("id") String id){
        try {
            return new BaseRespone<>(projectSourceService.getById(id));
        } catch (Exception e) {
            return new BaseRespone().ERROR();
        }
    }

    @ApiOperation(value = "根据父级类目ID获取类目列表")
    @GetMapping("/getTypes/{parentId}")
    @ApiOperationSupport(order = 50)
    @ApiImplicitParam(name = "parentId", value = "父级类目ID", defaultValue = "0")
    public BaseRespone<List<ProjectTypeVO>> getTypes(@PathVariable("parentId") long parentId) {
        try {
            List<ProjectType> types = projectSourceService.getTypes(parentId);
            List<ProjectTypeVO> projectTypeVOS = JSON.parseArray(JSON.toJSONString(types), ProjectTypeVO.class);
            return new BaseRespone().SUCCESS(projectTypeVOS);
        } catch (Exception e) {
            return new BaseRespone().ERROR();
        }

    }


}
