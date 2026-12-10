package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    ProjectServiceImpl(ProjectRepository projectRepository, DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(ProjectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectByID(Long projectId) {
        return ProjectMapper.toResponse(findProject(projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsBySkill(String skill) {
        return projectRepository.findBySkill(skill).stream()
                .map(ProjectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsByDeveloper(Long developerId) {
        // Without this check an unknown developer would get 200 and [] instead of 404.
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer " + developerId + " not found");
        }
        return projectRepository.findByDeveloperId(developerId).stream()
                .map(ProjectMapper::toResponse)
                .toList();
    }

    @Override
    public ProjectResponse addProject(CreateProjectRequest request) {
        requireText(request.title(), "title");
        requireText(request.description(), "description");
        if (request.ownerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId is required");
        }

        Developer owner = developerRepository.findById(request.ownerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Developer " + request.ownerId() + " not found"));

        if (projectRepository.existsByOwnerDeveloperIdAndTitleIgnoreCase(owner.getDeveloperId(), request.title())) {
            throw conflict(request.title());
        }

        Project project = new Project();
        project.setTitle(request.title());
        project.setDescription(request.description());
        project.setStatus(request.status() != null ? request.status() : ProjectStatus.OPEN);
        project.setOwner(owner);

        return ProjectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    public ProjectResponse replaceProject(Long projectId, UpdateProjectRequest request) {
        Project project = findProject(projectId);

        requireText(request.title(), "title");
        requireText(request.description(), "description");
        if (request.status() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "status is required");
        }
        checkTitleFree(project, request.title());

        project.setTitle(request.title());
        project.setDescription(request.description());
        project.setStatus(request.status());

        // saveAndFlush runs the UPDATE now, so @PreUpdate sets updatedAt before we build the response.
        return ProjectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    @Override
    public ProjectResponse updateProject(Long projectId, PatchProjectRequest request) {
        Project project = findProject(projectId);

        // null means "not sent": leave that field as it is.
        if (request.title() != null) {
            requireText(request.title(), "title");
            checkTitleFree(project, request.title());
            project.setTitle(request.title());
        }
        if (request.description() != null) {
            requireText(request.description(), "description");
            project.setDescription(request.description());
        }
        if (request.status() != null) {
            project.setStatus(request.status());
        }

        return ProjectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    // ─── Helpers ─────────────────────────────────────────────────

    private Project findProject(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Project " + projectId + " not found"));
    }

    private void checkTitleFree(Project project, String title) {
        Long ownerId = project.getOwner().getDeveloperId();
        if (projectRepository.existsByOwnerDeveloperIdAndTitleIgnoreCaseAndProjectIdNot(ownerId, title, project.getProjectId())) {
            throw conflict(title);
        }
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " is required");
        }
    }

    private static ResponseStatusException conflict(String title) {
        return new ResponseStatusException(HttpStatus.CONFLICT,
                "This owner already has a project titled " + title);
    }
}
