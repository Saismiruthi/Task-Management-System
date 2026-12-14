package com.example.taskmanagement.service;

import com.example.taskmanagement.exception.InvalidTaskStatusException;
import com.example.taskmanagement.model.TaskStatus;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskStatusPolicyTest {

    private final TaskStatusPolicy policy =
            new TaskStatusPolicy(
                    List.of(new CompletedTaskTransitionRule())
            );

    @Test
    void shouldAllowValidTransition() {
        assertDoesNotThrow(() ->
                policy.validateTransition(
                        TaskStatus.TODO,
                        TaskStatus.IN_PROGRESS
                ));
    }

    @Test
    void shouldRejectInvalidTransition() {
        assertThrows(InvalidTaskStatusException.class, () ->
                policy.validateTransition(
                        TaskStatus.COMPLETED,
                        TaskStatus.TODO
                ));
    }
}