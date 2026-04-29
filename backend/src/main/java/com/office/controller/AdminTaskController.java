package com.office.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.office.common.Result;
import com.office.dto.*;
import com.office.entity.Task;
import com.office.entity.TaskMember;
import com.office.entity.TaskProgress;
import com.office.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "管理端任务管理", description = "管理端任务管理相关接口")
@RestController
@RequestMapping("/api/admin/tasks")
@RequiredArgsConstructor
public class AdminTaskController {

    private final TaskService taskService;

    @Operation(summary = "分页查询任务列表")
    @GetMapping
    public Result<Page<Task>> queryTasks(@Valid TaskQueryDTO queryDTO) {
        Page<Task> page = taskService.queryTasks(queryDTO, null, true);
        return Result.success(page);
    }

    @Operation(summary = "根据ID获取任务详情")
    @GetMapping("/{id}")
    public Result<Task> getTaskById(@PathVariable Long id) {
        Task task = taskService.getTaskById(id, null, true);
        return Result.success(task);
    }

    @Operation(summary = "创建任务")
    @PostMapping
    public Result<Void> createTask(@Valid @RequestBody CreateTaskDTO createTaskDTO) {
        Long creatorId = getCurrentUserId();
        if (creatorId == null) {
            return Result.error(401, "用户未登录");
        }
        taskService.createTask(createTaskDTO, creatorId);
        return Result.success();
    }

    @Operation(summary = "更新任务信息")
    @PutMapping("/{id}")
    public Result<Void> updateTask(@PathVariable Long id, @Valid @RequestBody UpdateTaskDTO updateTaskDTO) {
        Long currentUserId = getCurrentUserId();
        taskService.updateTask(id, updateTaskDTO, currentUserId, true);
        return Result.success();
    }

    @Operation(summary = "删除任务")
    @DeleteMapping("/{id}")
    public Result<Void> deleteTask(@PathVariable Long id) {
        Long currentUserId = getCurrentUserId();
        taskService.deleteTask(id, currentUserId, true);
        return Result.success();
    }

    @Operation(summary = "批量删除任务")
    @PostMapping("/delete")
    public Result<Void> deleteTasks(@Valid @RequestBody DeleteTasksDTO deleteTasksDTO) {
        Long currentUserId = getCurrentUserId();
        taskService.deleteTasks(deleteTasksDTO.getIds(), currentUserId, true);
        return Result.success();
    }

    @Operation(summary = "推进任务")
    @PostMapping("/advance")
    public Result<Void> advanceTask(@Valid @RequestBody AdvanceTaskDTO advanceTaskDTO) {
        Long currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            return Result.error(401, "用户未登录");
        }
        taskService.advanceTask(advanceTaskDTO, currentUserId);
        return Result.success();
    }

    @Operation(summary = "添加任务成员")
    @PostMapping("/members")
    public Result<Void> addTaskMember(@Valid @RequestBody AddTaskMemberDTO addTaskMemberDTO) {
        Long currentUserId = getCurrentUserId();
        taskService.addTaskMembers(addTaskMemberDTO, currentUserId, true);
        return Result.success();
    }

    @Operation(summary = "移除任务成员")
    @DeleteMapping("/members/{taskId}/{userId}")
    public Result<Void> removeTaskMember(@PathVariable Long taskId, @PathVariable Long userId) {
        Long currentUserId = getCurrentUserId();
        taskService.removeTaskMember(taskId, userId, currentUserId, true);
        return Result.success();
    }

    @Operation(summary = "获取任务成员列表")
    @GetMapping("/{id}/members")
    public Result<List<TaskMember>> getTaskMembers(@PathVariable Long id) {
        List<TaskMember> members = taskService.getTaskMembers(id);
        return Result.success(members);
    }

    @Operation(summary = "获取任务进展记录")
    @GetMapping("/{id}/progress")
    public Result<List<TaskProgress>> getTaskProgress(@PathVariable Long id) {
        List<TaskProgress> progress = taskService.getTaskProgress(id);
        return Result.success(progress);
    }

    @Operation(summary = "分页查询回收站任务列表")
    @GetMapping("/recycle")
    public Result<Page<Task>> queryDeletedTasks(@Valid TaskQueryDTO queryDTO) {
        Page<Task> page = taskService.queryDeletedTasks(queryDTO);
        return Result.success(page);
    }

    @Operation(summary = "恢复单个任务")
    @PostMapping("/{id}/restore")
    public Result<Void> restoreTask(@PathVariable Long id) {
        taskService.restoreTask(id);
        return Result.success();
    }

    @Operation(summary = "批量恢复任务")
    @PostMapping("/restore")
    public Result<Void> restoreTasks(@Valid @RequestBody DeleteTasksDTO deleteTasksDTO) {
        taskService.restoreTasks(deleteTasksDTO.getIds());
        return Result.success();
    }

    @Operation(summary = "永久删除单个任务")
    @DeleteMapping("/{id}/permanent")
    public Result<Void> permanentDeleteTask(@PathVariable Long id) {
        taskService.permanentDeleteTask(id);
        return Result.success();
    }

    @Operation(summary = "批量永久删除任务")
    @PostMapping("/permanent-delete")
    public Result<Void> permanentDeleteTasks(@Valid @RequestBody DeleteTasksDTO deleteTasksDTO) {
        taskService.permanentDeleteTasks(deleteTasksDTO.getIds());
        return Result.success();
    }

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
}
