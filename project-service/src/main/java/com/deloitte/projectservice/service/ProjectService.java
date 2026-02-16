package com.deloitte.projectservice.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.deloitte.projectservice.client.UserFeign;
import com.deloitte.projectservice.dto.ProjectDto;
import com.deloitte.projectservice.dto.ProjectUpdateDto;
import com.deloitte.projectservice.model.Project;
import com.deloitte.projectservice.repository.ProjectRepository;

@Service
public class ProjectService implements IProjectService {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserFeign userFeign;

    @Override
    public Long createProject(ProjectDto projectDto, Long userId) {
        // check if user is admin/manager
        Integer userRole = userFeign.getUserRoleById(userId).getBody();

        if (userRole == null || (userRole != 0)) {
            throw new RuntimeException("User does not have permission to create a project");
        }

        // need user id = owner id for project
        // save project details in project table and return project id

        Project project = new Project();
        project.setProjectName(projectDto.getProjectName());
        project.setProjectOwner(userId);
        project.setStartDate(projectDto.getStartDate());
        project.setEndDate(projectDto.getEndDate());
        project.setNotify(0);

        project = projectRepository.save(project);
        return project.getId();
    }

    @Override
    public Boolean deleteProjectById(Long id) {
        boolean isDeleted = false;
        if (projectRepository.existsById(id)) {
            projectRepository.deleteById(id);
            isDeleted = true;
        }
        
        return isDeleted;
    }

    @Override
    public List<Project> getAllProjects() {
        List<Project> projects = projectRepository.findAll();
        return projects;
    }

    @Override
    public Project getProjectById(Long id) {
        Project project = projectRepository.findById(id).orElse(null);
        return project;
    }

    @Override
    public List<Project> getProjectsByOwnerId(Long ownerId) {
        List<Project> projects = projectRepository.findByProjectOwner(ownerId);
        return projects;
    }

    @Override
    public Boolean updateProject(ProjectUpdateDto project, Long projectId, Long userId) {
        // check if user is admin/manager
        Integer userRole = userFeign.getUserRoleById(userId).getBody();

        if (userRole == null || (userRole != 0)) {
            throw new RuntimeException("User does not have permission to update this project");
        }
        
        boolean isUpdated = false;

        Project existingProject = projectRepository.findById(projectId).orElse(null);

        if (existingProject != null) {
            existingProject.setProjectName(project.getProjectName());
            existingProject.setEndDate(project.getEndDate());
            existingProject.setNotifyMessage(project.getNotifyMessage());
            existingProject.setNotify(1);

            projectRepository.save(existingProject);
            isUpdated = true;
        }

        return isUpdated;
    }

    @Override
    public Long getProjectIdByName(String projectName) {
        Project project = projectRepository.findIdByProjectName(projectName);
        return project != null ? project.getId() : null;
    }
    
}
