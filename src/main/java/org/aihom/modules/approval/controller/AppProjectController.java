package org.aihom.modules.approval.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

import org.aihom.modules.approval.entity.AppRecord;
import org.aihom.modules.approval.entity.AppProject;
import org.aihom.modules.approval.vo.AppProjectPage;
import org.aihom.modules.approval.service.IAppProjectService;
import org.aihom.modules.approval.service.IAppRecordService;
import org.aihom.common.Result;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

/**
 * 审批主表 Controller
 *
 * @author AIHOM
 */
@Tag(name = "审批主表")
@RestController
@RequestMapping("/approval/appProject")
@Slf4j
public class AppProjectController {

    @Autowired
    private IAppProjectService appProjectService;

    @Autowired
    private IAppRecordService appRecordService;

    /**
     * 分页列表查询
     */
    @Operation(summary = "审批主表-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<AppProject>> queryPageList(
            AppProject appProject,
            @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            HttpServletRequest req) {

        QueryWrapper<AppProject> queryWrapper = new QueryWrapper<>();
        if (appProject.getTitle() != null) {
            queryWrapper.like("title", appProject.getTitle());
        }
        if (appProject.getType() != null) {
            queryWrapper.eq("type", appProject.getType());
        }
        if (appProject.getStatus() != null) {
            queryWrapper.eq("status", appProject.getStatus());
        }
        if (appProject.getApplicant() != null) {
            queryWrapper.like("applicant", appProject.getApplicant());
        }
        queryWrapper.orderByDesc("create_time");

        Page<AppProject> page = new Page<>(pageNo, pageSize);
        IPage<AppProject> pageList = appProjectService.page(page, queryWrapper);
        return Result.ok(pageList);
    }

    /**
     * 添加
     */
    @Operation(summary = "审批主表-添加")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody AppProjectPage appProjectPage) {
        AppProject appProject = new AppProject();
        BeanUtils.copyProperties(appProjectPage, appProject);
        appProject.setStatus("待审批");
        appProjectService.saveMain(appProject, appProjectPage.getAppRecordList());
        return Result.ok("添加成功！");
    }

    /**
     * 编辑
     */
    @Operation(summary = "审批主表-编辑")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody AppProjectPage appProjectPage) {
        AppProject appProject = new AppProject();
        BeanUtils.copyProperties(appProjectPage, appProject);
        AppProject appProjectEntity = appProjectService.getById(appProject.getId());
        if (appProjectEntity == null) {
            return Result.error("未找到对应数据");
        }
        appProjectService.updateMain(appProject, appProjectPage.getAppRecordList());
        return Result.ok("编辑成功!");
    }

    /**
     * 通过id删除
     */
    @Operation(summary = "审批主表-通过id删除")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        appProjectService.delMain(id);
        return Result.ok("删除成功!");
    }

    /**
     * 批量删除
     */
    @Operation(summary = "审批主表-批量删除")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.appProjectService.delBatchMain(Arrays.asList(ids.split(",")));
        return Result.ok("批量删除成功！");
    }

    /**
     * 通过id查询
     */
    @Operation(summary = "审批主表-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<AppProject> queryById(@RequestParam(name = "id", required = true) String id) {
        AppProject appProject = appProjectService.getById(id);
        if (appProject == null) {
            return Result.error("未找到对应数据");
        }
        return Result.ok(appProject);
    }

    /**
     * 通过id查询子表数据
     */
    @Operation(summary = "审批流转记录表-主表ID查询")
    @GetMapping(value = "/queryAppRecordByMainId")
    public Result<List<AppRecord>> queryAppRecordListByMainId(@RequestParam(name = "id", required = true) String id) {
        List<AppRecord> appRecordList = appRecordService.selectByMainId(id);
        return Result.ok(appRecordList);
    }

    /**
     * 获取审批统计数据
     */
    @Operation(summary = "获取审批统计数据")
    @GetMapping(value = "/statistics")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> statistics = new HashMap<>();

        // 总申请数
        long totalCount = appProjectService.count();
        statistics.put("totalCount", totalCount);

        // 已通过
        long approvedCount = appProjectService.count(
                new QueryWrapper<AppProject>().eq("status", "已通过")
        );
        statistics.put("approvedCount", approvedCount);

        // 待审批
        long pendingCount = appProjectService.count(
                new QueryWrapper<AppProject>().eq("status", "待审批")
        );
        statistics.put("pendingCount", pendingCount);

        // 已驳回
        long rejectedCount = appProjectService.count(
                new QueryWrapper<AppProject>().eq("status", "已驳回")
        );
        statistics.put("rejectedCount", rejectedCount);

        // 按类型统计
        List<Map<String, Object>> typeStats = new ArrayList<>();
        List<String> types = Arrays.asList("请假", "报销", "加班");
        for (String type : types) {
            Map<String, Object> typeStat = new HashMap<>();
            typeStat.put("type", type);
            long count = appProjectService.count(
                    new QueryWrapper<AppProject>().eq("type", type)
            );
            typeStat.put("count", count);
            typeStats.add(typeStat);
        }
        statistics.put("typeStats", typeStats);

        return Result.ok(statistics);
    }
}
