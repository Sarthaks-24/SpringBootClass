package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    /*
    Derived query. "OwnerDeveloperId" walks the path project.owner.developerId.
    "IgnoreCase" makes "My App" and "my app" count as the same title.
     */
    boolean existsByOwnerDeveloperIdAndTitleIgnoreCase(Long ownerId, String title);

    // Same check, but skips the project being updated (for PUT and PATCH).
    boolean existsByOwnerDeveloperIdAndTitleIgnoreCaseAndProjectIdNot(Long ownerId, String title, Long projectId);

    /*
    Projects a developer owns, plus projects they are a member of.
    DISTINCT stops a project from appearing twice when the developer is both owner and member.
     */
    @Query("SELECT DISTINCT p FROM Project p WHERE p.owner.developerId = :devId " +
            "OR p.projectId IN (SELECT m.project.projectId FROM ProjectMember m " +
            "WHERE m.developer.developerId = :devId)")
    List<Project> findByDeveloperId(@Param("devId") Long devId);

    /*
    Project has no skills of its own, so a project "has" a skill when its owner
    or any member has it. LEFT JOIN keeps projects that have no members.
     */
    @Query("SELECT DISTINCT p FROM Project p " +
            "LEFT JOIN p.owner o LEFT JOIN o.skills os " +
            "LEFT JOIN p.members m LEFT JOIN m.developer md LEFT JOIN md.skills ms " +
            "WHERE LOWER(os.name) = LOWER(:skill) OR LOWER(ms.name) = LOWER(:skill)")
    List<Project> findBySkill(@Param("skill") String skill);
}
