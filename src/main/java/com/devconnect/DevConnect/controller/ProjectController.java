package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getAllProjects() {
        return ResponseEntity.ok(projectService.getAllProjects());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> getProjectByID(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectByID(id));
    }

    // Matches projects whose owner or any member has the skill.
    @GetMapping("/search")
    public ResponseEntity<List<ProjectResponse>> getProjectsBySkill(@RequestParam String skill) {
        return ResponseEntity.ok(projectService.getProjectsBySkill(skill));
    }

    @PostMapping
    public ResponseEntity<ProjectResponse> addProject(@RequestBody CreateProjectRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.addProject(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponse> replaceProject(@PathVariable Long id,
                                                          @RequestBody UpdateProjectRequest request) {
        return ResponseEntity.ok(projectService.replaceProject(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProjectResponse> updateProject(@PathVariable Long id,
                                                         @RequestBody PatchProjectRequest request) {
        return ResponseEntity.ok(projectService.updateProject(id, request));
    }
}
