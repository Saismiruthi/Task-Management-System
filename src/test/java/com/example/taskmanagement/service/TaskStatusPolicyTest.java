
package com.example.taskmanagement.service;

import com.example.taskmanagement.exception.InvalidTaskStatusException;
import com.example.taskmanagement.model.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskStatusPolicyTest {

    private TaskStatusPolicy taskStatusPolicy;

    @BeforeEach
    void setUp() {
        taskStatusPolicy = new TaskStatusPolicy(
                List.of(new CompletedTaskTransitionRule())
        );
    }

    @Test
    void shouldAllowTransitionFromTodoToInProgress() {
        assertDoesNotThrow(() ->
                taskStatusPolicy.validateTransition(
                        TaskStatus.TODO,
                        TaskStatus.IN_PROGRESS
                )
        );
    }

    @Test
    void shouldAllowTransitionFromInProgressToCompleted() {
        assertDoesNotThrow(() ->
                taskStatusPolicy.validateTransition(
                        TaskStatus.IN_PROGRESS,
                        TaskStatus.COMPLETED
                )
        );
    }

    @Test
    void shouldAllowCompletedTaskToRemainCompleted() {
        assertDoesNotThrow(() ->
                taskStatusPolicy.validateTransition(
                        TaskStatus.COMPLETED,
                        TaskStatus.COMPLETED
                )
        );
    }

    @Test
    void shouldRejectTransitionFromCompletedToTodo() {
        InvalidTaskStatusException exception = assertThrows(
                InvalidTaskStatusException.class,
                () -> taskStatusPolicy.validateTransition(
                        TaskStatus.COMPLETED,
                        TaskStatus.TODO
                )
        );

        assertEquals(
                "A completed task cannot be moved back to another status",
                exception.getMessage()
        );
    }

    @Test
    void shouldRejectTransitionFromCompletedToInProgress() {
        assertThrows(
                InvalidTaskStatusException.class,
                () -> taskStatusPolicy.validateTransition(
                        TaskStatus.COMPLETED,
                        TaskStatus.IN_PROGRESS
                )
        );
    }
}
