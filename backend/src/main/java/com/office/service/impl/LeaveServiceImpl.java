package com.office.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.office.dto.ApproveLeaveDTO;
import com.office.dto.CreateLeaveDTO;
import com.office.dto.LeaveQueryDTO;
import com.office.dto.UpdateLeaveDTO;
import com.office.entity.Leave;
import com.office.exception.BusinessException;
import com.office.mapper.LeaveMapper;
import com.office.service.LeaveService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeaveServiceImpl extends ServiceImpl<LeaveMapper, Leave>
        implements LeaveService {

    private static final int LEAVE_STATUS_PENDING = 0;
    private static final int LEAVE_STATUS_APPROVED = 1;
    private static final int LEAVE_STATUS_REJECTED = 2;
    private static final int LEAVE_STATUS_CANCELLED = 3;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createLeave(Long userId, CreateLeaveDTO createLeaveDTO) {
        if (createLeaveDTO.getEndTime().isBefore(createLeaveDTO.getStartTime())) {
            throw new BusinessException("结束时间不能早于开始时间");
        }

        LambdaQueryWrapper<Leave> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Leave::getUserId, userId)
                .eq(Leave::getDeleted, 0)
                .and(wrapper -> wrapper
                        .eq(Leave::getStatus, LEAVE_STATUS_PENDING)
                        .or()
                        .eq(Leave::getStatus, LEAVE_STATUS_APPROVED))
                .and(wrapper -> wrapper
                        .between(Leave::getStartTime, createLeaveDTO.getStartTime(), createLeaveDTO.getEndTime())
                        .or()
                        .between(Leave::getEndTime, createLeaveDTO.getStartTime(), createLeaveDTO.getEndTime())
                        .or()
                        .and(w -> w
                                .le(Leave::getStartTime, createLeaveDTO.getStartTime())
                                .ge(Leave::getEndTime, createLeaveDTO.getEndTime())));

        if (count(queryWrapper) > 0) {
            throw new BusinessException("该时间段已有请假申请");
        }

        BigDecimal days = calculateLeaveDays(createLeaveDTO.getStartTime(), createLeaveDTO.getEndTime());

        Leave leave = new Leave();
        leave.setUserId(userId);
        leave.setType(createLeaveDTO.getType());
        leave.setStartTime(createLeaveDTO.getStartTime());
        leave.setEndTime(createLeaveDTO.getEndTime());
        leave.setDays(days);
        leave.setReason(createLeaveDTO.getReason());
        leave.setStatus(LEAVE_STATUS_PENDING);
        leave.setDeleted(0);
        leave.setCreateTime(LocalDateTime.now());
        leave.setUpdateTime(LocalDateTime.now());

        save(leave);
        log.info("用户 {} 提交请假申请成功，类型: {}, 开始时间: {}", userId, createLeaveDTO.getType(), createLeaveDTO.getStartTime());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateLeave(Long id, Long userId, UpdateLeaveDTO updateLeaveDTO) {
        Leave leave = getById(id);
        if (leave == null || leave.getDeleted() == 1) {
            throw new BusinessException("请假申请不存在");
        }
        if (!leave.getUserId().equals(userId)) {
            throw new BusinessException("无权修改此请假申请");
        }
        if (leave.getStatus() != LEAVE_STATUS_PENDING) {
            throw new BusinessException("只能修改待审批的请假申请");
        }

        if (updateLeaveDTO.getStartTime() != null) {
            leave.setStartTime(updateLeaveDTO.getStartTime());
        }
        if (updateLeaveDTO.getEndTime() != null) {
            leave.setEndTime(updateLeaveDTO.getEndTime());
        }
        if (updateLeaveDTO.getType() != null) {
            leave.setType(updateLeaveDTO.getType());
        }
        if (updateLeaveDTO.getReason() != null) {
            leave.setReason(updateLeaveDTO.getReason());
        }

        if (leave.getStartTime() != null && leave.getEndTime() != null) {
            if (leave.getEndTime().isBefore(leave.getStartTime())) {
                throw new BusinessException("结束时间不能早于开始时间");
            }
            leave.setDays(calculateLeaveDays(leave.getStartTime(), leave.getEndTime()));
        }

        leave.setUpdateTime(LocalDateTime.now());
        updateById(leave);
        log.info("用户 {} 更新请假申请成功，ID: {}", userId, id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelLeave(Long id, Long userId) {
        Leave leave = getById(id);
        if (leave == null || leave.getDeleted() == 1) {
            throw new BusinessException("请假申请不存在");
        }
        if (!leave.getUserId().equals(userId)) {
            throw new BusinessException("无权撤销此请假申请");
        }
        if (leave.getStatus() != LEAVE_STATUS_PENDING) {
            throw new BusinessException("只能撤销待审批的请假申请");
        }

        leave.setStatus(LEAVE_STATUS_CANCELLED);
        leave.setUpdateTime(LocalDateTime.now());
        updateById(leave);
        log.info("用户 {} 撤销请假申请成功，ID: {}", userId, id);
    }

    @Override
    public Page<Leave> queryUserLeaves(Long userId, LeaveQueryDTO queryDTO) {
        Page<Leave> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

        LambdaQueryWrapper<Leave> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Leave::getUserId, userId)
                .eq(Leave::getDeleted, 0);

        if (queryDTO.getType() != null) {
            queryWrapper.eq(Leave::getType, queryDTO.getType());
        }
        if (queryDTO.getStatus() != null) {
            queryWrapper.eq(Leave::getStatus, queryDTO.getStatus());
        }
        if (queryDTO.getStartDate() != null) {
            queryWrapper.ge(Leave::getStartTime, LocalDate.parse(queryDTO.getStartDate()).atStartOfDay());
        }
        if (queryDTO.getEndDate() != null) {
            queryWrapper.le(Leave::getEndTime, LocalDate.parse(queryDTO.getEndDate()).atTime(23, 59, 59));
        }

        queryWrapper.orderByDesc(Leave::getCreateTime);

        return page(page, queryWrapper);
    }

    @Override
    public Leave getLeaveById(Long id, Long userId) {
        Leave leave = getById(id);
        if (leave == null || leave.getDeleted() == 1) {
            return null;
        }
        if (!leave.getUserId().equals(userId)) {
            return null;
        }
        return leave;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveLeave(Long id, Long approverId, ApproveLeaveDTO approveLeaveDTO) {
        Leave leave = getById(id);
        if (leave == null || leave.getDeleted() == 1) {
            throw new BusinessException("请假申请不存在");
        }
        if (leave.getStatus() != LEAVE_STATUS_PENDING) {
            throw new BusinessException("只能审批待审批的请假申请");
        }

        int status = approveLeaveDTO.getStatus();
        if (status != LEAVE_STATUS_APPROVED && status != LEAVE_STATUS_REJECTED) {
            throw new BusinessException("审批状态无效");
        }

        leave.setStatus(status);
        leave.setApproverId(approverId);
        leave.setApproveComment(approveLeaveDTO.getApproveComment());
        leave.setApproveTime(LocalDateTime.now());
        leave.setUpdateTime(LocalDateTime.now());

        updateById(leave);
        log.info("管理员 {} 审批请假申请成功，ID: {}, 状态: {}", approverId, id, status);
    }

    @Override
    public Page<Leave> queryAllLeaves(LeaveQueryDTO queryDTO) {
        Page<Leave> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

        LambdaQueryWrapper<Leave> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Leave::getDeleted, 0);

        if (queryDTO.getUserId() != null) {
            queryWrapper.eq(Leave::getUserId, queryDTO.getUserId());
        }
        if (queryDTO.getType() != null) {
            queryWrapper.eq(Leave::getType, queryDTO.getType());
        }
        if (queryDTO.getStatus() != null) {
            queryWrapper.eq(Leave::getStatus, queryDTO.getStatus());
        }
        if (queryDTO.getStartDate() != null) {
            queryWrapper.ge(Leave::getStartTime, LocalDate.parse(queryDTO.getStartDate()).atStartOfDay());
        }
        if (queryDTO.getEndDate() != null) {
            queryWrapper.le(Leave::getEndTime, LocalDate.parse(queryDTO.getEndDate()).atTime(23, 59, 59));
        }

        queryWrapper.orderByDesc(Leave::getCreateTime);

        return page(page, queryWrapper);
    }

    @Override
    public Page<Leave> queryDeletedLeaves(LeaveQueryDTO queryDTO) {
        Page<Leave> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

        LambdaQueryWrapper<Leave> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Leave::getDeleted, 1);

        if (queryDTO.getUserId() != null) {
            queryWrapper.eq(Leave::getUserId, queryDTO.getUserId());
        }
        if (queryDTO.getType() != null) {
            queryWrapper.eq(Leave::getType, queryDTO.getType());
        }
        if (queryDTO.getStatus() != null) {
            queryWrapper.eq(Leave::getStatus, queryDTO.getStatus());
        }

        queryWrapper.orderByDesc(Leave::getUpdateTime);

        return page(page, queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteLeave(Long id) {
        Leave leave = getById(id);
        if (leave == null || leave.getDeleted() == 1) {
            throw new BusinessException("请假申请不存在");
        }

        leave.setDeleted(1);
        leave.setUpdateTime(LocalDateTime.now());
        updateById(leave);
        log.info("管理员删除请假申请成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteLeaves(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }

        LambdaUpdateWrapper<Leave> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(Leave::getId, ids)
                .set(Leave::getDeleted, 1)
                .set(Leave::getUpdateTime, LocalDateTime.now());

        update(updateWrapper);
        log.info("管理员批量删除请假申请成功，数量: {}", ids.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreLeave(Long id) {
        Leave leave = getById(id);
        if (leave == null || leave.getDeleted() == 0) {
            throw new BusinessException("请假申请不存在或未被删除");
        }

        leave.setDeleted(0);
        leave.setUpdateTime(LocalDateTime.now());
        updateById(leave);
        log.info("管理员恢复请假申请成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreLeaves(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }

        LambdaUpdateWrapper<Leave> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(Leave::getId, ids)
                .set(Leave::getDeleted, 0)
                .set(Leave::getUpdateTime, LocalDateTime.now());

        update(updateWrapper);
        log.info("管理员批量恢复请假申请成功，数量: {}", ids.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void permanentDeleteLeave(Long id) {
        Leave leave = getById(id);
        if (leave == null) {
            throw new BusinessException("请假申请不存在");
        }

        removeById(id);
        log.info("管理员永久删除请假申请成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void permanentDeleteLeaves(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }

        removeByIds(ids);
        log.info("管理员批量永久删除请假申请成功，数量: {}", ids.size());
    }

    @Override
    public Map<String, Object> getLeaveStatistics(Long userId, LocalDate date) {
        YearMonth yearMonth = YearMonth.from(date);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        LambdaQueryWrapper<Leave> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Leave::getUserId, userId)
                .eq(Leave::getDeleted, 0)
                .eq(Leave::getStatus, LEAVE_STATUS_APPROVED)
                .ge(Leave::getStartTime, startDate.atStartOfDay())
                .le(Leave::getEndTime, endDate.atTime(23, 59, 59));

        List<Leave> leaves = list(queryWrapper);

        Map<String, Object> statistics = new HashMap<>();
        BigDecimal totalDays = BigDecimal.ZERO;
        int totalCount = 0;
        Map<Integer, BigDecimal> typeDays = new HashMap<>();

        for (Leave leave : leaves) {
            totalDays = totalDays.add(leave.getDays());
            totalCount++;
            
            Integer type = leave.getType();
            typeDays.merge(type, leave.getDays(), BigDecimal::add);
        }

        statistics.put("totalDays", totalDays);
        statistics.put("totalCount", totalCount);
        statistics.put("typeDays", typeDays);

        return statistics;
    }

    @Override
    public Map<String, Object> getAllLeaveStatistics(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) {
            startDate = LocalDate.now().withDayOfMonth(1);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }

        LambdaQueryWrapper<Leave> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Leave::getDeleted, 0)
                .ge(Leave::getStartTime, startDate.atStartOfDay())
                .le(Leave::getEndTime, endDate.atTime(23, 59, 59));

        List<Leave> leaves = list(queryWrapper);

        Map<String, Object> statistics = new HashMap<>();
        BigDecimal totalDays = BigDecimal.ZERO;
        int totalCount = 0;
        int pendingCount = 0;
        int approvedCount = 0;
        int rejectedCount = 0;
        int cancelledCount = 0;
        Map<Integer, BigDecimal> typeDays = new HashMap<>();
        Map<Integer, Integer> typeCount = new HashMap<>();

        for (Leave leave : leaves) {
            totalCount++;
            
            if (leave.getStatus() == LEAVE_STATUS_APPROVED) {
                totalDays = totalDays.add(leave.getDays());
                
                Integer type = leave.getType();
                typeDays.merge(type, leave.getDays(), BigDecimal::add);
                typeCount.merge(type, 1, Integer::sum);
            }

            switch (leave.getStatus()) {
                case LEAVE_STATUS_PENDING:
                    pendingCount++;
                    break;
                case LEAVE_STATUS_APPROVED:
                    approvedCount++;
                    break;
                case LEAVE_STATUS_REJECTED:
                    rejectedCount++;
                    break;
                case LEAVE_STATUS_CANCELLED:
                    cancelledCount++;
                    break;
            }
        }

        statistics.put("totalDays", totalDays);
        statistics.put("totalCount", totalCount);
        statistics.put("pendingCount", pendingCount);
        statistics.put("approvedCount", approvedCount);
        statistics.put("rejectedCount", rejectedCount);
        statistics.put("cancelledCount", cancelledCount);
        statistics.put("typeDays", typeDays);
        statistics.put("typeCount", typeCount);
        statistics.put("startDate", startDate);
        statistics.put("endDate", endDate);

        return statistics;
    }

    private BigDecimal calculateLeaveDays(LocalDateTime startTime, LocalDateTime endTime) {
        Duration duration = Duration.between(startTime, endTime);
        long hours = duration.toHours();
        return BigDecimal.valueOf(hours).divide(BigDecimal.valueOf(24), 1, RoundingMode.HALF_UP);
    }
}
