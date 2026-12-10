package com.devconnect.DevConnect.dto.common;

/** Small view of a skill, embedded inside DeveloperResponse. */
public record SkillSummary(Long id, String name, String category) {
}
