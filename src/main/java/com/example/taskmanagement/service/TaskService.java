
package com.example.taskmanagement.service;

import com.example.taskmanagement.dto.TaskRequestDTO;
import com.example.taskmanagement.dto.TaskResponseDTO;
import com.example.taskmanagement.exception.ResourceNotFoundException;
import com.example.taskmanagement.exception.IdempotencyConflictException;
import com.example.taskmanagement.mapper.TaskMapper;
import com.example.taskmanagement.model.Task;
import com.example.taskmanagement.model.TaskStatus;
import com.example.taskmanagement.model.User;
import com.example.taskmanagement.repository.TaskRepository;
import com.example.taskmanagement.repository.UserRepository;
import com.example.taskmanagement.repository.TaskIdempotencyRepository;
import com.example.taskmanagement.model.TaskIdempotency;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.time.LocalDateTime;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import com.example.taskmanagement.dto.TaskPageResponseDTO;
import org.springframework.data.domain.PageRequest;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.taskmanagement.repository.EmailJobRepository;
import com.example.taskmanagement.model.EmailJob;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TaskMapper taskMapper;
    private final TaskStatusPolicy taskStatusPolicy;
    private final TaskIdempotencyRepository idempotencyRepository;
    private final EmailJobRepository emailJobRepository;

    @Autowired
    public TaskService(
            TaskRepository taskRepository,
            UserRepository userRepository,
            TaskMapper taskMapper,
            TaskStatusPolicy taskStatusPolicy,
            TaskIdempotencyRepository idempotencyRepository,
            EmailJobRepository emailJobRepository) {

        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.taskMapper = taskMapper;
        this.taskStatusPolicy = taskStatusPolicy;
        this.idempotencyRepository = idempotencyRepository;
        this.emailJobRepository = emailJobRepository;
    }

    // CREATE TASK
    // Task is assigned to the authenticated user.

    @Transactional
    public TaskResponseDTO createTask(
            TaskRequestDTO taskDTO,
            Long authenticatedUserId) {

        return createTask(taskDTO, authenticatedUserId, null);
    }

    @Transactional
    public synchronized TaskResponseDTO createTask(TaskRequestDTO taskDTO, Long authenticatedUserId, String idempotencyKey) {

        if (taskDTO.getStatus() == null) {
            throw new IllegalArgumentException(
                    "Task Status cannot be null"
            );
        }

        User requestedUser = userRepository.findById(taskDTO.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with ID: " + taskDTO.getUserId()));
        if (!requestedUser.getId().equals(authenticatedUserId)) {
            throw new AccessDeniedException("You cannot reassign another user's task");
        }

        String requestHash = hashRequest(taskDTO, authenticatedUserId);
        if (idempotencyKey != null && idempotencyRepository != null) {
            idempotencyRepository.deleteByExpiresAtBefore(LocalDateTime.now());
            var previous = idempotencyRepository.findByKey(idempotencyKey);
            if (previous.isPresent()) {
                if (!previous.get().getRequestHash().equals(requestHash)) throw new IdempotencyConflictException();
                return taskMapper.toResponseDTO(previous.get().getTask());
            }
        }
        User user = requestedUser;

        Task task = new Task();

        task.setTitle(taskDTO.getTitle());
        task.setDescription(taskDTO.getDescription());
        task.setStatus(taskDTO.getStatus());
        task.setUser(user);
        task.setDueDate(taskDTO.getDueDate());

        Task savedTask = taskRepository.save(task);
        if (emailJobRepository != null) emailJobRepository.save(new EmailJob(savedTask, user.getEmail(), LocalDateTime.now()));

        if (idempotencyKey != null && idempotencyRepository != null) {
            idempotencyRepository.save(new TaskIdempotency(idempotencyKey, requestHash, savedTask, LocalDateTime.now().plusHours(24)));
        }

        return taskMapper.toResponseDTO(savedTask);
    }

    private String hashRequest(TaskRequestDTO dto, Long authenticatedUserId) {
        String value = String.join("\n", String.valueOf(dto.getTitle()), String.valueOf(dto.getDescription()),
                String.valueOf(dto.getStatus()), String.valueOf(dto.getUserId()), String.valueOf(dto.getDueDate()), String.valueOf(authenticatedUserId));
        try {
            return HexFormat.of().formatHex(digest(value));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    protected byte[] digest(String value) throws NoSuchAlgorithmException {
        return MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
    }

    @Transactional(readOnly = true)
    public TaskResponseDTO resolveIdempotentResult(String key, TaskRequestDTO body, Long ownerId) {
        TaskIdempotency previous = idempotencyRepository.findByKey(key).orElseThrow(() -> new IllegalStateException("Idempotency conflict could not be resolved"));
        if (!previous.getRequestHash().equals(hashRequest(body, ownerId))) throw new IdempotencyConflictException();
        return taskMapper.toResponseDTO(previous.getTask());
    }

    // GET ALL TASKS

    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getAllTasks() {

        return taskRepository.findAll()
                .stream()
                .map(taskMapper::toResponseDTO)
                .toList();
    }


    @Transactional(readOnly = true)
    public TaskPageResponseDTO getTaskPage(
            Integer requestedLimit,
            String after,
            TaskStatus status,
            Long authenticatedUserId) {

        int limit = requestedLimit == null
                ? 20
                : Math.max(1, Math.min(requestedLimit, 100));

        Long afterId = null;

        if (after != null && !after.isBlank()) {
            try {
                afterId = Long.valueOf(after);
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException(
                        "Cursor must be a task ID"
                );
            }

            if (afterId <= 0) {
                throw new IllegalArgumentException(
                        "Cursor must be a positive task ID"
                );
            }
        }

        String statusValue =
                status == null ? null : status.name();

        List<Task> found = taskRepository.findCursorPage(
                authenticatedUserId,
                statusValue,
                afterId,
                PageRequest.of(0, limit + 1)
        );

        boolean hasMore = found.size() > limit;

        List<Task> page = hasMore
                ? found.subList(0, limit)
                : found;

        List<TaskResponseDTO> items = page.stream()
                .map(taskMapper::toResponseDTO)
                .toList();

        String next = hasMore
                ? String.valueOf(page.get(page.size() - 1).getId())
                : null;

        return new TaskPageResponseDTO(items, next);
    }


    // GET TASK BY ID
// Only the owner can view their task.

    @Transactional(readOnly = true)
    public TaskResponseDTO getTaskById(
            Long id,
            Long authenticatedUserId) {

        Task task = taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Task not found with ID: " + id
                        )
                );

        verifyTaskOwnership(task, authenticatedUserId);

        return taskMapper.toResponseDTO(task);
    }

    // UPDATE TASK
    // Only the owner can update their task.

    @Transactional
    public TaskResponseDTO updateTask(
            Long id,
            TaskRequestDTO taskDTO,
            Long authenticatedUserId) {

        Task existingTask = taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Task not found with ID: " + id
                        )
                );

        verifyTaskOwnership(existingTask, authenticatedUserId);

        if (taskDTO.getStatus() == null) {
            throw new IllegalArgumentException(
                    "Task Status cannot be null"
            );
        }

        taskStatusPolicy.validateTransition(
                existingTask.getStatus(),
                taskDTO.getStatus()
        );

        User requestedUser = userRepository.findById(taskDTO.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with ID: " + taskDTO.getUserId()));
        if (!requestedUser.getId().equals(authenticatedUserId)) {
            throw new AccessDeniedException("You cannot reassign another user's task");
        }

        existingTask.setTitle(taskDTO.getTitle());
        existingTask.setDescription(taskDTO.getDescription());
        existingTask.setStatus(taskDTO.getStatus());
        existingTask.setDueDate(taskDTO.getDueDate());

        // Ownership cannot be changed through the request body.

        Task savedTask = taskRepository.save(existingTask);

        return taskMapper.toResponseDTO(savedTask);
    }

    // DELETE TASK
    // Only the owner can delete their task.

    @Transactional
    public void deleteTask(Long id, Long authenticatedUserId) {

        Task existingTask = taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Task not found with ID: " + id
                        )
                );

        verifyTaskOwnership(existingTask, authenticatedUserId);

        if (emailJobRepository != null) emailJobRepository.deleteByTask_Id(id);
        if (idempotencyRepository != null) idempotencyRepository.deleteByTask_Id(id);

        taskRepository.delete(existingTask);
    }

    // CHECK TASK OWNERSHIP

    private void verifyTaskOwnership(
            Task task,
            Long authenticatedUserId) {

        if (task.getUser() == null
                || !task.getUser().getId().equals(authenticatedUserId)) {

            throw new AccessDeniedException(
                    "You cannot access or modify another user's task"
            );
        }
    }

    // GET TASKS BY USER

    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getTasksByUserId(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException(
                    "User not found with ID: " + userId
            );
        }

        return taskRepository.findByUser_Id(userId)
                .stream()
                .map(taskMapper::toResponseDTO)
                .toList();
    }

    // GET TASKS BY STATUS

    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getTasksByStatus(TaskStatus status) {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Task Status cannot be null"
            );
        }

        return taskRepository.findByStatus(status)
                .stream()
                .map(taskMapper::toResponseDTO)
                .toList();
    }

    // NATIVE SQL SEARCH

    @Transactional(readOnly = true)
    public List<TaskResponseDTO> searchTasksNative(
            TaskStatus status,
            Long userId) {

        String statusValue = (status == null)
                ? null
                : status.name();

        return taskRepository.searchTasksNative(statusValue, userId)
                .stream()
                .map(taskMapper::toResponseDTO)
                .toList();
    }
}
