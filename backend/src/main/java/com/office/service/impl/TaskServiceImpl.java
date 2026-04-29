package com.office.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.office.dto.*;
import com.office.entity.*;
import com.office.exception.BusinessException;
import com.office.mapper.*;
import com.office.service.ProjectService;
import com.office.service.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskServiceImpl extends ServiceImpl<TaskMapper, Task> 
        implements TaskService {

    private final TaskMemberMapper taskMemberMapper;
    private final TaskProgressMapper taskProgressMapper;
    private final ProjectService projectService;

    @Override
    public Page<Task> queryTasks(TaskQueryDTO queryDTO, Long currentUserId, boolean isAdmin) {
        Page<Task> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        
        LambdaQueryWrapper<Task> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Task::getDeleted, 0);
        
        if (!isAdmin) {
            List<Long> accessibleTaskIds = getAccessibleTaskIds(currentUserId);
            if (accessibleTaskIds.isEmpty()) {
                return new Page<>();
            }
            queryWrapper.in(Task::getId, accessibleTaskIds);
        }
        
        if (StringUtils.hasText(queryDTO.getTitle())) {
            queryWrapper.like(Task::getTitle, queryDTO.getTitle());
        }
        if (queryDTO.getCreatorId() != null) {
            queryWrapper.eq(Task::getCreatorId, queryDTO.getCreatorId());
        }
        if (queryDTO.getProjectId() != null) {
            queryWrapper.eq(Task::getProjectId, queryDTO.getProjectId());
        }
        if (queryDTO.getPriority() != null) {
            queryWrapper.eq(Task::getPriority, queryDTO.getPriority());
        }
        if (queryDTO.getStatus() != null) {
            queryWrapper.eq(Task::getStatus, queryDTO.getStatus());
        }
        if (queryDTO.getStartTime() != null) {
            queryWrapper.ge(Task::getCreateTime, queryDTO.getStartTime());
        }
        if (queryDTO.getEndTime() != null) {
            queryWrapper.le(Task::getCreateTime, queryDTO.getEndTime());
        }
        
        queryWrapper.orderByDesc(Task::getPriority, Task::getCreateTime);
        
        return page(page, queryWrapper);
    }

    private List<Long> getAccessibleTaskIds(Long userId) {
        LambdaQueryWrapper<TaskMember> memberWrapper = new LambdaQueryWrapper<>();
        memberWrapper.eq(TaskMember::getUserId, userId)
                .eq(TaskMember::getDeleted, 0);
        List<TaskMember> members = taskMemberMapper.selectList(memberWrapper);
        
        List<Long> taskIds = members.stream()
                .map(TaskMember::getTaskId)
                .collect(Collectors.toList());
        
        LambdaQueryWrapper<Task> creatorWrapper = new LambdaQueryWrapper<>();
        creatorWrapper.eq(Task::getCreatorId, userId)
                .eq(Task::getDeleted, 0);
        List<Task> createdTasks = list(creatorWrapper);
        
        for (Task task : createdTasks) {
            if (!taskIds.contains(task.getId())) {
                taskIds.add(task.getId());
            }
        }
        
        return taskIds;
    }

    @Override
    public Page<Task> queryDeletedTasks(TaskQueryDTO queryDTO) {
        Page<Task> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        
        LambdaQueryWrapper<Task> queryWrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(queryDTO.getTitle())) {
            queryWrapper.like(Task::getTitle, queryDTO.getTitle());
        }
        if (queryDTO.getProjectId() != null) {
            queryWrapper.eq(Task::getProjectId, queryDTO.getProjectId());
        }
        if (queryDTO.getPriority() != null) {
            queryWrapper.eq(Task::getPriority, queryDTO.getPriority());
        }
        if (queryDTO.getStatus() != null) {
            queryWrapper.eq(Task::getStatus, queryDTO.getStatus());
        }
        
        queryWrapper.orderByDesc(Task::getUpdateTime);
        
        return baseMapper.selectDeletedPage(page, queryWrapper);
    }

    @Override
    public Task getTaskById(Long id, Long currentUserId, boolean isAdmin) {
        Task task = getById(id);
        if (task == null || task.getDeleted() == 1) {
            throw new BusinessException("任务不存在");
        }
        
        if (!isAdmin && !hasAccessToTask(id, currentUserId)) {
            throw new BusinessException("无权限访问此任务");
        }
        
        return task;
    }

    private boolean hasAccessToTask(Long taskId, Long userId) {
        Task task = getById(taskId);
        if (task == null) {
            return false;
        }
        
        if (task.getCreatorId().equals(userId)) {
            return true;
        }
        
        LambdaQueryWrapper<TaskMember> memberWrapper = new LambdaQueryWrapper<>();
        memberWrapper.eq(TaskMember::getTaskId, taskId)
                .eq(TaskMember::getUserId, userId)
                .eq(TaskMember::getDeleted, 0);
        TaskMember member = taskMemberMapper.selectOne(memberWrapper);
        
        return member != null;
    }

    private void addTaskMemberSafely(Long taskId, Long userId, Integer role) {
        LambdaQueryWrapper<TaskMember> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TaskMember::getTaskId, taskId)
                .eq(TaskMember::getUserId, userId);
        TaskMember existingMember = taskMemberMapper.selectOne(queryWrapper);
        
        if (existingMember != null) {
            if (existingMember.getDeleted() == 1) {
                LambdaUpdateWrapper<TaskMember> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(TaskMember::getId, existingMember.getId())
                        .set(TaskMember::getDeleted, 0)
                        .set(TaskMember::getRole, role != null ? role : 2)
                        .set(TaskMember::getUpdateTime, LocalDateTime.now());
                taskMemberMapper.update(null, updateWrapper);
                log.info("恢复任务成员成功，任务ID: {}, 用户ID: {}", taskId, userId);
            } else {
                if (role != null && !role.equals(existingMember.getRole())) {
                    LambdaUpdateWrapper<TaskMember> updateWrapper = new LambdaUpdateWrapper<>();
                    updateWrapper.eq(TaskMember::getId, existingMember.getId())
                            .set(TaskMember::getRole, role)
                            .set(TaskMember::getUpdateTime, LocalDateTime.now());
                    taskMemberMapper.update(null, updateWrapper);
                }
                log.info("任务成员已存在，跳过插入，任务ID: {}, 用户ID: {}", taskId, userId);
            }
        } else {
            TaskMember member = new TaskMember();
            member.setTaskId(taskId);
            member.setUserId(userId);
            member.setRole(role != null ? role : 2);
            member.setJoinTime(LocalDateTime.now());
            member.setDeleted(0);
            member.setCreateTime(LocalDateTime.now());
            member.setUpdateTime(LocalDateTime.now());
            taskMemberMapper.insert(member);
            log.info("添加任务成员成功，任务ID: {}, 用户ID: {}", taskId, userId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createTask(CreateTaskDTO createTaskDTO, Long creatorId) {
        Task task = new Task();
        BeanUtils.copyProperties(createTaskDTO, task);
        
        task.setCreatorId(creatorId);
        
        if (task.getPriority() == null) {
            task.setPriority(2);
        }
        if (task.getStatus() == null) {
            task.setStatus(1);
        }
        if (task.getProgress() == null) {
            task.setProgress(0);
        }
        
        task.setDeleted(0);
        task.setCreateTime(LocalDateTime.now());
        task.setUpdateTime(LocalDateTime.now());
        
        save(task);
        
        addTaskMemberSafely(task.getId(), creatorId, 1);
        
        if (createTaskDTO.getMemberIds() != null && !createTaskDTO.getMemberIds().isEmpty()) {
            java.util.Set<Long> uniqueMemberIds = new java.util.HashSet<>(createTaskDTO.getMemberIds());
            for (Long memberId : uniqueMemberIds) {
                if (!memberId.equals(creatorId)) {
                    addTaskMemberSafely(task.getId(), memberId, 2);
                }
            }
        }
        
        if (createTaskDTO.getResponsibleUserId() != null 
                && !createTaskDTO.getResponsibleUserId().equals(creatorId)) {
            addTaskMemberSafely(task.getId(), createTaskDTO.getResponsibleUserId(), 1);
        }
        
        addTaskProgress(task.getId(), creatorId, 1, "创建任务", null, null, null, null);
        
        if (task.getProjectId() != null) {
            projectService.calculateProjectProgress(task.getProjectId());
        }
        
        log.info("创建任务成功，标题: {}, ID: {}", task.getTitle(), task.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTask(Long id, UpdateTaskDTO updateTaskDTO, Long currentUserId, boolean isAdmin) {
        Task task = getTaskById(id, currentUserId, isAdmin);
        
        if (!isAdmin && !task.getCreatorId().equals(currentUserId)) {
            if (!isTaskMember(id, currentUserId, 1)) {
                throw new BusinessException("无权限修改此任务");
            }
        }

        Long oldProjectId = task.getProjectId();

        LambdaUpdateWrapper<Task> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Task::getId, id);

        if (updateTaskDTO.getTitle() != null) {
            updateWrapper.set(Task::getTitle, updateTaskDTO.getTitle());
        }
        if (updateTaskDTO.getDescription() != null) {
            updateWrapper.set(Task::getDescription, updateTaskDTO.getDescription());
        }
        if (updateTaskDTO.getProjectId() != null) {
            updateWrapper.set(Task::getProjectId, updateTaskDTO.getProjectId());
        }
        if (updateTaskDTO.getPriority() != null) {
            updateWrapper.set(Task::getPriority, updateTaskDTO.getPriority());
        }
        if (updateTaskDTO.getStatus() != null) {
            updateWrapper.set(Task::getStatus, updateTaskDTO.getStatus());
        }
        if (updateTaskDTO.getProgress() != null) {
            if (updateTaskDTO.getProgress() < 0 || updateTaskDTO.getProgress() > 100) {
                throw new BusinessException("进度值必须在0-100之间");
            }
            updateWrapper.set(Task::getProgress, updateTaskDTO.getProgress());
        }
        if (updateTaskDTO.getStartTime() != null) {
            updateWrapper.set(Task::getStartTime, updateTaskDTO.getStartTime());
        }
        if (updateTaskDTO.getEndTime() != null) {
            updateWrapper.set(Task::getEndTime, updateTaskDTO.getEndTime());
        }
        if (updateTaskDTO.getParentId() != null) {
            updateWrapper.set(Task::getParentId, updateTaskDTO.getParentId());
        }
        
        updateWrapper.set(Task::getUpdateTime, LocalDateTime.now());

        update(updateWrapper);
        
        addTaskProgress(id, currentUserId, 2, "更新任务信息", null, null, null, null);
        
        if (oldProjectId != null) {
            projectService.calculateProjectProgress(oldProjectId);
        }
        if (updateTaskDTO.getProjectId() != null && !updateTaskDTO.getProjectId().equals(oldProjectId)) {
            projectService.calculateProjectProgress(updateTaskDTO.getProjectId());
        }
        
        log.info("更新任务成功，ID: {}", id);
    }

    private boolean isTaskMember(Long taskId, Long userId, int minRole) {
        LambdaQueryWrapper<TaskMember> memberWrapper = new LambdaQueryWrapper<>();
        memberWrapper.eq(TaskMember::getTaskId, taskId)
                .eq(TaskMember::getUserId, userId)
                .eq(TaskMember::getDeleted, 0)
                .le(TaskMember::getRole, minRole);
        TaskMember member = taskMemberMapper.selectOne(memberWrapper);
        return member != null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTask(Long id, Long currentUserId, boolean isAdmin) {
        Task task = getTaskById(id, currentUserId, isAdmin);
        
        if (!isAdmin && !task.getCreatorId().equals(currentUserId)) {
            throw new BusinessException("无权限删除此任务");
        }
        
        Long projectId = task.getProjectId();
        
        removeById(id);
        
        addTaskProgress(id, currentUserId, 2, "删除任务", null, null, null, null);
        
        if (projectId != null) {
            projectService.calculateProjectProgress(projectId);
        }
        
        log.info("删除任务成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTasks(List<Long> ids, Long currentUserId, boolean isAdmin) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("任务ID列表不能为空");
        }
        
        for (Long id : ids) {
            try {
                deleteTask(id, currentUserId, isAdmin);
            } catch (Exception e) {
                log.warn("删除任务失败，ID: {}, 原因: {}", id, e.getMessage());
            }
        }
        
        log.info("批量删除任务成功，IDs: {}", ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void advanceTask(AdvanceTaskDTO advanceTaskDTO, Long currentUserId) {
        Long taskId = advanceTaskDTO.getTaskId();
        Task task = getById(taskId);
        
        if (task == null || task.getDeleted() == 1) {
            throw new BusinessException("任务不存在");
        }
        
        if (!hasAccessToTask(taskId, currentUserId)) {
            throw new BusinessException("无权限操作此任务");
        }

        LambdaUpdateWrapper<Task> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Task::getId, taskId);
        
        Integer oldStatus = task.getStatus();
        Integer oldProgress = task.getProgress();
        Integer newStatus = null;
        Integer newProgress = null;
        String actionContent = advanceTaskDTO.getRemark();
        
        if (advanceTaskDTO.getNewStatus() != null) {
            newStatus = advanceTaskDTO.getNewStatus();
            updateWrapper.set(Task::getStatus, newStatus);
            
            if (newStatus == 3) {
                updateWrapper.set(Task::getProgress, 100);
                updateWrapper.set(Task::getActualEndTime, LocalDateTime.now());
                newProgress = 100;
            }
        }
        
        if (advanceTaskDTO.getProgress() != null) {
            if (advanceTaskDTO.getProgress() < 0 || advanceTaskDTO.getProgress() > 100) {
                throw new BusinessException("进度值必须在0-100之间");
            }
            newProgress = advanceTaskDTO.getProgress();
            updateWrapper.set(Task::getProgress, newProgress);
        }
        
        updateWrapper.set(Task::getUpdateTime, LocalDateTime.now());
        update(updateWrapper);
        
        if (actionContent == null || actionContent.isEmpty()) {
            if (newStatus != null && !newStatus.equals(oldStatus)) {
                actionContent = "状态变更: " + getStatusName(oldStatus) + " -> " + getStatusName(newStatus);
            } else if (newProgress != null && !newProgress.equals(oldProgress)) {
                actionContent = "进度更新: " + oldProgress + "% -> " + newProgress + "%";
            } else {
                actionContent = "推进任务";
            }
        }
        
        addTaskProgress(taskId, currentUserId, 8, actionContent, oldStatus, newStatus, oldProgress, newProgress);
        
        if (task.getProjectId() != null) {
            projectService.calculateProjectProgress(task.getProjectId());
        }
        
        log.info("推进任务成功，ID: {}", taskId);
    }

    private String getStatusName(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 1: return "待开始";
            case 2: return "进行中";
            case 3: return "已完成";
            case 4: return "已取消";
            case 5: return "已暂停";
            default: return "未知";
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addTaskMember(Long taskId, Long userId, Integer role, Long currentUserId, boolean isAdmin) {
        Task task = getTaskById(taskId, currentUserId, isAdmin);
        
        if (!isAdmin && !task.getCreatorId().equals(currentUserId)) {
            if (!isTaskMember(taskId, currentUserId, 1)) {
                throw new BusinessException("无权限添加任务成员");
            }
        }
        
        LambdaQueryWrapper<TaskMember> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TaskMember::getTaskId, taskId)
                .eq(TaskMember::getUserId, userId);
        TaskMember existingMember = taskMemberMapper.selectOne(queryWrapper);
        
        if (existingMember != null) {
            if (existingMember.getDeleted() == 1) {
                LambdaUpdateWrapper<TaskMember> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(TaskMember::getId, existingMember.getId())
                        .set(TaskMember::getDeleted, 0)
                        .set(TaskMember::getRole, role != null ? role : 2)
                        .set(TaskMember::getUpdateTime, LocalDateTime.now());
                taskMemberMapper.update(null, updateWrapper);
                
                addTaskProgress(taskId, currentUserId, 5, "重新添加成员: 用户ID=" + userId, null, null, null, null);
                log.info("重新添加任务成员成功，任务ID: {}, 用户ID: {}", taskId, userId);
            } else {
                throw new BusinessException("该用户已是任务成员");
            }
        } else {
            TaskMember member = new TaskMember();
            member.setTaskId(taskId);
            member.setUserId(userId);
            member.setRole(role != null ? role : 2);
            member.setJoinTime(LocalDateTime.now());
            member.setDeleted(0);
            member.setCreateTime(LocalDateTime.now());
            member.setUpdateTime(LocalDateTime.now());
            taskMemberMapper.insert(member);
            
            addTaskProgress(taskId, currentUserId, 5, "添加成员: 用户ID=" + userId, null, null, null, null);
            log.info("添加任务成员成功，任务ID: {}, 用户ID: {}", taskId, userId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addTaskMembers(AddTaskMemberDTO addTaskMemberDTO, Long currentUserId, boolean isAdmin) {
        Long taskId = addTaskMemberDTO.getTaskId();
        List<Long> userIds = addTaskMemberDTO.getUserIds();
        Integer role = addTaskMemberDTO.getRole() != null ? addTaskMemberDTO.getRole() : 2;
        
        if (userIds == null || userIds.isEmpty()) {
            throw new BusinessException("用户ID列表不能为空");
        }
        
        for (Long userId : userIds) {
            try {
                addTaskMember(taskId, userId, role, currentUserId, isAdmin);
            } catch (Exception e) {
                log.warn("添加任务成员失败，任务ID: {}, 用户ID: {}, 原因: {}", taskId, userId, e.getMessage());
            }
        }
        
        log.info("批量添加任务成员成功，任务ID: {}, 用户IDs: {}", taskId, userIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeTaskMember(Long taskId, Long userId, Long currentUserId, boolean isAdmin) {
        Task task = getTaskById(taskId, currentUserId, isAdmin);
        
        if (!isAdmin && !task.getCreatorId().equals(currentUserId)) {
            if (!isTaskMember(taskId, currentUserId, 1)) {
                throw new BusinessException("无权限移除任务成员");
            }
        }
        
        if (task.getCreatorId().equals(userId)) {
            throw new BusinessException("不能移除任务创建者");
        }
        
        LambdaQueryWrapper<TaskMember> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TaskMember::getTaskId, taskId)
                .eq(TaskMember::getUserId, userId)
                .eq(TaskMember::getDeleted, 0);
        TaskMember member = taskMemberMapper.selectOne(queryWrapper);
        
        if (member == null) {
            throw new BusinessException("该用户不是任务成员");
        }
        
        LambdaUpdateWrapper<TaskMember> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(TaskMember::getId, member.getId())
                .set(TaskMember::getDeleted, 1)
                .set(TaskMember::getUpdateTime, LocalDateTime.now());
        taskMemberMapper.update(null, updateWrapper);
        
        addTaskProgress(taskId, currentUserId, 6, "移除成员: 用户ID=" + userId, null, null, null, null);
        
        log.info("移除任务成员成功，任务ID: {}, 用户ID: {}", taskId, userId);
    }

    @Override
    public List<TaskMember> getTaskMembers(Long taskId) {
        LambdaQueryWrapper<TaskMember> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TaskMember::getTaskId, taskId)
                .eq(TaskMember::getDeleted, 0)
                .orderByAsc(TaskMember::getRole, TaskMember::getJoinTime);
        return taskMemberMapper.selectList(queryWrapper);
    }

    @Override
    public List<TaskProgress> getTaskProgress(Long taskId) {
        LambdaQueryWrapper<TaskProgress> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TaskProgress::getTaskId, taskId)
                .eq(TaskProgress::getDeleted, 0)
                .orderByDesc(TaskProgress::getCreateTime);
        return taskProgressMapper.selectList(queryWrapper);
    }

    private void addTaskProgress(Long taskId, Long userId, Integer actionType, String actionContent,
                                  Integer oldStatus, Integer newStatus, Integer oldProgress, Integer newProgress) {
        TaskProgress progress = new TaskProgress();
        progress.setTaskId(taskId);
        progress.setUserId(userId);
        progress.setActionType(actionType);
        progress.setActionContent(actionContent);
        progress.setOldStatus(oldStatus);
        progress.setNewStatus(newStatus);
        progress.setOldProgress(oldProgress);
        progress.setNewProgress(newProgress);
        progress.setDeleted(0);
        progress.setCreateTime(LocalDateTime.now());
        progress.setUpdateTime(LocalDateTime.now());
        taskProgressMapper.insert(progress);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreTask(Long id) {
        Task task = baseMapper.selectDeletedById(id);
        Long projectId = task != null ? task.getProjectId() : null;
        
        int rows = baseMapper.restoreById(id);
        if (rows == 0) {
            throw new BusinessException("任务不存在或未删除");
        }
        
        if (projectId != null) {
            projectService.calculateProjectProgress(projectId);
        }
        
        log.info("恢复任务成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreTasks(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("任务ID列表不能为空");
        }
        
        baseMapper.restoreByIds(ids);
        log.info("批量恢复任务成功，IDs: {}", ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void permanentDeleteTask(Long id) {
        Task task = baseMapper.selectDeletedById(id);
        if (task == null) {
            throw new BusinessException("任务不存在或未删除");
        }
        
        int rows = baseMapper.permanentDeleteById(id);
        if (rows == 0) {
            throw new BusinessException("任务不存在或未删除");
        }
        
        log.info("永久删除任务成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void permanentDeleteTasks(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("任务ID列表不能为空");
        }
        
        baseMapper.permanentDeleteByIds(ids);
        log.info("批量永久删除任务成功，IDs: {}", ids);
    }
}
