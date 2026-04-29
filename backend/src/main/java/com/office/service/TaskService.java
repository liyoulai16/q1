package com.office.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.office.dto.*;
import com.office.entity.Task;
import com.office.entity.TaskMember;
import com.office.entity.TaskProgress;

import java.util.List;

public interface TaskService extends IService<Task> {
    
    Page<Task> queryTasks(TaskQueryDTO queryDTO, Long currentUserId, boolean isAdmin);
    
    Page<Task> queryDeletedTasks(TaskQueryDTO queryDTO);
    
    Task getTaskById(Long id, Long currentUserId, boolean isAdmin);
    
    void createTask(CreateTaskDTO createTaskDTO, Long creatorId);
    
    void updateTask(Long id, UpdateTaskDTO updateTaskDTO, Long currentUserId, boolean isAdmin);
    
    void deleteTask(Long id, Long currentUserId, boolean isAdmin);
    
    void deleteTasks(List<Long> ids, Long currentUserId, boolean isAdmin);
    
    void advanceTask(AdvanceTaskDTO advanceTaskDTO, Long currentUserId);
    
    void addTaskMember(Long taskId, Long userId, Integer role, Long currentUserId, boolean isAdmin);
    
    void addTaskMembers(AddTaskMemberDTO addTaskMemberDTO, Long currentUserId, boolean isAdmin);
    
    void removeTaskMember(Long taskId, Long userId, Long currentUserId, boolean isAdmin);
    
    List<TaskMember> getTaskMembers(Long taskId);
    
    List<TaskProgress> getTaskProgress(Long taskId);
    
    void restoreTask(Long id);
    
    void restoreTasks(List<Long> ids);
    
    void permanentDeleteTask(Long id);
    
    void permanentDeleteTasks(List<Long> ids);
}
