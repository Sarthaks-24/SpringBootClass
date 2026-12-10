package com.devconnect.DevConnect.dto.developer;

import java.util.List;

/**
 * Body of PATCH /api/v1/developers/{id}. A partial update.
 * A field that is missing or sent as null is left unchanged, so PATCH cannot clear a field.
 * Send skillIds as [] to remove all skills.
 */
public record PatchDeveloperRequest(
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
