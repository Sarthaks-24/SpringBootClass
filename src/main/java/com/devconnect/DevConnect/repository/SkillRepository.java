package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/*
Used to turn the skillIds a client sends into real Skill rows (findAllById).
 */
@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {
}
