package com.office.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.office.common.Result;
import com.office.dto.AttendanceQueryDTO;
import com.office.dto.CheckInDTO;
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

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "考勤签到", description = "考勤签到相关接口")
@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;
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

    @Operation(summary = "上班签到")
    @PostMapping("/check-in")
    public Result<Void> checkIn(@Valid @RequestBody(required = false) CheckInDTO checkInDTO) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        if (checkInDTO == null) {
            checkInDTO = new CheckInDTO();
        }
        attendanceService.checkIn(userId, checkInDTO);
        return Result.success();
    }

    @Operation(summary = "下班签退")
    @PostMapping("/check-out")
    public Result<Void> checkOut(@Valid @RequestBody(required = false) CheckInDTO checkInDTO) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        if (checkInDTO == null) {
            checkInDTO = new CheckInDTO();
        }
        attendanceService.checkOut(userId, checkInDTO);
        return Result.success();
    }

    @Operation(summary = "获取今日考勤状态")
    @GetMapping("/today")
    public Result<Map<String, Object>> getTodayAttendance() {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        
        Attendance attendance = attendanceService.getTodayAttendance(userId);
        boolean checkedIn = attendanceService.isTodayCheckedIn(userId);
        boolean checkedOut = attendanceService.isTodayCheckedOut(userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("attendance", attendance);
        result.put("checkedIn", checkedIn);
        result.put("checkedOut", checkedOut);
        result.put("today", LocalDate.now().toString());
        
        return Result.success(result);
    }

    @Operation(summary = "分页查询考勤记录")
    @GetMapping
    public Result<Page<Attendance>> queryAttendances(@Valid AttendanceQueryDTO queryDTO) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        queryDTO.setUserId(userId);
        Page<Attendance> page = attendanceService.queryAttendances(queryDTO);
        return Result.success(page);
    }

    @Operation(summary = "获取本月考勤记录")
    @GetMapping("/month")
    public Result<List<Attendance>> getMonthAttendance(
            @RequestParam(required = false) String date) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        
        LocalDate targetDate = (date != null && !date.isEmpty()) 
                ? LocalDate.parse(date) 
                : LocalDate.now();
        
        List<Attendance> attendances = attendanceService.getMonthAttendance(userId, targetDate);
        return Result.success(attendances);
    }

    @Operation(summary = "获取本月考勤统计")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getAttendanceStatistics(
            @RequestParam(required = false) String date) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error(401, "未登录");
        }
        
        LocalDate targetDate = (date != null && !date.isEmpty()) 
                ? LocalDate.parse(date) 
                : LocalDate.now();
        
        Map<String, Object> statistics = attendanceService.getAttendanceStatistics(userId, targetDate);
        return Result.success(statistics);
    }
}
