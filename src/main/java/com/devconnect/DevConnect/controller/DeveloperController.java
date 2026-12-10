package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/*
The controller only reads the request, calls the service and picks the status code.
Errors (404, 409, 400) are thrown by the service as ResponseStatusException,
and Spring turns them into the matching HTTP response.
 */
@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {

    /*
    Constructor Injection
     */
    private final DeveloperService developerService;
    private final ProjectService projectService;

    public DeveloperController(DeveloperService developerService, ProjectService projectService) {
        this.developerService = developerService;
        this.projectService = projectService;
    }


    // An empty list is still 200 OK with [] in the body.
    @GetMapping
    public ResponseEntity<List<DeveloperResponse>> getAllDevelopers() {
        return ResponseEntity.ok(developerService.getAllDevelopers());
    }

    // Path Variable
    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponse> getDeveloperByID(@PathVariable Long id) {
        return ResponseEntity.ok(developerService.getDeveloperByID(id));
    }

    // Query Parameter: /api/v1/developers/search?skill=Java
    @GetMapping("/search")
    public ResponseEntity<List<DeveloperResponse>> getDevelopersBySkill(@RequestParam String skill) {
        return ResponseEntity.ok(developerService.getDevelopersBySkill(skill));
    }

    @GetMapping("/{id}/projects")
    public ResponseEntity<List<ProjectResponse>> getProjectsByDeveloper(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectsByDeveloper(id));
    }

    @PostMapping
    public ResponseEntity<DeveloperResponse> addDeveloper(@RequestBody CreateDeveloperRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(developerService.addDeveloper(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponse> replaceDeveloper(@PathVariable Long id,
                                                              @RequestBody UpdateDeveloperRequest request) {
        return ResponseEntity.ok(developerService.replaceDeveloper(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponse> updateDeveloper(@PathVariable Long id,
                                                             @RequestBody PatchDeveloperRequest request) {
        return ResponseEntity.ok(developerService.updateDeveloper(id, request));
    }

}
