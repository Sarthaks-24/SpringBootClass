package com.devconnect.DevConnect.dto.developer;

import java.util.List;

/**
 * Body of POST /api/v1/developers.
 * No id, createdAt or updatedAt: the server sets those.
 * Required: name, email, phoneNumber, bio. skillIds must be ids of existing skills.
 */
public record CreateDeveloperRequest(
        String name,
        String email,
        String phoneNumber,
        String bio,
        String city,
        String linkedInURL,
        String githubInURL,
        Double yearsOfExperience,
        List<Long> skillIds
) {
}
