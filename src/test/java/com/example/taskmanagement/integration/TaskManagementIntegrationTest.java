
package com.example.taskmanagement.integration;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import java.time.Instant;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TaskManagementIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired private JwtEncoder jwtEncoder;

    private String userJson(String name, String email) {
        return """
                {
                    "name": "%s",
                    "email": "%s",
                    "password": "Sais@12345"
                }
                """.formatted(name, email);
    }

    private String taskJson(
            String title, String status, long userId) {

        return """
                {
                    "title": "%s",
                    "description": "Integration test task",
                    "status": "%s",
                    "userId": %d,
                    "dueDate": "2026-12-31"
                }
                """.formatted(title, status, userId);
    }

    private long extractId(MvcResult result) throws Exception {
        Number id = JsonPath.read(
                result.getResponse().getContentAsString(),
                "$.id"
        );

        return id.longValue();
    }

    private String tokenFor(String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"%s\",\"password\":\"Sais@12345\"}".formatted(email)))
                .andExpect(status().isOk()).andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.token");
    }

    @Test
    void rejectsInvalidAndExpiredTokensWithJson401() throws Exception {
        mockMvc.perform(get("/api/tasks").header("Authorization", "Bearer malformed.token"))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.error").value("Unauthorized"));
        Instant now=Instant.now();
        String expired=jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(SignatureAlgorithm.RS256).build(),
                JwtClaimsSet.builder().issuer("task-management-api").subject("1").issuedAt(now.minusSeconds(1200))
                        .expiresAt(now.minusSeconds(600)).build())).getTokenValue();
        mockMvc.perform(get("/api/tasks").header("Authorization", "Bearer " + expired))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    // 1. Complete user and task lifecycle
    @Test
    void shouldCompleteUserAndTaskLifecycle() throws Exception {

        MvcResult userResult = mockMvc.perform(
                        post("/api/users")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(userJson(
                                        "Integration User",
                                        "integration@example.com"
                                )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name")
                        .value("Integration User"))
                .andExpect(jsonPath("$.email")
                        .value("integration@example.com"))
                .andReturn();

        long userId = extractId(userResult);
        String token = tokenFor("integration@example.com");
        String idempotencyKey = java.util.UUID.randomUUID().toString();
        String createBody = taskJson("Integration Task", "TODO", userId);

        mockMvc.perform(get("/api/users/" + userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId));

        MvcResult taskResult = mockMvc.perform(
                        post("/api/tasks")
                                .header("Authorization", "Bearer " + token)
                                .header("Idempotency-Key", idempotencyKey)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title")
                        .value("Integration Task"))
                .andExpect(jsonPath("$.userId").value(userId))
                .andReturn();

        long taskId = extractId(taskResult);

        mockMvc.perform(post("/api/tasks").header("Authorization", "Bearer " + token)
                        .header("Idempotency-Key", idempotencyKey).contentType(MediaType.APPLICATION_JSON).content(createBody))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(taskId));
        mockMvc.perform(post("/api/tasks").header("Authorization", "Bearer " + token)
                        .header("Idempotency-Key", idempotencyKey).contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson("Different body", "TODO", userId)))
                .andExpect(status().isUnprocessableEntity());
        mockMvc.perform(get("/api/tasks?limit=1&status=TODO").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items.length()").value(1));

        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                        .content(userJson("Other User", "other@example.com")))
                .andExpect(status().isCreated());
        String otherToken = tokenFor("other@example.com");
        mockMvc.perform(put("/api/tasks/" + taskId).header("Authorization", "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON).content(taskJson("Should be denied", "IN_PROGRESS", userId)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/tasks/" + taskId).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title")
                        .value("Integration Task"));

        mockMvc.perform(get("/api/tasks/user/" + userId).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(taskId));

        mockMvc.perform(get("/api/tasks/status/TODO").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(put("/api/tasks/" + taskId).header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson(
                                "Updated Integration Task",
                                "IN_PROGRESS",
                                userId
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status")
                        .value("IN_PROGRESS"))
                .andExpect(jsonPath("$.title")
                        .value("Updated Integration Task"));

        mockMvc.perform(delete("/api/tasks/" + taskId).header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/tasks/" + taskId).header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/users/" + userId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/users/" + userId))
                .andExpect(status().isNotFound());
    }

    // 2. Duplicate email handling
    @Test
    void shouldReturnConflict_whenDuplicateEmailIsProvided()
            throws Exception {

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson(
                                "First User",
                                "duplicate@example.com"
                        )))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson(
                                "Second User",
                                "duplicate@example.com"
                        )))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message")
                        .value("Email already exists"));
    }

    // 3. Prevent deleting user with assigned tasks
    @Test
    void shouldReturnConflict_whenDeletingUserWithTasks()
            throws Exception {

        MvcResult userResult = mockMvc.perform(
                        post("/api/users")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(userJson(
                                        "Task Owner",
                                        "owner@example.com"
                                )))
                .andExpect(status().isCreated())
                .andReturn();

        long userId = extractId(userResult);
        String token = tokenFor("owner@example.com");

        mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + token)
                        .header("Idempotency-Key", java.util.UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson(
                                "Assigned Task",
                                "TODO",
                                userId
                        )))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/users/" + userId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message")
                        .value("Cannot delete user with ID: "
                                + userId
                                + " because tasks are assigned to this user"));
    }

    // 4. Missing user and task
    @Test
    void shouldReturnNotFound_whenRequestedRecordsDoNotExist()
            throws Exception {

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"));

        mockMvc.perform(get("/api/users/999999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not found"));

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson("Lookup User", "lookup@example.com")))
                .andExpect(status().isCreated()).andReturn();
        String token = tokenFor("lookup@example.com");
        mockMvc.perform(get("/api/tasks/999999999").header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not found"));
    }
}
