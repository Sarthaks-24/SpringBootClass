package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;

/**
 * Body of PATCH /api/v1/projects/{id}.
 * A field that is missing or sent as null is left unchanged.
 */
public record PatchProjectRequest(
        String title,
        String description,
        ProjectStatus status
) {
}
