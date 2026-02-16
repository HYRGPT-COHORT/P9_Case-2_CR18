package com.deloitte.projectservice.service;

import java.util.List;

import com.deloitte.projectservice.dto.ProjectDto;
import com.deloitte.projectservice.dto.ProjectUpdateDto;
import com.deloitte.projectservice.model.Project;

public interface IProjectService {
    Long createProject(ProjectDto projectDto, Long userId);
    
    Project getProjectById(Long id);

    Boolean updateProject(ProjectUpdateDto project, Long projectId, Long userId);

    Boolean deleteProjectById(Long id);

    List<Project> getAllProjects();

    List<Project> getProjectsByOwnerId(Long ownerId);

    Long getProjectIdByName(String projectName);

    // Optional<List<IssueDto>> getIssuesByProjectId(Long projectId);

    // Optional<List<IssueDto>> getIssuesByProjectName(String projectName);
}
