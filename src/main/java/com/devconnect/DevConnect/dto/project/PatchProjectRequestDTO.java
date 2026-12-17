package com.devconnect.DevConnect.dto.project;

import java.util.List;

/**
 * Partial update. Leave a field out, or send it as JSON null, and the stored
 * value stays as it is. Only a non-null value changes that field.
 * This request cannot clear a scalar field. An empty techStackSkillIds list removes the tech stack.
 */
public class PatchProjectRequestDTO {

    private String projectTitle;
    private String description;
    private Long ownerId;
    private List<Long> techStackSkillIds;
    private String githubUrl;

    public PatchProjectRequestDTO() {}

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

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public List<Long> getTechStackSkillIds() {
        return techStackSkillIds;
    }

    public void setTechStackSkillIds(List<Long> techStackSkillIds) {
        this.techStackSkillIds = techStackSkillIds;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }
}
