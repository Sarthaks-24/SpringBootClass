package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;

/**
 * Body of PUT /api/v1/projects/{id}. A full replace, so all three fields are required.
 * The owner cannot be changed after creation.
 */
public record UpdateProjectRequest(
        String title,
        String description,
        ProjectStatus status
) {
}
