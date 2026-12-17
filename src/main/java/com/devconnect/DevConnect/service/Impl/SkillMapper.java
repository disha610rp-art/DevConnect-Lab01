package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.skill.SkillSummary;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
class SkillMapper {
    private final SkillRepository skills;

    SkillMapper(SkillRepository skills) {
        this.skills = skills;
    }

    List<Skill> resolve(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        var distinctIds = new LinkedHashSet<>(ids);
        if (distinctIds.contains(null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill IDs cannot be null");
        }
        var byId = skills.findAllById(distinctIds).stream()
                .collect(Collectors.toMap(Skill::getId, Function.identity()));
        if (byId.size() != distinctIds.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill not found");
        }
        return distinctIds.stream().map(byId::get).toList();
    }

    List<SkillSummary> summaries(List<Skill> skills) {
        return skills.stream().sorted(Comparator.comparing(Skill::getId)).map(skill -> {
            SkillSummary summary = new SkillSummary();
            summary.setId(skill.getId());
            summary.setName(skill.getName());
            summary.setCategory(skill.getCategory());
            return summary;
        }).toList();
    }
}
