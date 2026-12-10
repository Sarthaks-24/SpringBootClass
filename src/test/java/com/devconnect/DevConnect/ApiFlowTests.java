package com.devconnect.DevConnect;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Runs the lab's Postman checklist as code, against an in-memory H2 database
 * (see src/test/resources/application.properties). Each test starts with empty tables.
 */
@SpringBootTest
class ApiFlowTests {

    @Autowired
    WebApplicationContext context;
    @Autowired
    SkillRepository skillRepository;
    @Autowired
    JdbcTemplate jdbc;

    MockMvc mvc;
    Long javaId;
    Long reactId;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
        jdbc.execute("DELETE FROM project_members");
        jdbc.execute("DELETE FROM projects");
        jdbc.execute("DELETE FROM developer_skills");
        jdbc.execute("DELETE FROM developers");
        jdbc.execute("DELETE FROM skills");
        javaId = skillRepository.save(new Skill("Java", "Language")).getSkillId();
        reactId = skillRepository.save(new Skill("React", "Frontend")).getSkillId();
    }

    @Test
    void developerEndpoints() throws Exception {
        Long id = createDeveloper("asha@example.com", "1111", "[" + javaId + "]");

        // Duplicates and bad input
        send(post("/api/v1/developers"), developerJson("asha@example.com", "2222", "[]")).andExpect(status().isConflict());
        send(post("/api/v1/developers"), developerJson("new@example.com", "1111", "[]")).andExpect(status().isConflict());
        send(post("/api/v1/developers"), developerJson("x@example.com", "3333", "[999]")).andExpect(status().isNotFound());
        send(post("/api/v1/developers"), "{\"email\":\"y@example.com\"}").andExpect(status().isBadRequest());
        send(post("/api/v1/developers"), developerJson("n@example.com", "6666", "[" + javaId + ",null]")).andExpect(status().isBadRequest());

        // Reads: only DTO fields, no entity relations
        mvc.perform(get("/api/v1/developers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].enrolledProjects").doesNotExist())
                .andExpect(jsonPath("$[0].ownedProjects").doesNotExist())
                .andExpect(jsonPath("$[0].skills[0].name").value("Java"));
        mvc.perform(get("/api/v1/developers/" + id)).andExpect(status().isOk());
        mvc.perform(get("/api/v1/developers/99999")).andExpect(status().isNotFound());

        // PUT replaces every field, keeps id and createdAt
        String createdAt = JsonPath.read(mvc.perform(get("/api/v1/developers/" + id))
                .andReturn().getResponse().getContentAsString(), "$.createdAt");
        send(put("/api/v1/developers/" + id),
                "{\"name\":\"Asha K\",\"email\":\"asha.k@example.com\",\"phoneNumber\":\"1111\",\"bio\":\"New bio\",\"skillIds\":[" + reactId + "]}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.developerId").value(id))
                .andExpect(jsonPath("$.createdAt").value(createdAt))
                .andExpect(jsonPath("$.name").value("Asha K"))
                .andExpect(jsonPath("$.city").value(nullValue()))
                .andExpect(jsonPath("$.skills", hasSize(1)))
                .andExpect(jsonPath("$.skills[0].name").value("React"));
        send(put("/api/v1/developers/99999"), developerJson("z@example.com", "4444", "[]")).andExpect(status().isNotFound());

        // PUT or PATCH to another developer's email is a conflict
        createDeveloper("ravi@example.com", "5555", "[]");
        send(put("/api/v1/developers/" + id), developerJson("ravi@example.com", "1111", "[]")).andExpect(status().isConflict());
        send(patch("/api/v1/developers/" + id), "{\"email\":\"ravi@example.com\"}").andExpect(status().isConflict());

        // PATCH changes only what was sent; null means unchanged
        send(patch("/api/v1/developers/" + id), "{\"city\":\"Pune\",\"bio\":null}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("Pune"))
                .andExpect(jsonPath("$.bio").value("New bio"))
                .andExpect(jsonPath("$.name").value("Asha K"))
                .andExpect(jsonPath("$.skills[0].name").value("React"));
        send(patch("/api/v1/developers/99999"), "{\"city\":\"Pune\"}").andExpect(status().isNotFound());

        // Search is case-insensitive, each developer once, [] when nothing matches
        send(patch("/api/v1/developers/" + id), "{\"skillIds\":[" + javaId + "," + reactId + "]}").andExpect(status().isOk());
        mvc.perform(get("/api/v1/developers/search").param("skill", "jAvA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/v1/developers/search").param("skill", "Cobol"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void projectEndpoints() throws Exception {
        Long owner = createDeveloper("owner@example.com", "1111", "[" + javaId + "]");
        Long member = createDeveloper("member@example.com", "2222", "[" + reactId + "]");

        Long projectId = createProject("Chat app", owner);
        mvc.perform(get("/api/v1/projects/" + projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.owner.developerId").value(owner))
                .andExpect(jsonPath("$.owner.email").doesNotExist());

        send(post("/api/v1/projects"), projectJson("Other", 99999L)).andExpect(status().isNotFound());
        send(post("/api/v1/projects"), projectJson("chat APP", owner)).andExpect(status().isConflict());
        mvc.perform(get("/api/v1/projects/99999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/projects")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));

        // PUT and PATCH
        send(put("/api/v1/projects/" + projectId), "{\"title\":\"Chat v2\",\"description\":\"Rewrite\",\"status\":\"IN_PROGRESS\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Chat v2"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
        send(put("/api/v1/projects/99999"), "{\"title\":\"T\",\"description\":\"D\",\"status\":\"OPEN\"}").andExpect(status().isNotFound());
        send(patch("/api/v1/projects/" + projectId), "{\"status\":\"COMPLETED\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Chat v2"))
                .andExpect(jsonPath("$.status").value("COMPLETED"));
        createProject("Second", owner);
        send(patch("/api/v1/projects/" + projectId), "{\"title\":\"second\"}").andExpect(status().isConflict());

        // Search by skill: owner's skill matches, member's skill matches once a member is added
        mvc.perform(get("/api/v1/projects/search").param("skill", "java")).andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(get("/api/v1/projects/search").param("skill", "react")).andExpect(jsonPath("$", hasSize(0)));
        addMember(projectId, member, "CONTRIBUTOR");
        mvc.perform(get("/api/v1/projects/search").param("skill", "react"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].members[0].role").value("CONTRIBUTOR"));
    }

    @Test
    void projectsByDeveloper() throws Exception {
        Long alice = createDeveloper("alice@example.com", "1111", "[]");
        Long bob = createDeveloper("bob@example.com", "2222", "[]");
        Long aliceOwns = createProject("Alice owns", alice);
        Long bobOwns = createProject("Bob owns", bob);
        createProject("Bob private", bob);
        addMember(bobOwns, alice, "MENTOR");
        addMember(aliceOwns, alice, "OWNER"); // owner and member of the same project

        mvc.perform(get("/api/v1/developers/" + alice + "/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].projectId", containsInAnyOrder(aliceOwns.intValue(), bobOwns.intValue())));
        mvc.perform(get("/api/v1/developers/99999/projects")).andExpect(status().isNotFound());
    }

    // ─── Helpers ─────────────────────────────────────────────────

    private ResultActions send(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder request,
                               String json) throws Exception {
        return mvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private static String developerJson(String email, String phone, String skillIds) {
        return "{\"name\":\"Dev\",\"email\":\"" + email + "\",\"phoneNumber\":\"" + phone
                + "\",\"bio\":\"Bio\",\"skillIds\":" + skillIds + "}";
    }

    private static String projectJson(String title, Long ownerId) {
        return "{\"title\":\"" + title + "\",\"description\":\"Desc\",\"ownerId\":" + ownerId + "}";
    }

    private Long createDeveloper(String email, String phone, String skillIds) throws Exception {
        String body = send(post("/api/v1/developers"), developerJson(email, phone, skillIds))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.createdAt").exists())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.developerId")).longValue();
    }

    private Long createProject(String title, Long ownerId) throws Exception {
        String body = send(post("/api/v1/projects"), projectJson(title, ownerId))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.projectId")).longValue();
    }

    // No endpoint adds members in this lab, so insert the row directly.
    private void addMember(Long projectId, Long developerId, String role) {
        jdbc.update("INSERT INTO project_members (project_id, developer_id, member_role, joined_at) "
                + "VALUES (?, ?, ?, CURRENT_TIMESTAMP)", projectId, developerId, role);
    }
}
