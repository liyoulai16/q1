package com.office.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.office.common.Result;
import com.office.dto.CreateLeaveDTO;
import com.office.dto.LeaveQueryDTO;
import com.office.dto.UpdateLeaveDTO;
import com.office.entity.Leave;
import com.office.entity.User;
import com.office.service.LeaveService;
import com.office.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@Tag(name = "请假管理", description = "请假管理相关接口")
@RestController
@RequestMapping("/api/leave")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveService leaveService;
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

    @Operation(summary = "提交请假申请")
    @PostMapping
    public Result<Void> createLeave(@Valid @RequestBody CreateLeaveDTO createLeaveDTO) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        leaveService.createLeave(userId, createLeaveDTO);
        return Result.success();
    }

    @Operation(summary = "更新请假申请")
    @PutMapping("/{id}")
    public Result<Void> updateLeave(@PathVariable Long id, @Valid @RequestBody UpdateLeaveDTO updateLeaveDTO) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        leaveService.updateLeave(id, userId, updateLeaveDTO);
        return Result.success();
    }

    @Operation(summary = "撤销请假申请")
    @PostMapping("/{id}/cancel")
    public Result<Void> cancelLeave(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        leaveService.cancelLeave(id, userId);
        return Result.success();
    }

    @Operation(summary = "分页查询请假记录")
    @GetMapping
    public Result<Page<Leave>> queryLeaves(@Valid LeaveQueryDTO queryDTO) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        Page<Leave> page = leaveService.queryUserLeaves(userId, queryDTO);
        return Result.success(page);
    }

    @Operation(summary = "获取请假详情")
    @GetMapping("/{id}")
    public Result<Leave> getLeaveById(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        Leave leave = leaveService.getLeaveById(id, userId);
        if (leave == null) {
            return Result.error(404, "请假申请不存在");
        }
        return Result.success(leave);
    }

    @Operation(summary = "获取本月请假统计")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getLeaveStatistics(
            @RequestParam(required = false) String date) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        
        LocalDate targetDate = (date != null && !date.isEmpty()) 
                ? LocalDate.parse(date) 
                : LocalDate.now();
        
        Map<String, Object> statistics = leaveService.getLeaveStatistics(userId, targetDate);
        return Result.success(statistics);
    }
}
