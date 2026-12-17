package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * Partial update. Leave a field out, or send it as JSON null, and the stored
 * value stays as it is. Only a non-null value changes that field.
 * This request cannot clear a scalar field. An empty skillIds list removes all skills.
 */
public class PatchDeveloperRequestDTO {

    @Size(min = 2, max = 100)
    @Pattern(regexp = "(?s).*\\S.*")
    private String name;

    @Email
    @Size(min = 1, max = 255)
    private String email;

    @Pattern(regexp = "^\\+[1-9]\\d{6,14}$")
    private String phoneNumber;

    @Size(max = 2000)
    @Pattern(regexp = "(?s).*\\S.*")
    private String bio;

    @URL
    private String githubUrl;

    @URL
    private String linkedInUrl;

    @Min(0)
    @Max(60)
    private Double yearsOfExperience;

    private List<Long> skillIds;

    public PatchDeveloperRequestDTO() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public List<Long> getSkillIds() {
        return skillIds;
    }

    public void setSkillIds(List<Long> skillIds) {
        this.skillIds = skillIds;
    }
}
