package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.skill.SkillSummary;

import java.time.LocalDateTime;
import java.util.List;

public class ProjectResponseDTO {

    private Long projectId;
    private String projectTitle;
    private String description;
    private List<SkillSummary> techStack;
    private OwnerSummary owner;
    private String githubUrl;
    private LocalDateTime createdAt;

    public ProjectResponseDTO() {}

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<SkillSummary> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<SkillSummary> techStack) {
        this.techStack = techStack;
    }

    public OwnerSummary getOwner() {
        return owner;
    }

    public void setOwner(OwnerSummary owner) {
        this.owner = owner;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
