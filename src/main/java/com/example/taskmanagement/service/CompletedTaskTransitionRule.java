package com.example.taskmanagement.service;

import com.example.taskmanagement.exception.InvalidTaskStatusException;
import com.example.taskmanagement.model.TaskStatus;
import org.springframework.stereotype.Component;

@Component
public class CompletedTaskTransitionRule
        implements TaskStatusTransitionRule {

    @Override
    public void validate(
            TaskStatus currentStatus,
            TaskStatus newStatus) {

        if (currentStatus == TaskStatus.COMPLETED
                && newStatus != TaskStatus.COMPLETED) {

            throw new InvalidTaskStatusException(
                    "A completed task cannot be moved back to another status"
            );
        }
    }
}