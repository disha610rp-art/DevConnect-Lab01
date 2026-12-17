package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByOwner_DeveloperId(Long developerId);

    /**
     * Projects whose tech stack contains a skill with this name.
     * The match is case-insensitive. DISTINCT avoids one project appearing
     * once per matching tech-stack row.
     */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack t WHERE LOWER(t.name) = LOWER(:skill)")
    List<Project> findBySkillName(@Param("skill") String skill);
}
