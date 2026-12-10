package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.common.DeveloperSummary;
import com.devconnect.DevConnect.dto.common.SkillSummary;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;

/**
 * Turns Developer entities into response DTOs.
 * Call it inside a transaction: reading developer.getSkills() loads a lazy collection.
 */
public final class DeveloperMapper {

    private DeveloperMapper() {
    }

    public static DeveloperResponse toResponse(Developer developer) {
        return new DeveloperResponse(
                developer.getDeveloperId(),
                developer.getName(),
                developer.getEmail(),
                developer.getPhoneNumber(),
                developer.getBio(),
                developer.getCity(),
                developer.getLinkedInURL(),
                developer.getGithubInURL(),
                developer.getYearsOfExperience(),
                developer.getSkills().stream().map(DeveloperMapper::toSkillSummary).toList(),
                developer.getCreatedAt(),
                developer.getUpdatedAt()
        );
    }

    public static DeveloperSummary toSummary(Developer developer) {
        return new DeveloperSummary(developer.getDeveloperId(), developer.getName());
    }

    private static SkillSummary toSkillSummary(Skill skill) {
        return new SkillSummary(skill.getSkillId(), skill.getName(), skill.getCategory());
    }
}
