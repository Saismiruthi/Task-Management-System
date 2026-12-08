package com.example.taskmanagement.dto;

import com.example.taskmanagement.model.TaskStatus;
import jakarta.validation.constraints.*;


public class TaskRequestDTO {

    @NotBlank(message = "Title is required")
    @Size(max = 100, message = "Title cannot exceed 100 characters")
    private String title;

    private String description;

    @NotNull(message = "Task Status is required")
    private TaskStatus status;

    @NotNull(message = "User Id is required")
    private Long userId;

    public TaskRequestDTO()
    {

    }

    public String getTitle()
    {
        return  title;
    }
    public  void setTitle(String title)
    {
        this.title = title;
    }

    public String getDescription()
    {
        return description;
    }
    public  void setDescription(String description)
    {
        this.description=description;
    }

    public TaskStatus getStatus()
    {
        return status;
    }
    public void setStatus(TaskStatus status)
    {
        this.status = status;
    }

    public Long getUserId()
    {
        return  userId;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }
}
