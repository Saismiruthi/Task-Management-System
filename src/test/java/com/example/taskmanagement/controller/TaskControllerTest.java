package com.example.taskmanagement.controller;

import com.example.taskmanagement.dto.TaskRequestDTO;
import com.example.taskmanagement.dto.TaskResponseDTO;
import com.example.taskmanagement.dto.TaskPageResponseDTO;
import com.example.taskmanagement.exception.ResourceNotFoundException;
import com.example.taskmanagement.exception.InvalidTaskStatusException;
import org.springframework.dao.DataIntegrityViolationException;
import com.example.taskmanagement.model.TaskStatus;
import com.example.taskmanagement.service.TaskService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.context.annotation.Import;
import com.example.taskmanagement.config.PrincipalResolverConfig;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

@WebMvcTest(TaskController.class)
@Import(PrincipalResolverConfig.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    private JwtAuthenticationToken jwtPrincipal() {
        Jwt jwt = Jwt.withTokenValue("test-token").header("alg", "RS256").subject("10").build();
        return new JwtAuthenticationToken(jwt);
    }

    // Reusable sample response for our tests
    private TaskResponseDTO createSampleTask() {

        return new TaskResponseDTO(
                1L,
                "Prepare report",
                "Annual report",
                TaskStatus.TODO,
                10L,
                LocalDate.of(2026, 12, 31),
                LocalDateTime.of(2026, 12, 10, 10, 0),
                LocalDateTime.of(2026, 12, 10, 10, 0)
        );
    }

    // Reusable valid JSON request
    private String validTaskJson() {

        return """
                {
                    "title": "Prepare report",
                    "description": "Annual report",
                    "status": "TODO",
                    "userId": 10,
                    "dueDate": "2026-12-31"
                }
                """;
    }

    // 1. CREATE TASK
    @Test
    void shouldCreateTask_whenValidRequestIsProvided() throws Exception {

        TaskResponseDTO task = createSampleTask();

        when(taskService.createTask(any(TaskRequestDTO.class), eq(10L), isNull()))
                .thenReturn(task);

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validTaskJson()).principal(jwtPrincipal()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Prepare report"))
                .andExpect(jsonPath("$.status").value("TODO"))
                .andExpect(jsonPath("$.userId").value(10));

        verify(taskService).createTask(any(TaskRequestDTO.class), eq(10L), isNull());
    }

    @Test
    void rejectsMalformedIdempotencyKey() throws Exception {
        mockMvc.perform(post("/api/tasks").principal(jwtPrincipal()).header("Idempotency-Key", "not-a-uuid")
                        .contentType(MediaType.APPLICATION_JSON).content(validTaskJson()))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(taskService);
    }

    @Test
    void resolvesConcurrentIdempotencyConstraintViolation() throws Exception {
        String key="b0dd8e3d-54c7-4de2-84ea-81f6dabf2b00";
        when(taskService.createTask(any(TaskRequestDTO.class),eq(10L),eq(key)))
                .thenThrow(new DataIntegrityViolationException("duplicate key"));
        when(taskService.resolveIdempotentResult(eq(key),any(TaskRequestDTO.class),eq(10L)))
                .thenReturn(createSampleTask());
        mockMvc.perform(post("/api/tasks").principal(jwtPrincipal()).header("Idempotency-Key",key)
                        .contentType(MediaType.APPLICATION_JSON).content(validTaskJson()))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(1));
        verify(taskService).resolveIdempotentResult(eq(key),any(TaskRequestDTO.class),eq(10L));
    }

    @Test
    void returnsConflictForDatabaseConstraintViolationWithoutKey() throws Exception {
        when(taskService.createTask(any(TaskRequestDTO.class),eq(10L),isNull()))
                .thenThrow(new DataIntegrityViolationException("constraint"));
        mockMvc.perform(post("/api/tasks").principal(jwtPrincipal()).contentType(MediaType.APPLICATION_JSON).content(validTaskJson()))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.error").value("Conflict"));
    }

    // 2. GET ALL TASKS
    @Test
    void shouldReturnAllTasks_whenGetAllTasksIsCalled() throws Exception {

        TaskResponseDTO task = createSampleTask();

        when(taskService.getTaskPage(null, null, null, 10L))
                .thenReturn(new TaskPageResponseDTO(List.of(task), null));

        mockMvc.perform(get("/api/tasks")
                        .principal(jwtPrincipal()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].title").value("Prepare report"));

        verify(taskService).getTaskPage(null, null, null, 10L);
    }

    // 3. GET TASK BY ID
    @Test
    void shouldReturnTask_whenTaskIdExists() throws Exception {

        TaskResponseDTO task = createSampleTask();

        when(taskService.getTaskById(1L, 10L))
                .thenReturn(task);

        mockMvc.perform(get("/api/tasks/1").principal(jwtPrincipal()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Prepare report"));

        verify(taskService).getTaskById(1L, 10L);
    }

    // 4. UPDATE TASK
    @Test
    void shouldUpdateTask_whenValidRequestIsProvided() throws Exception {

        TaskResponseDTO task = createSampleTask();

        when(taskService.updateTask(
                eq(1L), any(TaskRequestDTO.class), eq(10L)))
                .thenReturn(task);

        mockMvc.perform(put("/api/tasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validTaskJson()).principal(jwtPrincipal()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Prepare report"));

        verify(taskService).updateTask(
                eq(1L), any(TaskRequestDTO.class), eq(10L));
    }

    // 5. DELETE TASK
    @Test
    void shouldDeleteTask_whenTaskIdExists() throws Exception {

        mockMvc.perform(delete("/api/tasks/1").principal(jwtPrincipal()))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(taskService).deleteTask(1L, 10L);
    }

    // 6. GET TASKS BY USER ID
    @Test
    void shouldReturnTasks_whenUserIdIsProvided() throws Exception {

        TaskResponseDTO task = createSampleTask();

        when(taskService.getTasksByUserId(10L))
                .thenReturn(List.of(task));

        mockMvc.perform(get("/api/tasks/user/10").principal(jwtPrincipal()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].userId").value(10));

        verify(taskService).getTasksByUserId(10L);
    }

    // 7. GET TASKS BY STATUS
    @Test
    void shouldReturnTasks_whenStatusIsProvided() throws Exception {

        TaskResponseDTO task = createSampleTask();

        when(taskService.getTasksByUserId(10L))
                .thenReturn(List.of(task));

        mockMvc.perform(get("/api/tasks/status/TODO")
                        .principal(jwtPrincipal()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("TODO"));

        verify(taskService).getTasksByUserId(10L);
    }
    // 8. VALIDATION ERROR
    @Test
    void shouldReturnBadRequest_whenTaskTitleIsBlank() throws Exception {

        String invalidJson = """
                {
                    "title": "",
                    "description": "Annual report",
                    "status": "TODO",
                    "userId": 10,
                    "dueDate": "2026-12-31"
                }
                """;

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title")
                        .value("Title is required"));

        verify(taskService, never())
                .createTask(any(TaskRequestDTO.class), any(), any());
    }

    // 9. RESOURCE NOT FOUND
    @Test
    void shouldReturnNotFound_whenTaskDoesNotExist() throws Exception {

        when(taskService.getTaskById(99L, 10L))
                .thenThrow(new ResourceNotFoundException(
                        "Task not found with ID: 99"
                ));

        mockMvc.perform(get("/api/tasks/99").principal(jwtPrincipal()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not found"))
                .andExpect(jsonPath("$.message")
                        .value("Task not found with ID: 99"));

        verify(taskService).getTaskById(99L, 10L);
    }

    // 10. INVALID TASK STATUS
    @Test
    void shouldReturnBadRequest_whenTaskStatusIsInvalid() throws Exception {

        when(taskService.updateTask(
                eq(1L), any(TaskRequestDTO.class), eq(10L)))
                .thenThrow(new InvalidTaskStatusException(
                        "A completed task cannot be moved back to another status"
                ));

        mockMvc.perform(put("/api/tasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validTaskJson()).principal(jwtPrincipal()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message")
                        .value("A completed task cannot be moved back to another status"));

        verify(taskService).updateTask(
                eq(1L), any(TaskRequestDTO.class), eq(10L));
    }


    // ---------------- NATIVE SQL SEARCH ----------------

    @Test
    void shouldSearchNativeTasks_whenNoFiltersProvided() throws Exception {

        when(taskService.searchTasksNative(null, 10L))
                .thenReturn(List.of(createSampleTask()));

        mockMvc.perform(get("/api/tasks/search/native")
                        .principal(jwtPrincipal()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Prepare report"));

        verify(taskService).searchTasksNative(null, 10L);
    }

    @Test
    void shouldSearchNativeTasks_whenStatusProvided() throws Exception {

        when(taskService.searchTasksNative(TaskStatus.TODO, 10L))
                .thenReturn(List.of(createSampleTask()));

        mockMvc.perform(get("/api/tasks/search/native")
                        .param("status", "TODO")
                        .principal(jwtPrincipal()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("TODO"));

        verify(taskService).searchTasksNative(TaskStatus.TODO, 10L);
    }
    @Test
    void shouldSearchNativeTasks_whenUserIdProvided() throws Exception {

        when(taskService.searchTasksNative(null, 10L))
                .thenReturn(List.of(createSampleTask()));

        mockMvc.perform(get("/api/tasks/search/native")
                        .param("userId", "10").principal(jwtPrincipal()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].userId").value(10));

        verify(taskService).searchTasksNative(null, 10L);
    }

    @Test
    void shouldSearchNativeTasks_whenBothFiltersProvided() throws Exception {

        when(taskService.searchTasksNative(TaskStatus.TODO, 10L))
                .thenReturn(List.of(createSampleTask()));

        mockMvc.perform(get("/api/tasks/search/native")
                        .param("status", "TODO")
                        .param("userId", "10").principal(jwtPrincipal()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Prepare report"));

        verify(taskService).searchTasksNative(TaskStatus.TODO, 10L);
    }
    @Test
    void shouldReturnForbidden_whenUserRequestsAnotherUsersTasks() throws Exception {

        mockMvc.perform(get("/api/tasks/user/20")
                        .principal(jwtPrincipal()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(taskService);
    }

    @Test
    void shouldReturnForbidden_whenSearchingAnotherUsersTasks() throws Exception {

        mockMvc.perform(get("/api/tasks/search/native")
                        .param("userId", "20")
                        .principal(jwtPrincipal()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(taskService);
    }

    @Test
    void shouldExcludeTasksWithDifferentStatus() throws Exception {

        TaskResponseDTO todoTask = createSampleTask();

        TaskResponseDTO completedTask = new TaskResponseDTO(
                2L,
                "Completed report",
                "Already completed",
                TaskStatus.COMPLETED,
                10L,
                LocalDate.of(2026, 12, 31),
                LocalDateTime.of(2026, 12, 10, 10, 0),
                LocalDateTime.of(2026, 12, 10, 10, 0)
        );

        when(taskService.getTasksByUserId(10L))
                .thenReturn(List.of(todoTask, completedTask));

        mockMvc.perform(get("/api/tasks/status/TODO")
                        .principal(jwtPrincipal()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("TODO"));

        verify(taskService).getTasksByUserId(10L);
    }
}
