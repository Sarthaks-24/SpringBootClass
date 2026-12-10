package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.MemberSummary;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;

/**
 * Turns Project entities into response DTOs.
 * Call it inside a transaction: owner and members are lazy.
 */
public final class ProjectMapper {

    private ProjectMapper() {
    }

    public static ProjectResponse toResponse(Project project) {
        return new ProjectResponse(
                project.getProjectId(),
                project.getTitle(),
                project.getDescription(),
                project.getStatus(),
                DeveloperMapper.toSummary(project.getOwner()),
                project.getMembers().stream().map(ProjectMapper::toMemberSummary).toList(),
                project.getCreatedAt(),
                project.getUpdatedAt()
        );
    }

    private static MemberSummary toMemberSummary(ProjectMember member) {
        return new MemberSummary(
                member.getDeveloper().getDeveloperId(),
                member.getDeveloper().getName(),
                member.getMemberRole()
        );
    }
}
