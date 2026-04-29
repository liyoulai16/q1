package com.office.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.office.common.Result;
import com.office.dto.*;
import com.office.entity.Project;
import com.office.entity.ProjectMember;
import com.office.entity.ProjectProgress;
import com.office.entity.Task;
import com.office.entity.User;
import com.office.service.ProjectService;
import com.office.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "用户端项目管理", description = "用户端项目管理相关接口")
@RestController
@RequestMapping("/api/project")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;
    private final UserService userService;

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        return user != null ? user.getId() : null;
    }

    private boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        return user != null && user.getRole() == 2;
    }

    @Operation(summary = "分页查询项目列表")
    @GetMapping
    public Result<Page<Project>> queryProjects(@Valid ProjectQueryDTO queryDTO) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        boolean isAdmin = isAdmin();
        queryDTO.setUserId(userId);
        Page<Project> page = projectService.queryProjects(queryDTO, userId, isAdmin);
        return Result.success(page);
    }

    @Operation(summary = "根据ID获取项目详情")
    @GetMapping("/{id}")
    public Result<Project> getProjectById(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        boolean isAdmin = isAdmin();
        Project project = projectService.getProjectById(id, userId, isAdmin);
        return Result.success(project);
    }

    @Operation(summary = "创建项目")
    @PostMapping
    public Result<Void> createProject(@Valid @RequestBody CreateProjectDTO createProjectDTO) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        projectService.createProject(createProjectDTO, userId);
        return Result.success();
    }

    @Operation(summary = "更新项目信息")
    @PutMapping("/{id}")
    public Result<Void> updateProject(@PathVariable Long id, @Valid @RequestBody UpdateProjectDTO updateProjectDTO) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        boolean isAdmin = isAdmin();
        projectService.updateProject(id, updateProjectDTO, userId, isAdmin);
        return Result.success();
    }

    @Operation(summary = "删除项目")
    @DeleteMapping("/{id}")
    public Result<Void> deleteProject(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        boolean isAdmin = isAdmin();
        projectService.deleteProject(id, userId, isAdmin);
        return Result.success();
    }

    @Operation(summary = "推进项目")
    @PostMapping("/advance")
    public Result<Void> advanceProject(@Valid @RequestBody AdvanceProjectDTO advanceProjectDTO) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        projectService.advanceProject(advanceProjectDTO, userId);
        return Result.success();
    }

    @Operation(summary = "添加项目成员")
    @PostMapping("/members")
    public Result<Void> addProjectMember(@Valid @RequestBody AddProjectMemberDTO addProjectMemberDTO) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        boolean isAdmin = isAdmin();
        projectService.addProjectMembers(addProjectMemberDTO, userId, isAdmin);
        return Result.success();
    }

    @Operation(summary = "移除项目成员")
    @DeleteMapping("/members/{projectId}/{userIdToRemove}")
    public Result<Void> removeProjectMember(@PathVariable Long projectId, @PathVariable Long userIdToRemove) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        boolean isAdmin = isAdmin();
        projectService.removeProjectMember(projectId, userIdToRemove, userId, isAdmin);
        return Result.success();
    }

    @Operation(summary = "获取项目成员列表")
    @GetMapping("/{id}/members")
    public Result<List<ProjectMember>> getProjectMembers(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        boolean isAdmin = isAdmin();
        projectService.getProjectById(id, userId, isAdmin);
        List<ProjectMember> members = projectService.getProjectMembers(id);
        return Result.success(members);
    }

    @Operation(summary = "获取项目进展记录")
    @GetMapping("/{id}/progress")
    public Result<List<ProjectProgress>> getProjectProgress(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        boolean isAdmin = isAdmin();
        projectService.getProjectById(id, userId, isAdmin);
        List<ProjectProgress> progress = projectService.getProjectProgress(id);
        return Result.success(progress);
    }

    @Operation(summary = "获取项目下的任务列表")
    @GetMapping("/{id}/tasks")
    public Result<List<Task>> getProjectTasks(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        boolean isAdmin = isAdmin();
        List<Task> tasks = projectService.getProjectTasks(id, userId, isAdmin);
        return Result.success(tasks);
    }

    @Operation(summary = "计算项目进度")
    @PostMapping("/{id}/calculate-progress")
    public Result<Void> calculateProjectProgress(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        projectService.calculateProjectProgress(id);
        return Result.success();
    }

    @Operation(summary = "获取项目统计")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getProjectStatistics() {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        boolean isAdmin = isAdmin();
        
        ProjectQueryDTO queryDTO = new ProjectQueryDTO();
        queryDTO.setUserId(userId);
        queryDTO.setPageSize(1000L);
        
        Page<Project> allProjects = projectService.queryProjects(queryDTO, userId, isAdmin);
        
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("total", allProjects.getTotal());
        
        long pending = allProjects.getRecords().stream()
                .filter(p -> p.getStatus() == 1)
                .count();
        long inProgress = allProjects.getRecords().stream()
                .filter(p -> p.getStatus() == 2)
                .count();
        long completed = allProjects.getRecords().stream()
                .filter(p -> p.getStatus() == 3)
                .count();
        
        statistics.put("pending", pending);
        statistics.put("inProgress", inProgress);
        statistics.put("completed", completed);
        
        return Result.success(statistics);
    }
}
