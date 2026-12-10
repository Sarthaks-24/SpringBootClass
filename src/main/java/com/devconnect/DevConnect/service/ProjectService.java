package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;

import java.util.List;

public interface ProjectService {

    List<ProjectResponse> getAllProjects();

    // Throws 404 (ResponseStatusException) when the id does not exist.
    ProjectResponse getProjectByID(Long projectId);

    List<ProjectResponse> getProjectsBySkill(String skill);

    // Projects the developer owns or is a member of. 404 if the developer does not exist.
    List<ProjectResponse> getProjectsByDeveloper(Long developerId);

    // Throws 404 for an unknown owner, 409 if the owner already has a project with this title.
    ProjectResponse addProject(CreateProjectRequest request);

    ProjectResponse replaceProject(Long projectId, UpdateProjectRequest request);

    ProjectResponse updateProject(Long projectId, PatchProjectRequest request);
}
