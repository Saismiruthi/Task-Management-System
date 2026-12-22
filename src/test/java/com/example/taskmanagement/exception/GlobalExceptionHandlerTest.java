
package com.example.taskmanagement.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    @Test
    void returnsForbiddenForAccessDenied() {
        var response = new GlobalExceptionHandler().handleAccessDenied(new AccessDeniedException("denied"));
        assertEquals(403, response.getStatusCode().value());
        assertEquals("Forbidden", response.getBody().get("error"));
    }

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void shouldReturnNotFound_whenResourceNotFoundExceptionOccurs() {

        ResourceNotFoundException exception =
                new ResourceNotFoundException("User not found with ID: 1");

        ResponseEntity<Map<String, String>> response =
                handler.handleNotFound(exception);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Not found", response.getBody().get("error"));
        assertEquals(
                "User not found with ID: 1",
                response.getBody().get("message")
        );
    }

    @Test
    void shouldReturnBadRequest_whenValidationFails() {

        MethodArgumentNotValidException exception =
                mock(MethodArgumentNotValidException.class);

        BindingResult bindingResult = mock(BindingResult.class);

        FieldError fieldError = new FieldError(
                "taskRequestDTO",
                "title",
                "Title is required"
        );

        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors())
                .thenReturn(List.of(fieldError));

        ResponseEntity<Map<String, String>> response =
                handler.handleValidationErros(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(
                "Title is required",
                response.getBody().get("title")
        );
    }

    @Test
    void shouldReturnConflict_whenUserHasTasksExceptionOccurs() {

        UserHasTasksException exception =
                new UserHasTasksException(
                        "Cannot delete user because tasks are assigned"
                );

        ResponseEntity<Map<String, String>> response =
                handler.handleUserHasTasks(exception);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Conflict", response.getBody().get("error"));
        assertEquals(
                "Cannot delete user because tasks are assigned",
                response.getBody().get("message")
        );
    }

    @Test
    void shouldReturnConflict_whenDuplicateEmailExceptionOccurs() {

        DuplicateEmailException exception =
                new DuplicateEmailException("Email already exists");

        ResponseEntity<Map<String, String>> response =
                handler.handleDuplicateEmail(exception);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Conflict", response.getBody().get("error"));
        assertEquals(
                "Email already exists",
                response.getBody().get("message")
        );
    }

    @Test
    void shouldReturnBadRequest_whenInvalidTaskStatusExceptionOccurs() {

        InvalidTaskStatusException exception =
                new InvalidTaskStatusException(
                        "A completed task cannot be moved back to another status"
                );

        ResponseEntity<Map<String, String>> response =
                handler.handleInvalidTaskStatus(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Bad Request", response.getBody().get("error"));
        assertEquals(
                "A completed task cannot be moved back to another status",
                response.getBody().get("message")
        );
    }
    @Test
    void shouldReturnBadRequest_whenIllegalArgumentExceptionOccurs() {

        IllegalArgumentException exception =
                new IllegalArgumentException("Invalid argument");

        ResponseEntity<Map<String, String>> response =
                handler.handleIllegalArgument(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Bad Request", response.getBody().get("error"));
        assertEquals("Invalid argument", response.getBody().get("message"));
    }
}
