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
public class ProjectServiceImpl extends ServiceImpl<ProjectMapper, Project> 
        implements ProjectService {

    private final ProjectMemberMapper projectMemberMapper;
    private final ProjectProgressMapper projectProgressMapper;
    private final TaskMapper taskMapper;
    private final TaskMemberMapper taskMemberMapper;

    @Override
    public Page<Project> queryProjects(ProjectQueryDTO queryDTO, Long currentUserId, boolean isAdmin) {
        Page<Project> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        
        LambdaQueryWrapper<Project> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Project::getDeleted, 0);
        
        if (!isAdmin) {
            List<Long> accessibleProjectIds = getAccessibleProjectIds(currentUserId);
            if (accessibleProjectIds.isEmpty()) {
                return new Page<>();
            }
            queryWrapper.in(Project::getId, accessibleProjectIds);
        }
        
        if (StringUtils.hasText(queryDTO.getName())) {
            queryWrapper.like(Project::getName, queryDTO.getName());
        }
        if (queryDTO.getCreatorId() != null) {
            queryWrapper.eq(Project::getCreatorId, queryDTO.getCreatorId());
        }
        if (queryDTO.getStatus() != null) {
            queryWrapper.eq(Project::getStatus, queryDTO.getStatus());
        }
        if (queryDTO.getStartTime() != null) {
            queryWrapper.ge(Project::getCreateTime, queryDTO.getStartTime());
        }
        if (queryDTO.getEndTime() != null) {
            queryWrapper.le(Project::getCreateTime, queryDTO.getEndTime());
        }
        
        queryWrapper.orderByDesc(Project::getCreateTime);
        
        return page(page, queryWrapper);
    }

    private List<Long> getAccessibleProjectIds(Long userId) {
        LambdaQueryWrapper<ProjectMember> memberWrapper = new LambdaQueryWrapper<>();
        memberWrapper.eq(ProjectMember::getUserId, userId)
                .eq(ProjectMember::getDeleted, 0);
        List<ProjectMember> members = projectMemberMapper.selectList(memberWrapper);
        
        List<Long> projectIds = members.stream()
                .map(ProjectMember::getProjectId)
                .collect(Collectors.toList());
        
        LambdaQueryWrapper<Project> creatorWrapper = new LambdaQueryWrapper<>();
        creatorWrapper.eq(Project::getCreatorId, userId)
                .eq(Project::getDeleted, 0);
        List<Project> createdProjects = list(creatorWrapper);
        
        for (Project project : createdProjects) {
            if (!projectIds.contains(project.getId())) {
                projectIds.add(project.getId());
            }
        }
        
        return projectIds;
    }

    @Override
    public Page<Project> queryDeletedProjects(ProjectQueryDTO queryDTO) {
        Page<Project> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        
        LambdaQueryWrapper<Project> queryWrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(queryDTO.getName())) {
            queryWrapper.like(Project::getName, queryDTO.getName());
        }
        if (queryDTO.getStatus() != null) {
            queryWrapper.eq(Project::getStatus, queryDTO.getStatus());
        }
        
        queryWrapper.orderByDesc(Project::getUpdateTime);
        
        return baseMapper.selectDeletedPage(page, queryWrapper);
    }

    @Override
    public Project getProjectById(Long id, Long currentUserId, boolean isAdmin) {
        Project project = getById(id);
        if (project == null || project.getDeleted() == 1) {
            throw new BusinessException("项目不存在");
        }
        
        if (!isAdmin && !hasAccessToProject(id, currentUserId)) {
            throw new BusinessException("无权限访问此项目");
        }
        
        return project;
    }

    private boolean hasAccessToProject(Long projectId, Long userId) {
        Project project = getById(projectId);
        if (project == null) {
            return false;
        }
        
        if (project.getCreatorId().equals(userId)) {
            return true;
        }
        
        LambdaQueryWrapper<ProjectMember> memberWrapper = new LambdaQueryWrapper<>();
        memberWrapper.eq(ProjectMember::getProjectId, projectId)
                .eq(ProjectMember::getUserId, userId)
                .eq(ProjectMember::getDeleted, 0);
        ProjectMember member = projectMemberMapper.selectOne(memberWrapper);
        
        return member != null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createProject(CreateProjectDTO createProjectDTO, Long creatorId) {
        Project project = new Project();
        BeanUtils.copyProperties(createProjectDTO, project);
        
        project.setCreatorId(creatorId);
        
        if (project.getStatus() == null) {
            project.setStatus(1);
        }
        if (project.getProgress() == null) {
            project.setProgress(0);
        }
        
        project.setDeleted(0);
        project.setCreateTime(LocalDateTime.now());
        project.setUpdateTime(LocalDateTime.now());
        
        save(project);
        
        ProjectMember creatorMember = new ProjectMember();
        creatorMember.setProjectId(project.getId());
        creatorMember.setUserId(creatorId);
        creatorMember.setRole(1);
        creatorMember.setJoinTime(LocalDateTime.now());
        creatorMember.setDeleted(0);
        creatorMember.setCreateTime(LocalDateTime.now());
        creatorMember.setUpdateTime(LocalDateTime.now());
        projectMemberMapper.insert(creatorMember);
        
        if (createProjectDTO.getMemberIds() != null && !createProjectDTO.getMemberIds().isEmpty()) {
            for (Long memberId : createProjectDTO.getMemberIds()) {
                if (!memberId.equals(creatorId)) {
                    ProjectMember member = new ProjectMember();
                    member.setProjectId(project.getId());
                    member.setUserId(memberId);
                    member.setRole(2);
                    member.setJoinTime(LocalDateTime.now());
                    member.setDeleted(0);
                    member.setCreateTime(LocalDateTime.now());
                    member.setUpdateTime(LocalDateTime.now());
                    projectMemberMapper.insert(member);
                }
            }
        }
        
        if (createProjectDTO.getResponsibleUserId() != null 
                && !createProjectDTO.getResponsibleUserId().equals(creatorId)) {
            LambdaUpdateWrapper<ProjectMember> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(ProjectMember::getProjectId, project.getId())
                    .eq(ProjectMember::getUserId, createProjectDTO.getResponsibleUserId())
                    .set(ProjectMember::getRole, 1)
                    .set(ProjectMember::getUpdateTime, LocalDateTime.now());
            projectMemberMapper.update(null, updateWrapper);
        }
        
        addProjectProgress(project.getId(), creatorId, 1, "创建项目", null, null, null, null);
        
        log.info("创建项目成功，名称: {}, ID: {}", project.getName(), project.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProject(Long id, UpdateProjectDTO updateProjectDTO, Long currentUserId, boolean isAdmin) {
        Project project = getProjectById(id, currentUserId, isAdmin);
        
        if (!isAdmin && !project.getCreatorId().equals(currentUserId)) {
            if (!isProjectMember(id, currentUserId, 1)) {
                throw new BusinessException("无权限修改此项目");
            }
        }

        LambdaUpdateWrapper<Project> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Project::getId, id);

        if (updateProjectDTO.getName() != null) {
            updateWrapper.set(Project::getName, updateProjectDTO.getName());
        }
        if (updateProjectDTO.getDescription() != null) {
            updateWrapper.set(Project::getDescription, updateProjectDTO.getDescription());
        }
        if (updateProjectDTO.getLogo() != null) {
            updateWrapper.set(Project::getLogo, updateProjectDTO.getLogo());
        }
        if (updateProjectDTO.getStatus() != null) {
            updateWrapper.set(Project::getStatus, updateProjectDTO.getStatus());
        }
        if (updateProjectDTO.getProgress() != null) {
            if (updateProjectDTO.getProgress() < 0 || updateProjectDTO.getProgress() > 100) {
                throw new BusinessException("进度值必须在0-100之间");
            }
            updateWrapper.set(Project::getProgress, updateProjectDTO.getProgress());
        }
        if (updateProjectDTO.getStartTime() != null) {
            updateWrapper.set(Project::getStartTime, updateProjectDTO.getStartTime());
        }
        if (updateProjectDTO.getEndTime() != null) {
            updateWrapper.set(Project::getEndTime, updateProjectDTO.getEndTime());
        }
        
        updateWrapper.set(Project::getUpdateTime, LocalDateTime.now());

        update(updateWrapper);
        
        addProjectProgress(id, currentUserId, 2, "更新项目信息", null, null, null, null);
        
        log.info("更新项目成功，ID: {}", id);
    }

    private boolean isProjectMember(Long projectId, Long userId, int minRole) {
        LambdaQueryWrapper<ProjectMember> memberWrapper = new LambdaQueryWrapper<>();
        memberWrapper.eq(ProjectMember::getProjectId, projectId)
                .eq(ProjectMember::getUserId, userId)
                .eq(ProjectMember::getDeleted, 0)
                .le(ProjectMember::getRole, minRole);
        ProjectMember member = projectMemberMapper.selectOne(memberWrapper);
        return member != null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteProject(Long id, Long currentUserId, boolean isAdmin) {
        Project project = getProjectById(id, currentUserId, isAdmin);
        
        if (!isAdmin && !project.getCreatorId().equals(currentUserId)) {
            throw new BusinessException("无权限删除此项目");
        }
        
        removeById(id);
        
        addProjectProgress(id, currentUserId, 2, "删除项目", null, null, null, null);
        
        log.info("删除项目成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteProjects(List<Long> ids, Long currentUserId, boolean isAdmin) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("项目ID列表不能为空");
        }
        
        for (Long id : ids) {
            try {
                deleteProject(id, currentUserId, isAdmin);
            } catch (Exception e) {
                log.warn("删除项目失败，ID: {}, 原因: {}", id, e.getMessage());
            }
        }
        
        log.info("批量删除项目成功，IDs: {}", ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void advanceProject(AdvanceProjectDTO advanceProjectDTO, Long currentUserId) {
        Long projectId = advanceProjectDTO.getProjectId();
        Project project = getById(projectId);
        
        if (project == null || project.getDeleted() == 1) {
            throw new BusinessException("项目不存在");
        }
        
        if (!hasAccessToProject(projectId, currentUserId)) {
            throw new BusinessException("无权限操作此项目");
        }

        LambdaUpdateWrapper<Project> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Project::getId, projectId);
        
        Integer oldStatus = project.getStatus();
        Integer oldProgress = project.getProgress();
        Integer newStatus = null;
        Integer newProgress = null;
        String actionContent = advanceProjectDTO.getRemark();
        
        if (advanceProjectDTO.getNewStatus() != null) {
            newStatus = advanceProjectDTO.getNewStatus();
            updateWrapper.set(Project::getStatus, newStatus);
            
            if (newStatus == 3) {
                updateWrapper.set(Project::getProgress, 100);
                updateWrapper.set(Project::getActualEndTime, LocalDateTime.now());
                newProgress = 100;
            }
        }
        
        if (advanceProjectDTO.getProgress() != null) {
            if (advanceProjectDTO.getProgress() < 0 || advanceProjectDTO.getProgress() > 100) {
                throw new BusinessException("进度值必须在0-100之间");
            }
            newProgress = advanceProjectDTO.getProgress();
            updateWrapper.set(Project::getProgress, newProgress);
        }
        
        updateWrapper.set(Project::getUpdateTime, LocalDateTime.now());
        update(updateWrapper);
        
        if (actionContent == null || actionContent.isEmpty()) {
            if (newStatus != null && !newStatus.equals(oldStatus)) {
                actionContent = "状态变更: " + getStatusName(oldStatus) + " -> " + getStatusName(newStatus);
            } else if (newProgress != null && !newProgress.equals(oldProgress)) {
                actionContent = "进度更新: " + oldProgress + "% -> " + newProgress + "%";
            } else {
                actionContent = "推进项目";
            }
        }
        
        addProjectProgress(projectId, currentUserId, 8, actionContent, oldStatus, newStatus, oldProgress, newProgress);
        
        log.info("推进项目成功，ID: {}", projectId);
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
    public void addProjectMember(Long projectId, Long userId, Integer role, Long currentUserId, boolean isAdmin) {
        Project project = getProjectById(projectId, currentUserId, isAdmin);
        
        if (!isAdmin && !project.getCreatorId().equals(currentUserId)) {
            if (!isProjectMember(projectId, currentUserId, 1)) {
                throw new BusinessException("无权限添加项目成员");
            }
        }
        
        LambdaQueryWrapper<ProjectMember> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ProjectMember::getProjectId, projectId)
                .eq(ProjectMember::getUserId, userId);
        ProjectMember existingMember = projectMemberMapper.selectOne(queryWrapper);
        
        if (existingMember != null) {
            if (existingMember.getDeleted() == 1) {
                LambdaUpdateWrapper<ProjectMember> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(ProjectMember::getId, existingMember.getId())
                        .set(ProjectMember::getDeleted, 0)
                        .set(ProjectMember::getRole, role != null ? role : 2)
                        .set(ProjectMember::getUpdateTime, LocalDateTime.now());
                projectMemberMapper.update(null, updateWrapper);
                
                addProjectProgress(projectId, currentUserId, 5, "重新添加成员: 用户ID=" + userId, null, null, null, null);
                log.info("重新添加项目成员成功，项目ID: {}, 用户ID: {}", projectId, userId);
            } else {
                throw new BusinessException("该用户已是项目成员");
            }
        } else {
            ProjectMember member = new ProjectMember();
            member.setProjectId(projectId);
            member.setUserId(userId);
            member.setRole(role != null ? role : 2);
            member.setJoinTime(LocalDateTime.now());
            member.setDeleted(0);
            member.setCreateTime(LocalDateTime.now());
            member.setUpdateTime(LocalDateTime.now());
            projectMemberMapper.insert(member);
            
            addProjectProgress(projectId, currentUserId, 5, "添加成员: 用户ID=" + userId, null, null, null, null);
            log.info("添加项目成员成功，项目ID: {}, 用户ID: {}", projectId, userId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addProjectMembers(AddProjectMemberDTO addProjectMemberDTO, Long currentUserId, boolean isAdmin) {
        Long projectId = addProjectMemberDTO.getProjectId();
        List<Long> userIds = addProjectMemberDTO.getUserIds();
        Integer role = addProjectMemberDTO.getRole() != null ? addProjectMemberDTO.getRole() : 2;
        
        if (userIds == null || userIds.isEmpty()) {
            throw new BusinessException("用户ID列表不能为空");
        }
        
        for (Long userId : userIds) {
            try {
                addProjectMember(projectId, userId, role, currentUserId, isAdmin);
            } catch (Exception e) {
                log.warn("添加项目成员失败，项目ID: {}, 用户ID: {}, 原因: {}", projectId, userId, e.getMessage());
            }
        }
        
        log.info("批量添加项目成员成功，项目ID: {}, 用户IDs: {}", projectId, userIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeProjectMember(Long projectId, Long userId, Long currentUserId, boolean isAdmin) {
        Project project = getProjectById(projectId, currentUserId, isAdmin);
        
        if (!isAdmin && !project.getCreatorId().equals(currentUserId)) {
            if (!isProjectMember(projectId, currentUserId, 1)) {
                throw new BusinessException("无权限移除项目成员");
            }
        }
        
        if (project.getCreatorId().equals(userId)) {
            throw new BusinessException("不能移除项目创建者");
        }
        
        LambdaQueryWrapper<ProjectMember> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ProjectMember::getProjectId, projectId)
                .eq(ProjectMember::getUserId, userId)
                .eq(ProjectMember::getDeleted, 0);
        ProjectMember member = projectMemberMapper.selectOne(queryWrapper);
        
        if (member == null) {
            throw new BusinessException("该用户不是项目成员");
        }
        
        LambdaUpdateWrapper<ProjectMember> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(ProjectMember::getId, member.getId())
                .set(ProjectMember::getDeleted, 1)
                .set(ProjectMember::getUpdateTime, LocalDateTime.now());
        projectMemberMapper.update(null, updateWrapper);
        
        addProjectProgress(projectId, currentUserId, 6, "移除成员: 用户ID=" + userId, null, null, null, null);
        
        log.info("移除项目成员成功，项目ID: {}, 用户ID: {}", projectId, userId);
    }

    @Override
    public List<ProjectMember> getProjectMembers(Long projectId) {
        LambdaQueryWrapper<ProjectMember> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ProjectMember::getProjectId, projectId)
                .eq(ProjectMember::getDeleted, 0)
                .orderByAsc(ProjectMember::getRole, ProjectMember::getJoinTime);
        return projectMemberMapper.selectList(queryWrapper);
    }

    @Override
    public List<ProjectProgress> getProjectProgress(Long projectId) {
        LambdaQueryWrapper<ProjectProgress> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ProjectProgress::getProjectId, projectId)
                .eq(ProjectProgress::getDeleted, 0)
                .orderByDesc(ProjectProgress::getCreateTime);
        return projectProgressMapper.selectList(queryWrapper);
    }

    @Override
    public List<Task> getProjectTasks(Long projectId, Long currentUserId, boolean isAdmin) {
        LambdaQueryWrapper<Task> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Task::getProjectId, projectId)
                .eq(Task::getDeleted, 0)
                .orderByDesc(Task::getPriority, Task::getCreateTime);
        
        return taskMapper.selectList(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void calculateProjectProgress(Long projectId) {
        Project project = getById(projectId);
        if (project == null || project.getDeleted() == 1) {
            return;
        }
        
        LambdaQueryWrapper<Task> taskWrapper = new LambdaQueryWrapper<>();
        taskWrapper.eq(Task::getProjectId, projectId)
                .eq(Task::getDeleted, 0);
        List<Task> tasks = taskMapper.selectList(taskWrapper);
        
        if (tasks.isEmpty()) {
            return;
        }
        
        int totalProgress = 0;
        int completedTasks = 0;
        
        for (Task task : tasks) {
            totalProgress += task.getProgress() != null ? task.getProgress() : 0;
            if (task.getStatus() != null && task.getStatus() == 3) {
                completedTasks++;
            }
        }
        
        int avgProgress = totalProgress / tasks.size();
        
        LambdaUpdateWrapper<Project> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Project::getId, projectId)
                .set(Project::getProgress, avgProgress)
                .set(Project::getUpdateTime, LocalDateTime.now());
        update(updateWrapper);
        
        log.info("计算项目进度成功，项目ID: {}, 平均进度: {}%", projectId, avgProgress);
    }

    private void addProjectProgress(Long projectId, Long userId, Integer actionType, String actionContent,
                                     Integer oldStatus, Integer newStatus, Integer oldProgress, Integer newProgress) {
        ProjectProgress progress = new ProjectProgress();
        progress.setProjectId(projectId);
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
        projectProgressMapper.insert(progress);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreProject(Long id) {
        int rows = baseMapper.restoreById(id);
        if (rows == 0) {
            throw new BusinessException("项目不存在或未删除");
        }
        
        log.info("恢复项目成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreProjects(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("项目ID列表不能为空");
        }
        
        baseMapper.restoreByIds(ids);
        log.info("批量恢复项目成功，IDs: {}", ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void permanentDeleteProject(Long id) {
        Project project = baseMapper.selectDeletedById(id);
        if (project == null) {
            throw new BusinessException("项目不存在或未删除");
        }
        
        int rows = baseMapper.permanentDeleteById(id);
        if (rows == 0) {
            throw new BusinessException("项目不存在或未删除");
        }
        
        log.info("永久删除项目成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void permanentDeleteProjects(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("项目ID列表不能为空");
        }
        
        baseMapper.permanentDeleteByIds(ids);
        log.info("批量永久删除项目成功，IDs: {}", ids);
    }
}
