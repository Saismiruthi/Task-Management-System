package com.example.taskmanagement.service;

import com.example.taskmanagement.model.TaskStatus;

public interface TaskStatusTransitionRule {

    void validate(TaskStatus currentStatus, TaskStatus newStatus);
}