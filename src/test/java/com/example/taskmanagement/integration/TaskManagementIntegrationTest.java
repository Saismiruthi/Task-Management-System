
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

    private String userJson(String name, String email) {
        return """
                {
                    "name": "%s",
                    "email": "%s"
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

    // 1. Complete user and task lifecycle
    @Test
    void shouldCompleteUserAndTaskLifecycle() throws Exception {

        // Create user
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

        // Retrieve created user
        mockMvc.perform(get("/api/users/" + userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId));

        // Create task for that user
        MvcResult taskResult = mockMvc.perform(
                        post("/api/tasks")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(taskJson(
                                        "Integration Task",
                                        "TODO",
                                        userId
                                )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title")
                        .value("Integration Task"))
                .andExpect(jsonPath("$.userId").value(userId))
                .andReturn();

        long taskId = extractId(taskResult);

        // Retrieve task
        mockMvc.perform(get("/api/tasks/" + taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title")
                        .value("Integration Task"));

        // Find tasks belonging to user
        mockMvc.perform(get("/api/tasks/user/" + userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(taskId));

        // Find tasks by status
        mockMvc.perform(get("/api/tasks/status/TODO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        // Update task status
        mockMvc.perform(put("/api/tasks/" + taskId)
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

        // Delete task
        mockMvc.perform(delete("/api/tasks/" + taskId))
                .andExpect(status().isNoContent());

        // Confirm task was deleted
        mockMvc.perform(get("/api/tasks/" + taskId))
                .andExpect(status().isNotFound());

        // Delete user after deleting its task
        mockMvc.perform(delete("/api/users/" + userId))
                .andExpect(status().isNoContent());

        // Confirm user was deleted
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

        mockMvc.perform(post("/api/tasks")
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

        mockMvc.perform(get("/api/users/999999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not found"));

        mockMvc.perform(get("/api/tasks/999999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not found"));
    }
}
