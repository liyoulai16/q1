package com.office.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.office.dto.AttendanceQueryDTO;
import com.office.dto.CheckInDTO;
import com.office.entity.Attendance;
import com.office.exception.BusinessException;
import com.office.mapper.AttendanceMapper;
import com.office.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl extends ServiceImpl<AttendanceMapper, Attendance>
        implements AttendanceService {

    private static final LocalTime STANDARD_CHECK_IN_TIME = LocalTime.of(9, 0);
    private static final LocalTime STANDARD_CHECK_OUT_TIME = LocalTime.of(18, 0);

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkIn(Long userId, CheckInDTO checkInDTO) {
        LocalDate today = LocalDate.now();
        
        Attendance existingAttendance = getTodayAttendance(userId);
        if (existingAttendance != null && existingAttendance.getCheckInTime() != null) {
            throw new BusinessException("今日已签到，请勿重复签到");
        }

        LocalTime now = LocalTime.now();
        int status = 1;

        if (now.isAfter(STANDARD_CHECK_IN_TIME)) {
            status = 2;
        }

        Attendance attendance = existingAttendance != null ? existingAttendance : new Attendance();
        attendance.setUserId(userId);
        attendance.setDate(today);
        attendance.setCheckInTime(now);
        attendance.setStatus(status);
        attendance.setLocation(checkInDTO.getLocation());
        attendance.setRemark(checkInDTO.getRemark());
        attendance.setDeleted(0);
        
        if (existingAttendance == null) {
            attendance.setCreateTime(LocalDateTime.now());
            attendance.setUpdateTime(LocalDateTime.now());
            save(attendance);
        } else {
            attendance.setUpdateTime(LocalDateTime.now());
            updateById(attendance);
        }

        log.info("用户 {} 签到成功，时间: {}", userId, now);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkOut(Long userId, CheckInDTO checkInDTO) {
        LocalDate today = LocalDate.now();
        
        Attendance attendance = getTodayAttendance(userId);
        if (attendance == null) {
            throw new BusinessException("今日尚未签到，无法签退");
        }
        if (attendance.getCheckOutTime() != null) {
            throw new BusinessException("今日已签退，请勿重复签退");
        }

        LocalTime now = LocalTime.now();
        
        attendance.setCheckOutTime(now);
        attendance.setUpdateTime(LocalDateTime.now());
        
        if (checkInDTO.getRemark() != null) {
            attendance.setRemark(checkInDTO.getRemark());
        }

        int status = attendance.getStatus();
        if (status == 1 && now.isBefore(STANDARD_CHECK_OUT_TIME)) {
            attendance.setStatus(3);
        }

        updateById(attendance);
        log.info("用户 {} 签退成功，时间: {}", userId, now);
    }

    @Override
    public Attendance getTodayAttendance(Long userId) {
        LocalDate today = LocalDate.now();
        LambdaQueryWrapper<Attendance> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Attendance::getUserId, userId)
                .eq(Attendance::getDate, today)
                .eq(Attendance::getDeleted, 0);
        return getOne(queryWrapper);
    }

    @Override
    public Page<Attendance> queryAttendances(AttendanceQueryDTO queryDTO) {
        Page<Attendance> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        
        LambdaQueryWrapper<Attendance> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Attendance::getDeleted, 0);
        
        if (queryDTO.getUserId() != null) {
            queryWrapper.eq(Attendance::getUserId, queryDTO.getUserId());
        }
        if (queryDTO.getStartDate() != null) {
            queryWrapper.ge(Attendance::getDate, queryDTO.getStartDate());
        }
        if (queryDTO.getEndDate() != null) {
            queryWrapper.le(Attendance::getDate, queryDTO.getEndDate());
        }
        if (queryDTO.getStatus() != null) {
            queryWrapper.eq(Attendance::getStatus, queryDTO.getStatus());
        }
        
        queryWrapper.orderByDesc(Attendance::getDate);
        
        return page(page, queryWrapper);
    }

    @Override
    public List<Attendance> getMonthAttendance(Long userId, LocalDate date) {
        YearMonth yearMonth = YearMonth.from(date);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        LambdaQueryWrapper<Attendance> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Attendance::getUserId, userId)
                .eq(Attendance::getDeleted, 0)
                .ge(Attendance::getDate, startDate)
                .le(Attendance::getDate, endDate)
                .orderByDesc(Attendance::getDate);
        
        return list(queryWrapper);
    }

    @Override
    public Map<String, Object> getAttendanceStatistics(Long userId, LocalDate date) {
        List<Attendance> monthAttendance = getMonthAttendance(userId, date);
        
        Map<String, Object> statistics = new HashMap<>();
        int totalDays = monthAttendance.size();
        int normalDays = 0;
        int lateDays = 0;
        int earlyLeaveDays = 0;
        int absentDays = 0;

        for (Attendance attendance : monthAttendance) {
            Integer status = attendance.getStatus();
            if (status == null) continue;
            
            switch (status) {
                case 1:
                    normalDays++;
                    break;
                case 2:
                    lateDays++;
                    break;
                case 3:
                    earlyLeaveDays++;
                    break;
                case 4:
                    absentDays++;
                    break;
            }
        }

        statistics.put("totalDays", totalDays);
        statistics.put("normalDays", normalDays);
        statistics.put("lateDays", lateDays);
        statistics.put("earlyLeaveDays", earlyLeaveDays);
        statistics.put("absentDays", absentDays);
        statistics.put("attendanceRate", totalDays > 0 ? (double) normalDays / totalDays * 100 : 0.0);

        return statistics;
    }

    @Override
    public boolean isTodayCheckedIn(Long userId) {
        Attendance attendance = getTodayAttendance(userId);
        return attendance != null && attendance.getCheckInTime() != null;
    }

    @Override
    public boolean isTodayCheckedOut(Long userId) {
        Attendance attendance = getTodayAttendance(userId);
        return attendance != null && attendance.getCheckOutTime() != null;
    }
}
