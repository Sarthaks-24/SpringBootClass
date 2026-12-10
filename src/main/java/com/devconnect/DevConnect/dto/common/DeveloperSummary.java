package com.devconnect.DevConnect.dto.common;

/** Small view of a developer, used when another response (a project) points to one. */
public record DeveloperSummary(Long developerId, String name) {
}
