package com.example.taskmanagement.service;

import com.example.taskmanagement.dto.TaskRequestDTO;
import com.example.taskmanagement.dto.TaskResponseDTO;
import com.example.taskmanagement.exception.ResourceNotFoundException;
import com.example.taskmanagement.model.Task;
import com.example.taskmanagement.model.TaskStatus;
import com.example.taskmanagement.repository.TaskRepository;
import com.example.taskmanagement.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private TaskResponseDTO convertToDTO(Task task)
    {
        return  new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getUserId()
        );
    }
    public TaskService(TaskRepository taskRepository, UserRepository userRepository)
    {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    public TaskResponseDTO createTask(TaskRequestDTO taskDTO)
    {
       Task task = new Task();

       task.setTitle(taskDTO.getTitle());
       task.setDescription(taskDTO.getDescription());
       task.setStatus(taskDTO.getStatus());
       task.setUserId(taskDTO.getUserId());

       if(!userRepository.existsById(task.getUserId()))
       {
           throw new ResourceNotFoundException("User not found with ID : "+ task.getUserId());
       }
       Task savedTask = taskRepository.save(task);
        return convertToDTO(savedTask);

    }

    public List<TaskResponseDTO> getAllTasks()

    {
        return taskRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    public TaskResponseDTO getTaskById(Long id)
    {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with ID : "+ id));
        return convertToDTO(task);
    }

    public TaskResponseDTO updateTask(Long id, TaskRequestDTO taskDTO)
    {
        Task existingTask = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with ID : " + id));

        if(!userRepository.existsById(taskDTO.getUserId()))
        {
            throw  new ResourceNotFoundException("User not Found with ID : "+ taskDTO.getUserId());
        }
        existingTask.setTitle(taskDTO.getTitle());
        existingTask.setDescription(taskDTO.getDescription());
        existingTask.setStatus(taskDTO.getStatus());
        existingTask.setUserId(taskDTO.getUserId());
        Task savedTask = taskRepository.save(existingTask);
        return convertToDTO(savedTask);
    }

    public void deleteTask(Long id)
    {
        if(!taskRepository.existsById(id))
        {
            throw new ResourceNotFoundException("Task not Found with ID : "+ id);
        }
        taskRepository.deleteById(id);
    }
    public List<TaskResponseDTO> getTasksByUserId(Long userId)
    {
        if(!userRepository.existsById(userId))
        {
            throw  new ResourceNotFoundException("User not found with ID : "+ userId);
        }
        return taskRepository.findByUserId(userId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }
    public List<TaskResponseDTO> getTasksByStatus(TaskStatus status)
    {
        if(status == null)
        {
            throw new IllegalArgumentException("Task Status cannot be null");
        }
        return  taskRepository.findByStatus(status)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }
}
