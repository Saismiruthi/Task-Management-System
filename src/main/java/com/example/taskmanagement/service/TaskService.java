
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

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository,
                       UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    private TaskResponseDTO convertToDTO(Task task) {
        return new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getUser().getId(),
                task.getDueDate(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }

    @Transactional
    public TaskResponseDTO createTask(TaskRequestDTO taskDTO) {

        if (taskDTO.getStatus() == null) {
            throw new IllegalArgumentException(
                    "Task Status cannot be null"
            );
        }

        User user = userRepository.findById(taskDTO.getUserId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with ID: "+ taskDTO.getUserId()));

        Task task = new Task();

        task.setTitle(taskDTO.getTitle());
        task.setDescription(taskDTO.getDescription());
        task.setStatus(taskDTO.getStatus());
        task.setUser(user);
        task.setDueDate(taskDTO.getDueDate());


        Task savedTask = taskRepository.save(task);

        return convertToDTO(savedTask);
    }

    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getAllTasks() {
        return taskRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public TaskResponseDTO getTaskById(Long id) {

        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Task not found with ID: " + id
                ));

        return convertToDTO(task);
    }

    @Transactional
    public TaskResponseDTO updateTask(Long id, TaskRequestDTO taskDTO) {

        Task existingTask = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Task not found with ID: " + id
                ));

        if (taskDTO.getStatus() == null) {
            throw new IllegalArgumentException(
                    "Task Status cannot be null"
            );
        }

        User user = userRepository.findById(taskDTO.getUserId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + taskDTO.getUserId()
                        )
                );

        // Prevent completed tasks from moving backwards
        if (existingTask.getStatus() == TaskStatus.COMPLETED
                && taskDTO.getStatus() != TaskStatus.COMPLETED) {

            throw new InvalidTaskStatusException(
                    "A completed task cannot be moved back to another status"
            );
        }

        existingTask.setTitle(taskDTO.getTitle());
        existingTask.setDescription(taskDTO.getDescription());
        existingTask.setStatus(taskDTO.getStatus());
        existingTask.setUser(user);
        existingTask.setDueDate(taskDTO.getDueDate());

        Task savedTask = taskRepository.save(existingTask);

        return convertToDTO(savedTask);
    }

    @Transactional
    public void deleteTask(Long id) {

        if (!taskRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Task not found with ID: " + id
            );
        }

        taskRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getTasksByUserId(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException(
                    "User not found with ID: " + userId
            );
        }

        return taskRepository.findByUser_Id(userId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getTasksByStatus(TaskStatus status) {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Task Status cannot be null"
            );
        }

        return taskRepository.findByStatus(status)
                .stream()
                .map(this::convertToDTO)
                .toList();


    }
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
