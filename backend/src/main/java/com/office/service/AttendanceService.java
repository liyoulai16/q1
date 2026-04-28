package com.office.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.office.dto.AttendanceQueryDTO;
import com.office.dto.CheckInDTO;
import com.office.entity.Attendance;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface AttendanceService extends IService<Attendance> {
    
    void checkIn(Long userId, CheckInDTO checkInDTO);
    
    void checkOut(Long userId, CheckInDTO checkInDTO);
    
    Attendance getTodayAttendance(Long userId);
    
    Page<Attendance> queryAttendances(AttendanceQueryDTO queryDTO);
    
    List<Attendance> getMonthAttendance(Long userId, LocalDate date);
    
    Map<String, Object> getAttendanceStatistics(Long userId, LocalDate date);
    
    boolean isTodayCheckedIn(Long userId);
    
    boolean isTodayCheckedOut(Long userId);
}
