package com.office.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.office.common.Result;
import com.office.dto.AttendanceQueryDTO;
import com.office.dto.CommentAttendanceDTO;
import com.office.dto.CreateAttendanceDTO;
import com.office.dto.DeleteAttendancesDTO;
import com.office.dto.UpdateAttendanceDTO;
import com.office.entity.Attendance;
import com.office.entity.User;
import com.office.service.AttendanceService;
import com.office.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "考勤管理", description = "考勤管理相关接口")
@RestController
@RequestMapping("/api/admin/attendance")
@RequiredArgsConstructor
public class AdminAttendanceController {

    private final AttendanceService attendanceService;
    private final UserService userService;

    @Operation(summary = "分页查询考勤列表")
    @GetMapping
    public Result<Page<Attendance>> queryAttendances(@Valid AttendanceQueryDTO queryDTO) {
        Page<Attendance> page = attendanceService.queryAllAttendances(queryDTO);
        return Result.success(page);
    }

    @Operation(summary = "根据ID获取考勤详情")
    @GetMapping("/{id}")
    public Result<Attendance> getAttendanceById(@PathVariable Long id) {
        Attendance attendance = attendanceService.getById(id);
        if (attendance == null || attendance.getDeleted() == 1) {
            return Result.error(404, "考勤记录不存在");
        }
        return Result.success(attendance);
    }

    @Operation(summary = "创建考勤记录")
    @PostMapping
    public Result<Void> createAttendance(@Valid @RequestBody CreateAttendanceDTO createAttendanceDTO) {
        attendanceService.createAttendance(createAttendanceDTO);
        return Result.success();
    }

    @Operation(summary = "更新考勤记录")
    @PutMapping("/{id}")
    public Result<Void> updateAttendance(@PathVariable Long id, @Valid @RequestBody UpdateAttendanceDTO updateAttendanceDTO) {
        attendanceService.updateAttendance(id, updateAttendanceDTO);
        return Result.success();
    }

    @Operation(summary = "删除考勤记录")
    @DeleteMapping("/{id}")
    public Result<Void> deleteAttendance(@PathVariable Long id) {
        attendanceService.deleteAttendance(id);
        return Result.success();
    }

    @Operation(summary = "批量删除考勤记录")
    @PostMapping("/delete")
    public Result<Void> deleteAttendances(@Valid @RequestBody DeleteAttendancesDTO deleteAttendancesDTO) {
        attendanceService.deleteAttendances(deleteAttendancesDTO.getIds());
        return Result.success();
    }

    @Operation(summary = "添加管理员批注")
    @PostMapping("/{id}/comment")
    public Result<Void> addComment(@PathVariable Long id, @Valid @RequestBody CommentAttendanceDTO commentDTO) {
        Long adminId = getCurrentUserId();
        attendanceService.addComment(id, commentDTO.getAdminComment(), adminId);
        return Result.success();
    }

    @Operation(summary = "分页查询回收站考勤列表")
    @GetMapping("/recycle")
    public Result<Page<Attendance>> queryDeletedAttendances(@Valid AttendanceQueryDTO queryDTO) {
        Page<Attendance> page = attendanceService.queryDeletedAttendances(queryDTO);
        return Result.success(page);
    }

    @Operation(summary = "恢复单个考勤记录")
    @PostMapping("/{id}/restore")
    public Result<Void> restoreAttendance(@PathVariable Long id) {
        attendanceService.restoreAttendance(id);
        return Result.success();
    }

    @Operation(summary = "批量恢复考勤记录")
    @PostMapping("/restore")
    public Result<Void> restoreAttendances(@Valid @RequestBody DeleteAttendancesDTO deleteAttendancesDTO) {
        attendanceService.restoreAttendances(deleteAttendancesDTO.getIds());
        return Result.success();
    }

    @Operation(summary = "永久删除单个考勤记录")
    @DeleteMapping("/{id}/permanent")
    public Result<Void> permanentDeleteAttendance(@PathVariable Long id) {
        attendanceService.permanentDeleteAttendance(id);
        return Result.success();
    }

    @Operation(summary = "批量永久删除考勤记录")
    @PostMapping("/permanent-delete")
    public Result<Void> permanentDeleteAttendances(@Valid @RequestBody DeleteAttendancesDTO deleteAttendancesDTO) {
        attendanceService.permanentDeleteAttendances(deleteAttendancesDTO.getIds());
        return Result.success();
    }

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
}
