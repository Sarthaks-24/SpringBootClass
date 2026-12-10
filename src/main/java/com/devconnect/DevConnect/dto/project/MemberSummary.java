package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.MemberRole;

/** One member of a project: who they are and their role. */
public record MemberSummary(Long developerId, String name, MemberRole role) {
}
