package com.example.taskmanagement.service;

import com.example.taskmanagement.exception.InvalidTaskStatusException;
import com.example.taskmanagement.model.TaskStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CompletedTaskTransitionRuleTest {

    private final CompletedTaskTransitionRule rule =
            new CompletedTaskTransitionRule();

    @Test
    void shouldAllowTransition_whenCurrentStatusIsNotCompleted() {
        assertDoesNotThrow(() ->
                rule.validate(TaskStatus.TODO, TaskStatus.IN_PROGRESS));
    }

    @Test
    void shouldAllowTransition_whenCompletedStatusRemainsCompleted() {
        assertDoesNotThrow(() ->
                rule.validate(TaskStatus.COMPLETED, TaskStatus.COMPLETED));
    }

    @Test
    void shouldThrowException_whenCompletedTaskMovesToTodo() {
        assertThrows(InvalidTaskStatusException.class, () ->
                rule.validate(TaskStatus.COMPLETED, TaskStatus.TODO));
    }

    @Test
    void shouldThrowException_whenCompletedTaskMovesToInProgress() {
        assertThrows(InvalidTaskStatusException.class, () ->
                rule.validate(TaskStatus.COMPLETED, TaskStatus.IN_PROGRESS));
    }
}