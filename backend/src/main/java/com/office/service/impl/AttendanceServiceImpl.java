package com.office.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.office.dto.AttendanceQueryDTO;
import com.office.dto.CheckInDTO;
import com.office.dto.CreateAttendanceDTO;
import com.office.dto.UpdateAttendanceDTO;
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createAttendance(CreateAttendanceDTO createAttendanceDTO) {
        LambdaQueryWrapper<Attendance> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Attendance::getUserId, createAttendanceDTO.getUserId())
                .eq(Attendance::getDate, createAttendanceDTO.getDate())
                .eq(Attendance::getDeleted, 0);
        
        if (count(queryWrapper) > 0) {
            throw new BusinessException("该用户当天已有考勤记录");
        }

        Attendance attendance = new Attendance();
        attendance.setUserId(createAttendanceDTO.getUserId());
        attendance.setDate(createAttendanceDTO.getDate());
        attendance.setCheckInTime(createAttendanceDTO.getCheckInTime());
        attendance.setCheckOutTime(createAttendanceDTO.getCheckOutTime());
        
        if (createAttendanceDTO.getStatus() != null) {
            attendance.setStatus(createAttendanceDTO.getStatus());
        } else {
            int status = 0;
            if (createAttendanceDTO.getCheckInTime() != null) {
                status = createAttendanceDTO.getCheckInTime().isAfter(STANDARD_CHECK_IN_TIME) ? 2 : 1;
                if (createAttendanceDTO.getCheckOutTime() != null 
                        && status == 1 
                        && createAttendanceDTO.getCheckOutTime().isBefore(STANDARD_CHECK_OUT_TIME)) {
                    status = 3;
                }
            }
            attendance.setStatus(status);
        }
        
        attendance.setLocation(createAttendanceDTO.getLocation());
        attendance.setRemark(createAttendanceDTO.getRemark());
        attendance.setDeleted(0);
        attendance.setCreateTime(LocalDateTime.now());
        attendance.setUpdateTime(LocalDateTime.now());
        
        save(attendance);
        log.info("管理员创建考勤记录成功，用户ID: {}, 日期: {}", createAttendanceDTO.getUserId(), createAttendanceDTO.getDate());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAttendance(Long id, UpdateAttendanceDTO updateAttendanceDTO) {
        Attendance attendance = getById(id);
        if (attendance == null || attendance.getDeleted() == 1) {
            throw new BusinessException("考勤记录不存在");
        }

        if (updateAttendanceDTO.getUserId() != null) {
            attendance.setUserId(updateAttendanceDTO.getUserId());
        }
        if (updateAttendanceDTO.getDate() != null) {
            attendance.setDate(updateAttendanceDTO.getDate());
        }
        if (updateAttendanceDTO.getCheckInTime() != null) {
            attendance.setCheckInTime(updateAttendanceDTO.getCheckInTime());
        }
        if (updateAttendanceDTO.getCheckOutTime() != null) {
            attendance.setCheckOutTime(updateAttendanceDTO.getCheckOutTime());
        }
        if (updateAttendanceDTO.getStatus() != null) {
            attendance.setStatus(updateAttendanceDTO.getStatus());
        }
        if (updateAttendanceDTO.getLocation() != null) {
            attendance.setLocation(updateAttendanceDTO.getLocation());
        }
        if (updateAttendanceDTO.getRemark() != null) {
            attendance.setRemark(updateAttendanceDTO.getRemark());
        }
        
        attendance.setUpdateTime(LocalDateTime.now());
        updateById(attendance);
        log.info("管理员更新考勤记录成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAttendance(Long id) {
        Attendance attendance = getById(id);
        if (attendance == null || attendance.getDeleted() == 1) {
            throw new BusinessException("考勤记录不存在");
        }
        
        attendance.setDeleted(1);
        attendance.setUpdateTime(LocalDateTime.now());
        updateById(attendance);
        log.info("管理员删除考勤记录成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAttendances(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        
        LambdaUpdateWrapper<Attendance> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(Attendance::getId, ids)
                .set(Attendance::getDeleted, 1)
                .set(Attendance::getUpdateTime, LocalDateTime.now());
        
        update(updateWrapper);
        log.info("管理员批量删除考勤记录成功，数量: {}", ids.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addComment(Long id, String adminComment, Long adminId) {
        Attendance attendance = getById(id);
        if (attendance == null || attendance.getDeleted() == 1) {
            throw new BusinessException("考勤记录不存在");
        }
        
        attendance.setAdminComment(adminComment);
        attendance.setCommentAdminId(adminId);
        attendance.setCommentTime(LocalDateTime.now());
        attendance.setUpdateTime(LocalDateTime.now());
        
        updateById(attendance);
        log.info("管理员添加批注成功，考勤记录ID: {}, 管理员ID: {}", id, adminId);
    }

    @Override
    public Page<Attendance> queryAllAttendances(AttendanceQueryDTO queryDTO) {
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
    public Page<Attendance> queryDeletedAttendances(AttendanceQueryDTO queryDTO) {
        Page<Attendance> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        
        LambdaQueryWrapper<Attendance> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Attendance::getDeleted, 1);
        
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
        
        queryWrapper.orderByDesc(Attendance::getUpdateTime);
        
        return page(page, queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreAttendance(Long id) {
        Attendance attendance = getById(id);
        if (attendance == null || attendance.getDeleted() == 0) {
            throw new BusinessException("考勤记录不存在或未被删除");
        }
        
        attendance.setDeleted(0);
        attendance.setUpdateTime(LocalDateTime.now());
        updateById(attendance);
        log.info("管理员恢复考勤记录成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreAttendances(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        
        LambdaUpdateWrapper<Attendance> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(Attendance::getId, ids)
                .set(Attendance::getDeleted, 0)
                .set(Attendance::getUpdateTime, LocalDateTime.now());
        
        update(updateWrapper);
        log.info("管理员批量恢复考勤记录成功，数量: {}", ids.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void permanentDeleteAttendance(Long id) {
        Attendance attendance = getById(id);
        if (attendance == null) {
            throw new BusinessException("考勤记录不存在");
        }
        
        removeById(id);
        log.info("管理员永久删除考勤记录成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void permanentDeleteAttendances(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        
        removeByIds(ids);
        log.info("管理员批量永久删除考勤记录成功，数量: {}", ids.size());
    }
}
