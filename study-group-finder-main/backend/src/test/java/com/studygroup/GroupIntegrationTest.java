package com.studygroup;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class GroupIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    static String token;
    static Long groupId;

    @BeforeAll
    static void setup(@Autowired MockMvc mvc, @Autowired ObjectMapper mapper) throws Exception {
        // Register test user
        var reg = Map.of("name", "Group Tester", "email", "grouptester@test.com", "password", "pass123");
        MvcResult res = mvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(reg)))
                .andReturn();
        token = mapper.readTree(res.getResponse().getContentAsString()).get("token").asText();
    }

    @Test @Order(1)
    void createGroup_authenticated_returns201() throws Exception {
        var body = Map.of("name", "Test Group", "subject", "Integration Testing",
                          "description", "A test group", "isOnline", true, "maxMembers", 5);
        MvcResult res = mockMvc.perform(post("/api/groups")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Test Group"))
                .andExpect(jsonPath("$.subject").value("Integration Testing"))
                .andExpect(jsonPath("$.currentMembers").value(1))
                .andReturn();

        groupId = objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }

    @Test @Order(2)
    void getGroups_noAuth_returns200() throws Exception {
        mockMvc.perform(get("/api/groups"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test @Order(3)
    void getGroupById_returns200() throws Exception {
        mockMvc.perform(get("/api/groups/" + groupId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(groupId));
    }

    @Test @Order(4)
    void joinOwnGroup_returns400() throws Exception {
        mockMvc.perform(post("/api/groups/" + groupId + "/join")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());
    }

    @Test @Order(5)
    void getMembers_returns_list() throws Exception {
        mockMvc.perform(get("/api/groups/" + groupId + "/members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].name").value("Group Tester"));
    }

    @Test @Order(6)
    void searchGroups_bySubject() throws Exception {
        mockMvc.perform(get("/api/groups").param("subject", "Integration"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].subject").value("Integration Testing"));
    }

    @Test @Order(7)
    void deleteGroup_byCreator_returns204() throws Exception {
        mockMvc.perform(delete("/api/groups/" + groupId)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
    }
}
