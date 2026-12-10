package com.devconnect.DevConnect.dto.developer;

import java.util.List;

/**
 * Body of PUT /api/v1/developers/{id}. A full replace:
 * every field is overwritten, a missing optional field becomes null,
 * and skillIds replaces the whole skill list (missing means no skills).
 * Same fields as CreateDeveloperRequest, kept separate because the contract differs:
 * create makes a new record, PUT replaces an existing one.
 */
public record UpdateDeveloperRequest(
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
