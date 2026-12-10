package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;

import java.util.List;

public interface DeveloperService {

    /*
    Returns all the developers present in the Developer Store
     */
    List<DeveloperResponse> getAllDevelopers();

    // Throws 404 (ResponseStatusException) when the id does not exist.
    DeveloperResponse getDeveloperByID(Long developerId);

    List<DeveloperResponse> getDevelopersBySkill(String skill);

    // Throws 409 for a used email or phone number, 404 for an unknown skill id.
    DeveloperResponse addDeveloper(CreateDeveloperRequest request);

    DeveloperResponse replaceDeveloper(Long developerId, UpdateDeveloperRequest request);

    DeveloperResponse updateDeveloper(Long developerId, PatchDeveloperRequest request);

}
