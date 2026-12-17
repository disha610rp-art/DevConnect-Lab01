package com.devconnect.DevConnect;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.MissingNode;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class DevConnectApplicationTests {
    private static final String DEVELOPERS = "/api/v1/developers";
    private static final String PROJECTS = "/api/v1/projects";
    private static final String PROFILE = """
            {"name":"Test Developer","email":"%s","phoneNumber":"%s","bio":"Builds APIs",
             "yearsOfExperience":2,"skillIds":%s}
            """;

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired SkillRepository skills;
    @Autowired EntityManager entities;

    private JsonNode request(MockHttpServletRequestBuilder builder, int expected) throws Exception {
        var result = mvc.perform(builder.contentType(APPLICATION_JSON))
                .andExpect(status().is(expected)).andReturn();
        if (expected >= 400) {
            return MissingNode.getInstance();
        }
        // Force subsequent requests to read the stored rows and relationships.
        entities.flush();
        entities.clear();
        return json.readTree(result.getResponse().getContentAsByteArray());
    }

    private String email() {
        return UUID.randomUUID() + "@example.org";
    }

    private String phone() {
        return "+91" + java.util.concurrent.ThreadLocalRandom.current().nextLong(1000000000L, 10000000000L);
    }

    private long createOwner() throws Exception {
        String profile = PROFILE.formatted(email(), phone(), "[]");
        return request(post(DEVELOPERS).content(profile), 201).get("id").asLong();
    }

    @Test
    void developerLifecycleAndSkillSearch() throws Exception {
        String name = "Skill-" + UUID.randomUUID();
        long first = skills.save(new Skill(name, "Language")).getId();
        long second = skills.save(new Skill(name, "Framework")).getId();
        String email = email();
        String phone = phone();
        String body = PROFILE.formatted(email, phone, "[" + second + "," + first + "," + second + "]");
        JsonNode created = request(post(DEVELOPERS).content(body), 201);
        assertThat(created.propertyNames()).containsExactlyInAnyOrder("id", "name", "email", "phoneNumber",
                "bio", "skills", "githubUrl", "linkedInUrl", "yearsOfExperience", "activeProjectCount",
                "createdAt", "updatedAt");
        assertThat(created.get("skills").size()).isEqualTo(2);
        assertThat(created.at("/skills/0").propertyNames()).containsExactlyInAnyOrder("id", "name", "category");
        String path = DEVELOPERS + "/" + created.get("id");
        assertThat(created.at("/skills/0/id").asLong()).isEqualTo(first);
        assertThat(request(get(path), 200)).isEqualTo(created);
        assertThat(request(get(DEVELOPERS), 200).findValues("email")).contains(created.get("email"));
        JsonNode matches = request(get(DEVELOPERS + "/search").param("skill", name.toLowerCase()), 200);
        assertThat(matches.size()).isOne();
        assertThat(matches.at("/0/id")).isEqualTo(created.get("id"));
        assertThat(request(get(DEVELOPERS + "/search?skill=absent-" + name), 200).size()).isZero();

        String full = PROFILE.formatted(email, phone, "[" + first + "]").replace("Builds APIs", "Writes tests");
        JsonNode putResult = request(put(path).content(full), 200);
        assertThat(putResult.get("createdAt")).isEqualTo(created.get("createdAt"));
        assertThat(putResult.get("id")).isEqualTo(created.get("id"));
        assertThat(putResult.get("skills").size()).isOne();
        request(patch(path).content("""
                {"bio":null,"yearsOfExperience":4,"skillIds":null}
                """), 200);
        JsonNode after = request(get(path), 200);
        assertThat(after.get("yearsOfExperience").asDouble()).isEqualTo(4);
        assertThat(after.get("bio").asString()).isEqualTo("Writes tests");
        assertThat(after.get("skills")).isEqualTo(putResult.get("skills"));
        assertThat(request(patch(path).content("{\"skillIds\":[]}"), 200).get("skills").size()).isZero();
    }

    @Test
    void projectLifecycleAndOwnerLookup() throws Exception {
        long owner = createOwner();
        long nextOwner = createOwner();
        String name = "Skill-" + UUID.randomUUID();
        long skill = skills.save(new Skill(name, "Language")).getId();
        long framework = skills.save(new Skill(name, "Framework")).getId();
        String body = """
                {"projectTitle":"Notes","description":"Original","ownerId":%d,
                 "githubUrl":"https://example.org/notes","techStackSkillIds":[%d,%d,%d]}
                """.formatted(owner, framework, skill, framework);
        JsonNode created = request(post(PROJECTS).content(body), 201);
        assertThat(created.propertyNames()).containsExactlyInAnyOrder("projectId", "projectTitle", "description",
                "owner", "techStack", "githubUrl", "createdAt");
        assertThat(created.get("owner").propertyNames()).containsExactlyInAnyOrder("id", "name");
        assertThat(created.get("techStack").size()).isEqualTo(2);
        assertThat(created.at("/techStack/0/id").asLong()).isEqualTo(skill);
        assertThat(created.at("/techStack/0").propertyNames()).containsExactlyInAnyOrder("id", "name", "category");
        String path = PROJECTS + "/" + created.get("projectId");
        assertThat(request(get(path), 200)).isEqualTo(created);
        assertThat(request(get(PROJECTS), 200).findValues("projectId")).contains(created.get("projectId"));
        JsonNode matches = request(get(PROJECTS + "/search").param("skill", name.toUpperCase()), 200);
        assertThat(matches.size()).isOne();
        assertThat(matches.get(0)).isEqualTo(created);
        assertThat(request(get(PROJECTS + "/search?skill=absent-" + name), 200).size()).isZero();
        assertThat(request(get(PROJECTS + "/developers/" + owner), 200).get(0)).isEqualTo(created);
        assertThat(request(get(DEVELOPERS + "/" + owner), 200).get("activeProjectCount").asInt()).isOne();

        String full = """
                {"projectTitle":"Notes","description":"Revised","ownerId":%d}
                """.formatted(nextOwner);
        JsonNode replaced = request(put(path).content(full), 200);
        assertThat(replaced.get("createdAt")).isEqualTo(created.get("createdAt"));
        assertThat(replaced.get("githubUrl").isNull()).isTrue();
        assertThat(replaced.get("techStack").size()).isZero();
        assertThat(request(get(PROJECTS + "/developers/" + owner), 200).size()).isZero();
        request(patch(path).content("""
                {"projectTitle":"Updated","description":null,"techStackSkillIds":[%d,%d]}
                """.formatted(framework, skill)), 200);
        JsonNode after = request(get(path), 200);
        assertThat(after.get("projectTitle").asString()).isEqualTo("Updated");
        assertThat(after.get("description").asString()).isEqualTo("Revised");
        assertThat(after.at("/owner/id").asLong()).isEqualTo(nextOwner);
        assertThat(after.get("techStack")).isEqualTo(created.get("techStack"));
        assertThat(request(get(PROJECTS + "/developers/" + nextOwner), 200).get(0)).isEqualTo(after);
    }

    @Test
    void rejectsDuplicateContactsButAllowsOwnContact() throws Exception {
        String email = email();
        String phone = phone();
        String body = PROFILE.formatted(email, phone, "[]");
        long id = request(post(DEVELOPERS).content(body), 201).get("id").asLong();
        long other = createOwner();
        String update = "{\"email\":\"" + email + "\"}";
        request(patch(DEVELOPERS + "/" + id).content(update), 200);
        request(post(DEVELOPERS).content(PROFILE.formatted(email, phone(), "[]")), 409);
        request(post(DEVELOPERS).content(PROFILE.formatted(email(), phone, "[]")), 409);
        request(patch(DEVELOPERS + "/" + other).content(update), 409);
        request(put(DEVELOPERS + "/" + other).content(body), 409);
    }

    @Test
    void rejectsMissingRecordsAndInvalidInput() throws Exception {
        long id = createOwner();
        request(get(DEVELOPERS + "/-1"), 404);
        request(get(PROJECTS + "/-1"), 404);
        request(get(PROJECTS + "/developers/-1"), 404);
        request(post(PROJECTS).content("""
                {"projectTitle":"Notes","description":"No owner","ownerId":-1}
                """), 404);
        request(post(DEVELOPERS).content(PROFILE.formatted(email(), phone(), "[-1]")), 404);
        request(post(PROJECTS).content("""
                {"projectTitle":"Notes","description":"No skill","ownerId":%d,"techStackSkillIds":[-1]}
                """.formatted(id)), 404);
        request(patch(DEVELOPERS + "/" + id).content("{\"name\":\"  \"}"), 400);
        request(put(DEVELOPERS + "/" + id).content("{}"), 400);
        request(post(PROJECTS).content("{}"), 400);
    }
}
