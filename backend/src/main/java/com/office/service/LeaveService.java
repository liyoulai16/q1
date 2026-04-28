package com.office.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.office.dto.ApproveLeaveDTO;
import com.office.dto.CreateLeaveDTO;
import com.office.dto.LeaveQueryDTO;
import com.office.dto.UpdateLeaveDTO;
import com.office.entity.Leave;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface LeaveService extends IService<Leave> {
    
    void createLeave(Long userId, CreateLeaveDTO createLeaveDTO);
    
    void updateLeave(Long id, Long userId, UpdateLeaveDTO updateLeaveDTO);
    
    void cancelLeave(Long id, Long userId);
    
    Page<Leave> queryUserLeaves(Long userId, LeaveQueryDTO queryDTO);
    
    Leave getLeaveById(Long id, Long userId);
    
    void approveLeave(Long id, Long approverId, ApproveLeaveDTO approveLeaveDTO);
    
    Page<Leave> queryAllLeaves(LeaveQueryDTO queryDTO);
    
    Page<Leave> queryDeletedLeaves(LeaveQueryDTO queryDTO);
    
    void deleteLeave(Long id);
    
    void deleteLeaves(List<Long> ids);
    
    void restoreLeave(Long id);
    
    void restoreLeaves(List<Long> ids);
    
    void permanentDeleteLeave(Long id);
    
    void permanentDeleteLeaves(List<Long> ids);
    
    Map<String, Object> getLeaveStatistics(Long userId, LocalDate date);
    
    Map<String, Object> getAllLeaveStatistics(LocalDate startDate, LocalDate endDate);
}
