package com.office.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.office.common.Result;
import com.office.dto.*;
import com.office.entity.Task;
import com.office.entity.TaskMember;
import com.office.entity.TaskProgress;
import com.office.entity.User;
import com.office.service.TaskService;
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

@Tag(name = "用户端任务管理", description = "用户端任务管理相关接口")
@RestController
@RequestMapping("/api/task")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;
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

    @Operation(summary = "分页查询任务列表")
    @GetMapping
    public Result<Page<Task>> queryTasks(@Valid TaskQueryDTO queryDTO) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        boolean isAdmin = isAdmin();
        queryDTO.setUserId(userId);
        Page<Task> page = taskService.queryTasks(queryDTO, userId, isAdmin);
        return Result.success(page);
    }

    @Operation(summary = "根据ID获取任务详情")
    @GetMapping("/{id}")
    public Result<Task> getTaskById(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        boolean isAdmin = isAdmin();
        Task task = taskService.getTaskById(id, userId, isAdmin);
        return Result.success(task);
    }

    @Operation(summary = "创建任务")
    @PostMapping
    public Result<Void> createTask(@Valid @RequestBody CreateTaskDTO createTaskDTO) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        taskService.createTask(createTaskDTO, userId);
        return Result.success();
    }

    @Operation(summary = "更新任务信息")
    @PutMapping("/{id}")
    public Result<Void> updateTask(@PathVariable Long id, @Valid @RequestBody UpdateTaskDTO updateTaskDTO) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        boolean isAdmin = isAdmin();
        taskService.updateTask(id, updateTaskDTO, userId, isAdmin);
        return Result.success();
    }

    @Operation(summary = "删除任务")
    @DeleteMapping("/{id}")
    public Result<Void> deleteTask(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        boolean isAdmin = isAdmin();
        taskService.deleteTask(id, userId, isAdmin);
        return Result.success();
    }

    @Operation(summary = "推进任务")
    @PostMapping("/advance")
    public Result<Void> advanceTask(@Valid @RequestBody AdvanceTaskDTO advanceTaskDTO) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        taskService.advanceTask(advanceTaskDTO, userId);
        return Result.success();
    }

    @Operation(summary = "添加任务成员")
    @PostMapping("/members")
    public Result<Void> addTaskMember(@Valid @RequestBody AddTaskMemberDTO addTaskMemberDTO) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        boolean isAdmin = isAdmin();
        taskService.addTaskMembers(addTaskMemberDTO, userId, isAdmin);
        return Result.success();
    }

    @Operation(summary = "移除任务成员")
    @DeleteMapping("/members/{taskId}/{userIdToRemove}")
    public Result<Void> removeTaskMember(@PathVariable Long taskId, @PathVariable Long userIdToRemove) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        boolean isAdmin = isAdmin();
        taskService.removeTaskMember(taskId, userIdToRemove, userId, isAdmin);
        return Result.success();
    }

    @Operation(summary = "获取任务成员列表")
    @GetMapping("/{id}/members")
    public Result<List<TaskMember>> getTaskMembers(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        boolean isAdmin = isAdmin();
        taskService.getTaskById(id, userId, isAdmin);
        List<TaskMember> members = taskService.getTaskMembers(id);
        return Result.success(members);
    }

    @Operation(summary = "获取任务进展记录")
    @GetMapping("/{id}/progress")
    public Result<List<TaskProgress>> getTaskProgress(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        boolean isAdmin = isAdmin();
        taskService.getTaskById(id, userId, isAdmin);
        List<TaskProgress> progress = taskService.getTaskProgress(id);
        return Result.success(progress);
    }

    @Operation(summary = "获取任务统计")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getTaskStatistics() {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        boolean isAdmin = isAdmin();
        
        TaskQueryDTO queryDTO = new TaskQueryDTO();
        queryDTO.setUserId(userId);
        queryDTO.setPageSize(1000L);
        
        Page<Task> allTasks = taskService.queryTasks(queryDTO, userId, isAdmin);
        
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("total", allTasks.getTotal());
        
        long pending = allTasks.getRecords().stream()
                .filter(t -> t.getStatus() == 1)
                .count();
        long inProgress = allTasks.getRecords().stream()
                .filter(t -> t.getStatus() == 2)
                .count();
        long completed = allTasks.getRecords().stream()
                .filter(t -> t.getStatus() == 3)
                .count();
        
        statistics.put("pending", pending);
        statistics.put("inProgress", inProgress);
        statistics.put("completed", completed);
        
        return Result.success(statistics);
    }
}
