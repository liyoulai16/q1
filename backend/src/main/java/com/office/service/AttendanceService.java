package com.office.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.office.dto.AttendanceQueryDTO;
import com.office.dto.CheckInDTO;
import com.office.dto.CreateAttendanceDTO;
import com.office.dto.UpdateAttendanceDTO;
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
    
    void createAttendance(CreateAttendanceDTO createAttendanceDTO);
    
    void updateAttendance(Long id, UpdateAttendanceDTO updateAttendanceDTO);
    
    void deleteAttendance(Long id);
    
    void deleteAttendances(List<Long> ids);
    
    void addComment(Long id, String adminComment, Long adminId);
    
    Page<Attendance> queryAllAttendances(AttendanceQueryDTO queryDTO);
    
    Page<Attendance> queryDeletedAttendances(AttendanceQueryDTO queryDTO);
    
    void restoreAttendance(Long id);
    
    void restoreAttendances(List<Long> ids);
    
    void permanentDeleteAttendance(Long id);
    
    void permanentDeleteAttendances(List<Long> ids);
}
