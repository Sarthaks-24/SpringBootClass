package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;

/**
 * Body of POST /api/v1/projects.
 * Required: title, description, ownerId (an existing developer). status defaults to OPEN.
 */
public record CreateProjectRequest(
        String title,
        String description,
        ProjectStatus status,
        Long ownerId
) {
}
