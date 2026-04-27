package com.example.sc40backend.service;

import com.example.sc40backend.model.Project;
import com.example.sc40backend.model.ProjectStatus;
import com.example.sc40backend.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ProjectService {

    @Autowired
    private DataStore dataStore;

    public Project createProject(Project project) {
        long id = dataStore.getNextProjectId();
        project.setId(id);
        project.setStatus(ProjectStatus.DRAFT);
        project.setCreatedAt(LocalDateTime.now());
        project.setUpdatedAt(LocalDateTime.now());
        dataStore.getProjects().put(id, project);
        return project;
    }

    public Optional<Project> getProjectById(Long id) {
        return Optional.ofNullable(dataStore.getProjects().get(id));
    }

    public List<Project> getAllProjects() {
        return dataStore.getAllProjects();
    }

    public Project updateProject(Long id, Project project) {
        Project existingProject = dataStore.getProjects().get(id);
        if (existingProject == null) {
            throw new RuntimeException("Project not found");
        }
        existingProject.setName(project.getName());
        existingProject.setDescription(project.getDescription());
        existingProject.setRegistrationStartTime(project.getRegistrationStartTime());
        existingProject.setRegistrationEndTime(project.getRegistrationEndTime());
        existingProject.setTenderDeadline(project.getTenderDeadline());
        existingProject.setBudgetAmount(project.getBudgetAmount());
        existingProject.setEvaluationRule(project.getEvaluationRule());
        existingProject.setUpdatedAt(LocalDateTime.now());
        return existingProject;
    }

    public void deleteProject(Long id) {
        dataStore.getProjects().remove(id);
    }

    public Project startRegistration(Long id) {
        Project project = dataStore.getProjects().get(id);
        if (project == null) {
            throw new RuntimeException("Project not found");
        }
        if (project.getStatus() != ProjectStatus.DRAFT) {
            throw new RuntimeException("Project is not in draft status");
        }
        project.setStatus(ProjectStatus.REGISTRATION);
        project.setUpdatedAt(LocalDateTime.now());
        return project;
    }

    public Project startTender(Long id) {
        Project project = dataStore.getProjects().get(id);
        if (project == null) {
            throw new RuntimeException("Project not found");
        }
        if (project.getStatus() != ProjectStatus.REGISTRATION) {
            throw new RuntimeException("Project is not in registration status");
        }
        project.setStatus(ProjectStatus.TENDER);
        project.setUpdatedAt(LocalDateTime.now());
        return project;
    }

    public Project startEvaluation(Long id) {
        Project project = dataStore.getProjects().get(id);
        if (project == null) {
            throw new RuntimeException("Project not found");
        }
        if (project.getStatus() != ProjectStatus.TENDER) {
            throw new RuntimeException("Project is not in tender status");
        }
        project.setStatus(ProjectStatus.EVALUATION);
        project.setUpdatedAt(LocalDateTime.now());
        return project;
    }
}