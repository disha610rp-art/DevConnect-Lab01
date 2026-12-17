package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.OwnerSummary;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillMapper skillMapper;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillMapper skillMapper) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillMapper = skillMapper;
    }

    @Override
    public List<ProjectResponseDTO> getAllProjects() {
        return toResponseList(projectRepository.findAll());
    }

    @Override
    public ProjectResponseDTO getProjectById(Long id) {
        return toResponse(findProject(id));
    }

    @Override
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return toResponseList(projectRepository.findBySkillName(skill));
    }

    @Override
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found");
        }
        return toResponseList(projectRepository.findByOwner_DeveloperId(developerId));
    }

    @Override
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        requireProject(request.getProjectTitle(), request.getDescription());
        Developer owner = findOwner(request.getOwnerId());

        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setGithubUrl(request.getGithubUrl());
        project.setOwner(owner);
        project.setTechStack(skillMapper.resolve(request.getTechStackSkillIds()));

        return toResponse(projectRepository.save(project));
    }

    @Override
    public ProjectResponseDTO replaceProject(Long id, ReplaceProjectRequestDTO request) {
        Project project = findProject(id);
        requireProject(request.getProjectTitle(), request.getDescription());
        Developer owner = findOwner(request.getOwnerId());

        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setGithubUrl(request.getGithubUrl());
        project.setOwner(owner);
        project.setTechStack(skillMapper.resolve(request.getTechStackSkillIds()));

        return toResponse(projectRepository.save(project));
    }

    @Override
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request) {
        Project project = findProject(id);

        if (request.getProjectTitle() != null) {
            project.setProjectTitle(request.getProjectTitle());
        }
        if (request.getDescription() != null) {
            project.setDescription(request.getDescription());
        }
        requireProject(project.getProjectTitle(), project.getDescription());
        if (request.getGithubUrl() != null) {
            project.setGithubUrl(request.getGithubUrl());
        }
        if (request.getOwnerId() != null) {
            project.setOwner(findOwner(request.getOwnerId()));
        }
        if (request.getTechStackSkillIds() != null) {
            project.setTechStack(skillMapper.resolve(request.getTechStackSkillIds()));
        }

        return toResponse(projectRepository.save(project));
    }

    private void requireProject(String title, String description) {
        if (title == null || title.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Project title is required");
        }
        if (description == null || description.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Description is required");
        }
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
    }

    private Developer findOwner(Long ownerId) {
        if (ownerId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Owner id is required");
        }
        return developerRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));
    }

    private List<ProjectResponseDTO> toResponseList(List<Project> projects) {
        return projects.stream().map(this::toResponse).toList();
    }

    private ProjectResponseDTO toResponse(Project project) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setDescription(project.getDescription());
        response.setGithubUrl(project.getGithubUrl());
        response.setCreatedAt(project.getCreatedAt());

        response.setTechStack(skillMapper.summaries(project.getTechStack()));

        Developer owner = project.getOwner();
        if (owner != null) {
            OwnerSummary ownerSummary = new OwnerSummary();
            ownerSummary.setId(owner.getDeveloperId());
            ownerSummary.setName(owner.getName());
            response.setOwner(ownerSummary);
        }
        return response;
    }
}
