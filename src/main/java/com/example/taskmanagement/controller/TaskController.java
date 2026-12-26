
package com.example.taskmanagement.controller;

import com.example.taskmanagement.dto.TaskRequestDTO;
import com.example.taskmanagement.dto.TaskResponseDTO;
import com.example.taskmanagement.dto.TaskPageResponseDTO;
import com.example.taskmanagement.model.TaskStatus;
import com.example.taskmanagement.service.TaskService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // CREATE TASK
    @PostMapping
    public ResponseEntity<TaskResponseDTO> createTask(
            @Valid @RequestBody TaskRequestDTO taskDTO,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @AuthenticationPrincipal Jwt jwt) {

        Long authenticatedUserId =
                Long.valueOf(jwt.getSubject());

        if (idempotencyKey != null) {
            try { java.util.UUID.fromString(idempotencyKey); }
            catch (IllegalArgumentException exception) {
                throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "Idempotency-Key must be a UUID");
            }
        }
        TaskResponseDTO createdTask;
        try {
            createdTask = taskService.createTask(taskDTO, authenticatedUserId, idempotencyKey);
        } catch (org.springframework.dao.DataIntegrityViolationException exception) {
            if (idempotencyKey == null) throw exception;
            createdTask = taskService.resolveIdempotentResult(idempotencyKey, taskDTO, authenticatedUserId);
        }

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdTask);
    }

    // GET ALL TASKS — only authenticated user's tasks
    @GetMapping
    public ResponseEntity<TaskPageResponseDTO> getAllTasks(
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) String after,
            @RequestParam(required = false) TaskStatus status,
            @AuthenticationPrincipal Jwt jwt) {

        Long authenticatedUserId =
                Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                taskService.getTaskPage(
                        limit,
                        after,
                        status,
                        authenticatedUserId
                )
        );
    }

// GET TASK BY ID
// Only the authenticated owner can view their task.

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> getTaskById(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        Long authenticatedUserId =
                Long.valueOf(jwt.getSubject());

        TaskResponseDTO task =
                taskService.getTaskById(
                        id,
                        authenticatedUserId
                );

        return ResponseEntity.ok(task);
    }


    // UPDATE TASK
    @PutMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequestDTO taskDTO,
            @AuthenticationPrincipal Jwt jwt) {

        Long authenticatedUserId =
                Long.valueOf(jwt.getSubject());

        TaskResponseDTO updatedTask =
                taskService.updateTask(
                        id,
                        taskDTO,
                        authenticatedUserId
                );

        return ResponseEntity.ok(updatedTask);
    }

    // DELETE TASK
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        Long authenticatedUserId =
                Long.valueOf(jwt.getSubject());

        taskService.deleteTask(id, authenticatedUserId);

        return ResponseEntity.noContent().build();
    }

    // GET TASKS BY USER
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TaskResponseDTO>> getTasksByUserId(
            @PathVariable Long userId,
            @AuthenticationPrincipal Jwt jwt) {

        Long authenticatedUserId = Long.valueOf(jwt.getSubject());

        if (!authenticatedUserId.equals(userId)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You cannot access another user's tasks"
            );
        }

        List<TaskResponseDTO> tasks =
                taskService.getTasksByUserId(authenticatedUserId);

        return ResponseEntity.ok(tasks);
    }

    // GET TASKS BY STATUS
    @GetMapping("/status/{status}")
    public ResponseEntity<List<TaskResponseDTO>> getTasksByStatus(
            @PathVariable TaskStatus status,
            @AuthenticationPrincipal Jwt jwt) {

        Long authenticatedUserId =
                Long.valueOf(jwt.getSubject());

        List<TaskResponseDTO> tasks =
                taskService.getTasksByUserId(authenticatedUserId)
                        .stream()
                        .filter(task -> task.getStatus() == status)
                        .toList();

        return ResponseEntity.ok(tasks);
    }

    // NATIVE SQL SEARCH
    @GetMapping("/search/native")
    public ResponseEntity<List<TaskResponseDTO>> searchTasksNative(
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) Long userId,
            @AuthenticationPrincipal Jwt jwt) {

        Long authenticatedUserId =
                Long.valueOf(jwt.getSubject());

        if (userId != null && !authenticatedUserId.equals(userId)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You cannot search another user's tasks"
            );
        }

        List<TaskResponseDTO> tasks =
                taskService.searchTasksNative(
                        status,
                        authenticatedUserId
                );

        return ResponseEntity.ok(tasks);
    }
}
