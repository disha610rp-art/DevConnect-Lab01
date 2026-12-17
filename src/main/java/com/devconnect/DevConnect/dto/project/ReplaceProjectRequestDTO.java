package com.devconnect.DevConnect.dto.project;

import java.util.List;

/**
 * Full replacement of a project. projectTitle, description, and ownerId are required.
 * Omit githubUrl and it is stored as null.
 * Omit techStackSkillIds, or send null, and the project is left with an empty tech stack.
 * projectId and createdAt are ignored if a client sends them; this type has no such fields.
 */
public class ReplaceProjectRequestDTO {

    private String projectTitle;
    private String description;
    private Long ownerId;
    private List<Long> techStackSkillIds;
    private String githubUrl;

    public ReplaceProjectRequestDTO() {}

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
