package com.example.taskmanagement.service;

import com.example.taskmanagement.model.TaskStatus;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TaskStatusPolicy {

    private final List<TaskStatusTransitionRule> transitionRules;

    public TaskStatusPolicy(
            List<TaskStatusTransitionRule> transitionRules) {
        this.transitionRules = transitionRules;
    }

    public void validateTransition(
            TaskStatus currentStatus,
            TaskStatus newStatus) {

        for (TaskStatusTransitionRule rule : transitionRules) {
            rule.validate(currentStatus, newStatus);
        }
    }
}