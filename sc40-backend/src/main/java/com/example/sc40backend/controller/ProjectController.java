package com.example.sc40backend.controller;

import com.example.sc40backend.dto.ApiResponse;
import com.example.sc40backend.model.Project;
import com.example.sc40backend.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@CrossOrigin(origins = "http://localhost:3001")
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    @PostMapping
    public ApiResponse<Project> createProject(@RequestBody Project project) {
        try {
            Project createdProject = projectService.createProject(project);
            return ApiResponse.success("项目创建成功", createdProject);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ApiResponse<Project> getProjectById(@PathVariable Long id) {
        return projectService.getProjectById(id)
                .map(project -> ApiResponse.success(project))
                .orElse(ApiResponse.error("项目不存在"));
    }

    @GetMapping
    public ApiResponse<List<Project>> getAllProjects() {
        List<Project> projects = projectService.getAllProjects();
        return ApiResponse.success(projects);
    }

    @PutMapping("/{id}")
    public ApiResponse<Project> updateProject(@PathVariable Long id, @RequestBody Project project) {
        try {
            Project updatedProject = projectService.updateProject(id, project);
            return ApiResponse.success("项目更新成功", updatedProject);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteProject(@PathVariable Long id) {
        try {
            projectService.deleteProject(id);
            return ApiResponse.success("项目删除成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/start-registration")
    public ApiResponse<Project> startRegistration(@PathVariable Long id) {
        try {
            Project project = projectService.startRegistration(id);
            return ApiResponse.success("开始报名", project);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/start-tender")
    public ApiResponse<Project> startTender(@PathVariable Long id) {
        try {
            Project project = projectService.startTender(id);
            return ApiResponse.success("开始投标", project);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/start-evaluation")
    public ApiResponse<Project> startEvaluation(@PathVariable Long id) {
        try {
            Project project = projectService.startEvaluation(id);
            return ApiResponse.success("开始评标", project);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}