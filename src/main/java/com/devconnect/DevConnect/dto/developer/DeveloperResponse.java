package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.dto.common.SkillSummary;

import java.time.LocalDateTime;
import java.util.List;

/**
 * What the API returns for a developer. Projects are not included:
 * use GET /api/v1/developers/{id}/projects for those.
 */
public record DeveloperResponse(
        Long developerId,
        String name,
        String email,
        String phoneNumber,
        String bio,
        String city,
        String linkedInURL,
        String githubInURL,
        Double yearsOfExperience,
        List<SkillSummary> skills,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
