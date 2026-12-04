package com.devconnect.DevConnect.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "developers")
//@IdClass(DeveloperPrimaryKey.class)
public class Developer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "developer_id",
            insertable = false)
    private Long developerId;

//    @EmbeddedId
//    private DeveloperPrimaryKey developerPrimaryKey;

    @Column(name = "developer_name",
            nullable = false)
    private String name;

    @Column(name = "developer_email",
            nullable = false,
            unique = true)
    private String email;

    @Column(name = "developer_phone_number",
            nullable = false,
            unique = true)
    private String phoneNumber;

    @Column(name = "bio",
            nullable = false)
    private String bio;

    @ElementCollection(fetch =  FetchType.LAZY)
    @CollectionTable(
            name = "developer_skills",
            joinColumns = @JoinColumn(name = "id", referencedColumnName = "developer_id"),
            foreignKey = @ForeignKey(name = "develepor_skills_developer_fk")
    )
    private List<String> skills;

    @Column(name = "linkedin_url")
    private String linkedInURL;

    @Column(name = "github_url")
    private String gitHubURL;

    @Column(name = "created_at",
            nullable = false,
            updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "update_at",
            nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }



    public Developer() {} // No arg constructor --> Required by Spring JPA

    public Developer(String name, String email, String phoneNumber) {
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.skills = new ArrayList<>();
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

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
    public List<String> getSkills() {
        return skills;
    }
//    public void setSkills(List<String> skills) {
//        this.skills = skills;
//    }

    public void addSkills(List<String> skills) {
        if(this.skills == null) {
            this.skills = new ArrayList<>();
        }

        this.skills.addAll(skills);
    }

    public void addSkill(String skill) {
        if(this.skills == null) {
            this.skills = new ArrayList<>();
        }
        this.skills.add(skill);
    }


}
