package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/*
@Transactional on the class: every public method runs in one database transaction.
That keeps the Hibernate session open while the mapper reads lazy collections (skills),
and rolls everything back if a method throws.
 */
@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }


    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(DeveloperMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperByID(Long developerId) {
        return DeveloperMapper.toResponse(findDeveloper(developerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDevelopersBySkill(String skill) {
        return developerRepository.findDevelopersBySkill(skill).stream()
                .map(DeveloperMapper::toResponse)
                .toList();
    }

    @Override
    public DeveloperResponse addDeveloper(CreateDeveloperRequest request) {
        requireText(request.name(), "name");
        requireText(request.email(), "email");
        requireText(request.phoneNumber(), "phoneNumber");
        requireText(request.bio(), "bio");

        //Duplicate Check
        if (developerRepository.existsByEmail(request.email())) {
            throw conflict("Email " + request.email() + " is already used");
        }
        if (developerRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw conflict("Phone number " + request.phoneNumber() + " is already used");
        }

        Developer developer = new Developer();
        developer.setName(request.name());
        developer.setEmail(request.email());
        developer.setPhoneNumber(request.phoneNumber());
        developer.setBio(request.bio());
        developer.setCity(request.city());
        developer.setLinkedInURL(request.linkedInURL());
        developer.setGithubInURL(request.githubInURL());
        developer.setYearsOfExperience(request.yearsOfExperience());
        developer.setSkills(findSkills(request.skillIds()));

        return DeveloperMapper.toResponse(developerRepository.save(developer));
    }

    @Override
    public DeveloperResponse replaceDeveloper(Long developerId, UpdateDeveloperRequest request) {
        Developer developer = findDeveloper(developerId);

        requireText(request.name(), "name");
        requireText(request.email(), "email");
        requireText(request.phoneNumber(), "phoneNumber");
        requireText(request.bio(), "bio");
        checkEmailFree(request.email(), developerId);
        checkPhoneFree(request.phoneNumber(), developerId);

        developer.setName(request.name());
        developer.setEmail(request.email());
        developer.setPhoneNumber(request.phoneNumber());
        developer.setBio(request.bio());
        developer.setCity(request.city());
        developer.setLinkedInURL(request.linkedInURL());
        developer.setGithubInURL(request.githubInURL());
        developer.setYearsOfExperience(request.yearsOfExperience());
        developer.setSkills(findSkills(request.skillIds()));

        // saveAndFlush runs the UPDATE now, so @PreUpdate sets updatedAt before we build the response.
        return DeveloperMapper.toResponse(developerRepository.saveAndFlush(developer));
    }

    @Override
    public DeveloperResponse updateDeveloper(Long developerId, PatchDeveloperRequest request) {
        Developer developer = findDeveloper(developerId);

        // null means "not sent": leave that field as it is.
        if (request.name() != null) {
            requireText(request.name(), "name");
            developer.setName(request.name());
        }
        if (request.email() != null) {
            requireText(request.email(), "email");
            checkEmailFree(request.email(), developerId);
            developer.setEmail(request.email());
        }
        if (request.phoneNumber() != null) {
            requireText(request.phoneNumber(), "phoneNumber");
            checkPhoneFree(request.phoneNumber(), developerId);
            developer.setPhoneNumber(request.phoneNumber());
        }
        if (request.bio() != null) {
            requireText(request.bio(), "bio");
            developer.setBio(request.bio());
        }
        if (request.city() != null) {
            developer.setCity(request.city());
        }
        if (request.linkedInURL() != null) {
            developer.setLinkedInURL(request.linkedInURL());
        }
        if (request.githubInURL() != null) {
            developer.setGithubInURL(request.githubInURL());
        }
        if (request.yearsOfExperience() != null) {
            developer.setYearsOfExperience(request.yearsOfExperience());
        }
        if (request.skillIds() != null) {
            developer.setSkills(findSkills(request.skillIds()));
        }

        return DeveloperMapper.toResponse(developerRepository.saveAndFlush(developer));
    }

    // ─── Helpers ─────────────────────────────────────────────────

    private Developer findDeveloper(Long developerId) {
        // findById returns Optional.empty() for a missing row. getReferenceById never does,
        // it returns a lazy proxy that only fails later, so it cannot be used for a 404.
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Developer " + developerId + " not found"));
    }

    private List<Skill> findSkills(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return List.of();
        }
        Set<Long> uniqueIds = new LinkedHashSet<>(skillIds);
        if (uniqueIds.contains(null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "skillIds must not contain null");
        }
        List<Skill> skills = skillRepository.findAllById(uniqueIds);
        // findAllById silently skips ids that do not exist, so compare the counts.
        if (skills.size() != uniqueIds.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "One or more skillIds do not exist");
        }
        return skills;
    }

    private void checkEmailFree(String email, Long developerId) {
        if (developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)) {
            throw conflict("Email " + email + " is already used");
        }
    }

    private void checkPhoneFree(String phoneNumber, Long developerId) {
        if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw conflict("Phone number " + phoneNumber + " is already used");
        }
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " is required");
        }
    }

    private static ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
