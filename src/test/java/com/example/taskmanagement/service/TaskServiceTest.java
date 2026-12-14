
package com.example.taskmanagement.service;

import com.example.taskmanagement.dto.TaskRequestDTO;
import com.example.taskmanagement.dto.TaskResponseDTO;
import com.example.taskmanagement.exception.InvalidTaskStatusException;
import com.example.taskmanagement.exception.ResourceNotFoundException;
import com.example.taskmanagement.model.Task;
import com.example.taskmanagement.model.TaskStatus;
import com.example.taskmanagement.model.User;
import com.example.taskmanagement.repository.TaskRepository;
import com.example.taskmanagement.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TaskService taskService;

    // ---------------- TEST DATA ----------------

    private User createUser() {
        return new User(
                10L,
                "Sais",
                "sais@example.com",
                LocalDateTime.of(2026, 12, 1, 10, 0),
                LocalDateTime.of(2026, 12, 1, 10, 0)
        );
    }

    private Task createTask() {
        return createTask(1L, TaskStatus.TODO);
    }

    private Task createTask(Long id, TaskStatus status) {
        return new Task(
                id,
                "Complete testing",
                "Write unit tests",
                status,
                createUser(),
                LocalDate.of(2026, 12, 15),
                LocalDateTime.of(2026, 12, 1, 10, 0),
                LocalDateTime.of(2026, 12, 1, 10, 0)
        );
    }

    private TaskRequestDTO createTaskRequest() {
        TaskRequestDTO dto = new TaskRequestDTO();

        dto.setTitle("Complete testing");
        dto.setDescription("Write unit tests");
        dto.setStatus(TaskStatus.IN_PROGRESS);
        dto.setUserId(10L);
        dto.setDueDate(LocalDate.of(2026, 12, 20));

        return dto;
    }

    // ---------------- GET TASK BY ID ----------------

    @Test
    void shouldReturnTask_whenTaskExists() {

        // Arrange
        Task task = createTask();

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));

        // Act
        TaskResponseDTO result = taskService.getTaskById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Complete testing", result.getTitle());
        assertEquals(TaskStatus.TODO, result.getStatus());
        assertEquals(10L, result.getUserId());

        verify(taskRepository).findById(1L);
    }

    @Test
    void shouldThrowResourceNotFoundException_whenTaskDoesNotExist() {

        // Arrange
        when(taskRepository.findById(1L))
                .thenReturn(Optional.empty());

        // Act
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.getTaskById(1L)
        );

        // Assert
        assertEquals(
                "Task not found with ID: 1",
                exception.getMessage()
        );

        verify(taskRepository).findById(1L);
    }

    // ---------------- CREATE TASK ----------------

    @Test
    void shouldCreateTask_whenValidRequestIsProvided() {

        // Arrange
        TaskRequestDTO request = createTaskRequest();
        User user = createUser();

        when(userRepository.findById(10L))
                .thenReturn(Optional.of(user));

        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> {
                    Task saved = invocation.getArgument(0);
                    saved.setId(1L);
                    return saved;
                });

        // Act
        TaskResponseDTO result = taskService.createTask(request);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Complete testing", result.getTitle());
        assertEquals(TaskStatus.IN_PROGRESS, result.getStatus());
        assertEquals(10L, result.getUserId());

        verify(userRepository).findById(10L);
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void shouldThrowIllegalArgumentException_whenCreatingTaskWithNullStatus() {

        // Arrange
        TaskRequestDTO request = createTaskRequest();
        request.setStatus(null);

        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> taskService.createTask(request)
        );

        // Assert
        assertEquals("Task Status cannot be null", exception.getMessage());

        verify(userRepository, never()).findById(any());
        verify(taskRepository, never()).save(any());
    }

    @Test
    void shouldThrowResourceNotFoundException_whenCreatingTaskForMissingUser() {

        // Arrange
        TaskRequestDTO request = createTaskRequest();

        when(userRepository.findById(10L))
                .thenReturn(Optional.empty());

        // Act
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.createTask(request)
        );

        // Assert
        assertEquals("User not found with ID: 10", exception.getMessage());

        verify(taskRepository, never()).save(any());
    }

    // ---------------- GET ALL TASKS ----------------

    @Test
    void shouldReturnAllTasks_whenTasksExist() {

        // Arrange
        List<Task> tasks = List.of(
                createTask(1L, TaskStatus.TODO),
                createTask(2L, TaskStatus.COMPLETED)
        );

        when(taskRepository.findAll()).thenReturn(tasks);

        // Act
        List<TaskResponseDTO> result = taskService.getAllTasks();

        // Assert
        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals(2L, result.get(1).getId());

        verify(taskRepository).findAll();
    }

    @Test
    void shouldReturnEmptyList_whenNoTasksExist() {

        // Arrange
        when(taskRepository.findAll()).thenReturn(List.of());

        // Act
        List<TaskResponseDTO> result = taskService.getAllTasks();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(taskRepository).findAll();
    }

    // ---------------- UPDATE TASK ----------------

    @Test
    void shouldUpdateTask_whenValidRequestIsProvided() {

        // Arrange
        Task existingTask = createTask();
        TaskRequestDTO request = createTaskRequest();
        User user = createUser();

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(existingTask));

        when(userRepository.findById(10L))
                .thenReturn(Optional.of(user));

        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        TaskResponseDTO result = taskService.updateTask(1L, request);

        // Assert
        assertNotNull(result);
        assertEquals("Complete testing", result.getTitle());
        assertEquals(TaskStatus.IN_PROGRESS, result.getStatus());
        assertEquals(10L, result.getUserId());

        verify(taskRepository).save(existingTask);
    }

    @Test
    void shouldThrowResourceNotFoundException_whenUpdatingMissingTask() {

        // Arrange
        TaskRequestDTO request = createTaskRequest();

        when(taskRepository.findById(1L))
                .thenReturn(Optional.empty());

        // Act
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.updateTask(1L, request)
        );

        // Assert
        assertEquals(
                "Task not found with ID: 1",
                exception.getMessage()
        );

        verify(userRepository, never()).findById(any());
        verify(taskRepository, never()).save(any());
    }

    @Test
    void shouldThrowIllegalArgumentException_whenUpdatingWithNullStatus() {

        // Arrange
        TaskRequestDTO request = createTaskRequest();
        request.setStatus(null);

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(createTask()));

        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> taskService.updateTask(1L, request)
        );

        // Assert
        assertEquals("Task Status cannot be null", exception.getMessage());

        verify(userRepository, never()).findById(any());
        verify(taskRepository, never()).save(any());
    }

    @Test
    void shouldThrowResourceNotFoundException_whenUpdatingWithMissingUser() {

        // Arrange
        TaskRequestDTO request = createTaskRequest();

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(createTask()));

        when(userRepository.findById(10L))
                .thenReturn(Optional.empty());

        // Act
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.updateTask(1L, request)
        );

        // Assert
        assertEquals("User not found with ID: 10", exception.getMessage());

        verify(taskRepository, never()).save(any());
    }

    @Test
    void shouldThrowInvalidTaskStatusException_whenCompletedTaskMovesBackwards() {

        // Arrange
        Task completedTask = createTask(1L, TaskStatus.COMPLETED);
        TaskRequestDTO request = createTaskRequest();
        request.setStatus(TaskStatus.TODO);

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(completedTask));

        when(userRepository.findById(10L))
                .thenReturn(Optional.of(createUser()));

        // Act
        InvalidTaskStatusException exception = assertThrows(
                InvalidTaskStatusException.class,
                () -> taskService.updateTask(1L, request)
        );

        // Assert
        assertEquals(
                "A completed task cannot be moved back to another status",
                exception.getMessage()
        );

        verify(taskRepository, never()).save(any());
    }

    @Test
    void shouldAllowCompletedTaskToRemainCompleted_whenUpdatingTask() {

        // Arrange
        Task completedTask = createTask(1L, TaskStatus.COMPLETED);
        TaskRequestDTO request = createTaskRequest();
        request.setStatus(TaskStatus.COMPLETED);

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(completedTask));

        when(userRepository.findById(10L))
                .thenReturn(Optional.of(createUser()));

        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        TaskResponseDTO result = taskService.updateTask(1L, request);

        // Assert
        assertEquals(TaskStatus.COMPLETED, result.getStatus());

        verify(taskRepository).save(completedTask);
    }

    // ---------------- DELETE TASK ----------------

    @Test
    void shouldDeleteTask_whenTaskExists() {

        // Arrange
        when(taskRepository.existsById(1L)).thenReturn(true);

        // Act
        assertDoesNotThrow(() -> taskService.deleteTask(1L));

        // Assert
        verify(taskRepository).existsById(1L);
        verify(taskRepository).deleteById(1L);
    }

    @Test
    void shouldThrowResourceNotFoundException_whenDeletingMissingTask() {

        // Arrange
        when(taskRepository.existsById(1L)).thenReturn(false);

        // Act
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.deleteTask(1L)
        );

        // Assert
        assertEquals(
                "Task not found with ID: 1",
                exception.getMessage()
        );

        verify(taskRepository, never()).deleteById(any());
    }

    // ---------------- GET TASKS BY USER ----------------

    @Test
    void shouldReturnTasks_whenUserExists() {

        // Arrange
        when(userRepository.existsById(10L)).thenReturn(true);

        when(taskRepository.findByUser_Id(10L))
                .thenReturn(List.of(createTask()));

        // Act
        List<TaskResponseDTO> result = taskService.getTasksByUserId(10L);

        // Assert
        assertEquals(1, result.size());
        assertEquals(10L, result.get(0).getUserId());

        verify(taskRepository).findByUser_Id(10L);
    }

    @Test
    void shouldReturnEmptyList_whenUserHasNoTasks() {

        // Arrange
        when(userRepository.existsById(10L)).thenReturn(true);

        when(taskRepository.findByUser_Id(10L))
                .thenReturn(List.of());

        // Act
        List<TaskResponseDTO> result = taskService.getTasksByUserId(10L);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldThrowResourceNotFoundException_whenUserDoesNotExist() {

        // Arrange
        when(userRepository.existsById(10L)).thenReturn(false);

        // Act
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.getTasksByUserId(10L)
        );

        // Assert
        assertEquals(
                "User not found with ID: 10",
                exception.getMessage()
        );

        verify(taskRepository, never()).findByUser_Id(any());
    }

    // ---------------- GET TASKS BY STATUS ----------------

    @Test
    void shouldReturnTasks_whenStatusIsValid() {

        // Arrange
        when(taskRepository.findByStatus(TaskStatus.TODO))
                .thenReturn(List.of(createTask()));

        // Act
        List<TaskResponseDTO> result =
                taskService.getTasksByStatus(TaskStatus.TODO);

        // Assert
        assertEquals(1, result.size());
        assertEquals(TaskStatus.TODO, result.get(0).getStatus());

        verify(taskRepository).findByStatus(TaskStatus.TODO);
    }

    @Test
    void shouldReturnEmptyList_whenNoTasksMatchStatus() {

        // Arrange
        when(taskRepository.findByStatus(TaskStatus.COMPLETED))
                .thenReturn(List.of());

        // Act
        List<TaskResponseDTO> result =
                taskService.getTasksByStatus(TaskStatus.COMPLETED);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldThrowIllegalArgumentException_whenStatusIsNull() {

        // Arrange
        // No repository setup is required.

        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> taskService.getTasksByStatus(null)
        );

        // Assert
        assertEquals("Task Status cannot be null", exception.getMessage());

        verify(taskRepository, never()).findByStatus(any());
    }

    // ---------------- NATIVE SQL SEARCH ----------------

    @Test
    void shouldSearchTasksNative_whenStatusIsNull() {

        Task task = createTask(1L, TaskStatus.TODO);

        when(taskRepository.searchTasksNative(null, 10L))
                .thenReturn(List.of(task));

        List<TaskResponseDTO> result =
                taskService.searchTasksNative(null, 10L);

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals(TaskStatus.TODO, result.get(0).getStatus());

        verify(taskRepository).searchTasksNative(null, 10L);
    }

    @Test
    void shouldSearchTasksNative_whenStatusIsProvided() {

        Task task = createTask(1L, TaskStatus.TODO);

        when(taskRepository.searchTasksNative("TODO", 10L))
                .thenReturn(List.of(task));

        List<TaskResponseDTO> result =
                taskService.searchTasksNative(TaskStatus.TODO, 10L);

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals(TaskStatus.TODO, result.get(0).getStatus());

        verify(taskRepository).searchTasksNative("TODO", 10L);
    }

}
