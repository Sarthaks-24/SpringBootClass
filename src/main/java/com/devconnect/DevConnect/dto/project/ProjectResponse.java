package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.common.DeveloperSummary;
import com.devconnect.DevConnect.model.ProjectStatus;

import java.time.LocalDateTime;
import java.util.List;

/** What the API returns for a project. Related developers are small summaries, not full entities. */
public record ProjectResponse(
        Long projectId,
        String title,
        String description,
        ProjectStatus status,
        DeveloperSummary owner,
        List<MemberSummary> members,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
