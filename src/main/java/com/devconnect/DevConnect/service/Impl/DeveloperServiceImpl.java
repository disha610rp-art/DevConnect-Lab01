package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillMapper skillMapper;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillMapper skillMapper) {
        this.developerRepository = developerRepository;
        this.skillMapper = skillMapper;
    }

    @Override
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return toResponseList(developerRepository.findAll());
    }

    @Override
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        return toResponse(findDeveloper(developerId));
    }

    @Override
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return toResponseList(developerRepository.getDeveloperBySkill(skill));
    }

    @Override
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {
        requireProfile(request.getName(), request.getEmail(), request.getPhoneNumber(), request.getBio(), request.getYearsOfExperience());
        rejectDuplicateEmail(request.getEmail(), null);
        rejectDuplicatePhone(request.getPhoneNumber(), null);

        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        replaceSkills(developer, request.getSkillIds());

        return toResponse(developerRepository.save(developer));
    }

    @Override
    public DeveloperResponseDTO replaceDeveloper(Long developerId, ReplaceDeveloperRequestDTO request) {
        Developer developer = findDeveloper(developerId);
        requireProfile(request.getName(), request.getEmail(), request.getPhoneNumber(), request.getBio(), request.getYearsOfExperience());
        rejectDuplicateEmail(request.getEmail(), developerId);
        rejectDuplicatePhone(request.getPhoneNumber(), developerId);

        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        replaceSkills(developer, request.getSkillIds());

        return toResponse(developerRepository.saveAndFlush(developer));
    }

    @Override
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO request) {
        Developer developer = findDeveloper(developerId);

        if (request.getName() != null) {
            developer.setName(request.getName());
        }
        if (request.getEmail() != null) {
            rejectDuplicateEmail(request.getEmail(), developerId);
            developer.setEmail(request.getEmail());
        }
        if (request.getPhoneNumber() != null) {
            rejectDuplicatePhone(request.getPhoneNumber(), developerId);
            developer.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getBio() != null) {
            developer.setBio(request.getBio());
        }
        if (request.getLinkedInUrl() != null) {
            developer.setLinkedInURL(request.getLinkedInUrl());
        }
        if (request.getGithubUrl() != null) {
            developer.setGitHubURL(request.getGithubUrl());
        }
        if (request.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.getSkillIds() != null) {
            replaceSkills(developer, request.getSkillIds());
        }

        return toResponse(developerRepository.saveAndFlush(developer));
    }

    private void requireProfile(String name, String email, String phoneNumber, String bio, Double yearsOfExperience) {
        requireText(name, "Name is required");
        requireText(email, "Email is required");
        requireText(phoneNumber, "Phone number is required");
        requireText(bio, "Bio is required");
        if (yearsOfExperience == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Years of experience is required");
        }
    }

    private void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
    }

    private void rejectDuplicateEmail(String email, Long developerId) {
        boolean taken = developerId == null
                ? developerRepository.findByEmail(email).isPresent()
                : developerRepository.existsByEmailAndDeveloperIdNot(email, developerId);
        if (taken) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
    }

    private void rejectDuplicatePhone(String phoneNumber, Long developerId) {
        boolean taken = developerId == null
                ? developerRepository.findByPhoneNumber(phoneNumber).isPresent()
                : developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId);
        if (taken) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number already exists");
        }
    }

    private Developer findDeveloper(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));
    }

    private void replaceSkills(Developer developer, List<Long> skillIds) {
        var resolved = skillMapper.resolve(skillIds);
        developer.getSkills().clear();
        developer.addSkills(resolved);
    }

    private List<DeveloperResponseDTO> toResponseList(List<Developer> developers) {
        return developers.stream().map(this::toResponse).toList();
    }

    private DeveloperResponseDTO toResponse(Developer developer) {
        DeveloperResponseDTO response = new DeveloperResponseDTO();
        response.setId(developer.getDeveloperId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setBio(developer.getBio());
        response.setGithubUrl(developer.getGitHubURL());
        response.setLinkedInUrl(developer.getLinkedInURL());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setActiveProjectCount(developer.getActiveProjectCount());
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());

        response.setSkills(skillMapper.summaries(developer.getSkills()));
        return response;
    }
}
