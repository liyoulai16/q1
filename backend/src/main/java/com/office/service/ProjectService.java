package com.office.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.office.dto.*;
import com.office.entity.Project;
import com.office.entity.ProjectMember;
import com.office.entity.ProjectProgress;
import com.office.entity.Task;

import java.util.List;

public interface ProjectService extends IService<Project> {
    
    Page<Project> queryProjects(ProjectQueryDTO queryDTO, Long currentUserId, boolean isAdmin);
    
    Page<Project> queryDeletedProjects(ProjectQueryDTO queryDTO);
    
    Project getProjectById(Long id, Long currentUserId, boolean isAdmin);
    
    void createProject(CreateProjectDTO createProjectDTO, Long creatorId);
    
    void updateProject(Long id, UpdateProjectDTO updateProjectDTO, Long currentUserId, boolean isAdmin);
    
    void deleteProject(Long id, Long currentUserId, boolean isAdmin);
    
    void deleteProjects(List<Long> ids, Long currentUserId, boolean isAdmin);
    
    void advanceProject(AdvanceProjectDTO advanceProjectDTO, Long currentUserId);
    
    void addProjectMember(Long projectId, Long userId, Integer role, Long currentUserId, boolean isAdmin);
    
    void addProjectMembers(AddProjectMemberDTO addProjectMemberDTO, Long currentUserId, boolean isAdmin);
    
    void removeProjectMember(Long projectId, Long userId, Long currentUserId, boolean isAdmin);
    
    List<ProjectMember> getProjectMembers(Long projectId);
    
    List<ProjectProgress> getProjectProgress(Long projectId);
    
    List<Task> getProjectTasks(Long projectId, Long currentUserId, boolean isAdmin);
    
    void calculateProjectProgress(Long projectId);
    
    void restoreProject(Long id);
    
    void restoreProjects(List<Long> ids);
    
    void permanentDeleteProject(Long id);
    
    void permanentDeleteProjects(List<Long> ids);
}
