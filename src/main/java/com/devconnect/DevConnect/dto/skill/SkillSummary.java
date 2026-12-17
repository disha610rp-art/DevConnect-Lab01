package com.devconnect.DevConnect.dto.skill;

public class SkillSummary {

    private Long id;
    private String name;
    private String category;

    public SkillSummary() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
