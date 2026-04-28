package com.office.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.office.common.Result;
import com.office.dto.ApproveLeaveDTO;
import com.office.dto.DeleteLeavesDTO;
import com.office.dto.LeaveQueryDTO;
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

@Tag(name = "请假管理", description = "管理端请假管理相关接口")
@RestController
@RequestMapping("/api/admin/leave")
@RequiredArgsConstructor
public class AdminLeaveController {

    private final LeaveService leaveService;
    private final UserService userService;

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            String username = authentication.getName();
            User user = userService.getByUsername(username);
            if (user != null) {
                return user.getId();
            }
        }
        return null;
    }

    @Operation(summary = "分页查询请假列表")
    @GetMapping
    public Result<Page<Leave>> queryLeaves(@Valid LeaveQueryDTO queryDTO) {
        Page<Leave> page = leaveService.queryAllLeaves(queryDTO);
        return Result.success(page);
    }

    @Operation(summary = "根据ID获取请假详情")
    @GetMapping("/{id}")
    public Result<Leave> getLeaveById(@PathVariable Long id) {
        Leave leave = leaveService.getById(id);
        if (leave == null || leave.getDeleted() == 1) {
            return Result.error(404, "请假申请不存在");
        }
        return Result.success(leave);
    }

    @Operation(summary = "审批请假申请")
    @PostMapping("/{id}/approve")
    public Result<Void> approveLeave(@PathVariable Long id, @Valid @RequestBody ApproveLeaveDTO approveLeaveDTO) {
        Long adminId = getCurrentUserId();
        if (adminId == null) {
            return Result.error(401, "未登录");
        }
        leaveService.approveLeave(id, adminId, approveLeaveDTO);
        return Result.success();
    }

    @Operation(summary = "删除请假申请")
    @DeleteMapping("/{id}")
    public Result<Void> deleteLeave(@PathVariable Long id) {
        leaveService.deleteLeave(id);
        return Result.success();
    }

    @Operation(summary = "批量删除请假申请")
    @PostMapping("/delete")
    public Result<Void> deleteLeaves(@Valid @RequestBody DeleteLeavesDTO deleteLeavesDTO) {
        leaveService.deleteLeaves(deleteLeavesDTO.getIds());
        return Result.success();
    }

    @Operation(summary = "分页查询回收站请假列表")
    @GetMapping("/recycle")
    public Result<Page<Leave>> queryDeletedLeaves(@Valid LeaveQueryDTO queryDTO) {
        Page<Leave> page = leaveService.queryDeletedLeaves(queryDTO);
        return Result.success(page);
    }

    @Operation(summary = "恢复单个请假申请")
    @PostMapping("/{id}/restore")
    public Result<Void> restoreLeave(@PathVariable Long id) {
        leaveService.restoreLeave(id);
        return Result.success();
    }

    @Operation(summary = "批量恢复请假申请")
    @PostMapping("/restore")
    public Result<Void> restoreLeaves(@Valid @RequestBody DeleteLeavesDTO deleteLeavesDTO) {
        leaveService.restoreLeaves(deleteLeavesDTO.getIds());
        return Result.success();
    }

    @Operation(summary = "永久删除单个请假申请")
    @DeleteMapping("/{id}/permanent")
    public Result<Void> permanentDeleteLeave(@PathVariable Long id) {
        leaveService.permanentDeleteLeave(id);
        return Result.success();
    }

    @Operation(summary = "批量永久删除请假申请")
    @PostMapping("/permanent-delete")
    public Result<Void> permanentDeleteLeaves(@Valid @RequestBody DeleteLeavesDTO deleteLeavesDTO) {
        leaveService.permanentDeleteLeaves(deleteLeavesDTO.getIds());
        return Result.success();
    }

    @Operation(summary = "获取请假统计")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getLeaveStatistics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        LocalDate start = (startDate != null && !startDate.isEmpty()) 
                ? LocalDate.parse(startDate) 
                : null;
        LocalDate end = (endDate != null && !endDate.isEmpty()) 
                ? LocalDate.parse(endDate) 
                : null;
        
        Map<String, Object> statistics = leaveService.getAllLeaveStatistics(start, end);
        return Result.success(statistics);
    }
}
