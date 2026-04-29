package com.office.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.office.common.Result;
import com.office.dto.*;
import com.office.entity.Project;
import com.office.entity.ProjectMember;
import com.office.entity.ProjectProgress;
import com.office.entity.Task;
import com.office.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "管理端项目管理", description = "管理端项目管理相关接口")
@RestController
@RequestMapping("/api/admin/projects")
@RequiredArgsConstructor
public class AdminProjectController {

    private final ProjectService projectService;

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() 
                && !"anonymousUser".equals(authentication.getPrincipal())) {
            try {
                return Long.parseLong(authentication.getPrincipal().toString());
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }

    @Operation(summary = "分页查询项目列表")
    @GetMapping
    public Result<Page<Project>> queryProjects(@Valid ProjectQueryDTO queryDTO) {
        Page<Project> page = projectService.queryProjects(queryDTO, null, true);
        return Result.success(page);
    }

    @Operation(summary = "根据ID获取项目详情")
    @GetMapping("/{id}")
    public Result<Project> getProjectById(@PathVariable Long id) {
        Project project = projectService.getProjectById(id, null, true);
        return Result.success(project);
    }

    @Operation(summary = "创建项目")
    @PostMapping
    public Result<Void> createProject(@Valid @RequestBody CreateProjectDTO createProjectDTO) {
        Long creatorId = getCurrentUserId();
        if (creatorId == null) {
            return Result.error(401, "用户未登录");
        }
        projectService.createProject(createProjectDTO, creatorId);
        return Result.success();
    }

    @Operation(summary = "更新项目信息")
    @PutMapping("/{id}")
    public Result<Void> updateProject(@PathVariable Long id, @Valid @RequestBody UpdateProjectDTO updateProjectDTO) {
        Long currentUserId = getCurrentUserId();
        projectService.updateProject(id, updateProjectDTO, currentUserId, true);
        return Result.success();
    }

    @Operation(summary = "删除项目")
    @DeleteMapping("/{id}")
    public Result<Void> deleteProject(@PathVariable Long id) {
        Long currentUserId = getCurrentUserId();
        projectService.deleteProject(id, currentUserId, true);
        return Result.success();
    }

    @Operation(summary = "批量删除项目")
    @PostMapping("/delete")
    public Result<Void> deleteProjects(@Valid @RequestBody DeleteProjectsDTO deleteProjectsDTO) {
        Long currentUserId = getCurrentUserId();
        projectService.deleteProjects(deleteProjectsDTO.getIds(), currentUserId, true);
        return Result.success();
    }

    @Operation(summary = "推进项目")
    @PostMapping("/advance")
    public Result<Void> advanceProject(@Valid @RequestBody AdvanceProjectDTO advanceProjectDTO) {
        Long currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            return Result.error(401, "用户未登录");
        }
        projectService.advanceProject(advanceProjectDTO, currentUserId);
        return Result.success();
    }

    @Operation(summary = "添加项目成员")
    @PostMapping("/members")
    public Result<Void> addProjectMember(@Valid @RequestBody AddProjectMemberDTO addProjectMemberDTO) {
        Long currentUserId = getCurrentUserId();
        projectService.addProjectMembers(addProjectMemberDTO, currentUserId, true);
        return Result.success();
    }

    @Operation(summary = "移除项目成员")
    @DeleteMapping("/members/{projectId}/{userId}")
    public Result<Void> removeProjectMember(@PathVariable Long projectId, @PathVariable Long userId) {
        Long currentUserId = getCurrentUserId();
        projectService.removeProjectMember(projectId, userId, currentUserId, true);
        return Result.success();
    }

    @Operation(summary = "获取项目成员列表")
    @GetMapping("/{id}/members")
    public Result<List<ProjectMember>> getProjectMembers(@PathVariable Long id) {
        List<ProjectMember> members = projectService.getProjectMembers(id);
        return Result.success(members);
    }

    @Operation(summary = "获取项目进展记录")
    @GetMapping("/{id}/progress")
    public Result<List<ProjectProgress>> getProjectProgress(@PathVariable Long id) {
        List<ProjectProgress> progress = projectService.getProjectProgress(id);
        return Result.success(progress);
    }

    @Operation(summary = "获取项目下的任务列表")
    @GetMapping("/{id}/tasks")
    public Result<List<Task>> getProjectTasks(@PathVariable Long id) {
        List<Task> tasks = projectService.getProjectTasks(id, null, true);
        return Result.success(tasks);
    }

    @Operation(summary = "计算项目进度")
    @PostMapping("/{id}/calculate-progress")
    public Result<Void> calculateProjectProgress(@PathVariable Long id) {
        projectService.calculateProjectProgress(id);
        return Result.success();
    }

    @Operation(summary = "分页查询回收站项目列表")
    @GetMapping("/recycle")
    public Result<Page<Project>> queryDeletedProjects(@Valid ProjectQueryDTO queryDTO) {
        Page<Project> page = projectService.queryDeletedProjects(queryDTO);
        return Result.success(page);
    }

    @Operation(summary = "恢复单个项目")
    @PostMapping("/{id}/restore")
    public Result<Void> restoreProject(@PathVariable Long id) {
        projectService.restoreProject(id);
        return Result.success();
    }

    @Operation(summary = "批量恢复项目")
    @PostMapping("/restore")
    public Result<Void> restoreProjects(@Valid @RequestBody DeleteProjectsDTO deleteProjectsDTO) {
        projectService.restoreProjects(deleteProjectsDTO.getIds());
        return Result.success();
    }

    @Operation(summary = "永久删除单个项目")
    @DeleteMapping("/{id}/permanent")
    public Result<Void> permanentDeleteProject(@PathVariable Long id) {
        projectService.permanentDeleteProject(id);
        return Result.success();
    }

    @Operation(summary = "批量永久删除项目")
    @PostMapping("/permanent-delete")
    public Result<Void> permanentDeleteProjects(@Valid @RequestBody DeleteProjectsDTO deleteProjectsDTO) {
        projectService.permanentDeleteProjects(deleteProjectsDTO.getIds());
        return Result.success();
    }
}
