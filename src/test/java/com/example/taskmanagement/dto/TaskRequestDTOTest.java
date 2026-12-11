
package com.example.taskmanagement.dto;

import com.example.taskmanagement.model.TaskStatus;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import jakarta.validation.ConstraintViolation;

import static org.junit.jupiter.api.Assertions.*;

class TaskRequestDTOTest {

    private static ValidatorFactory validatorFactory;
    private Validator validator;

    @BeforeAll
    static void createValidatorFactory() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
    }

    @BeforeEach
    void setUp() {
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidatorFactory() {
        validatorFactory.close();
    }

    private TaskRequestDTO createValidTaskRequest() {

        TaskRequestDTO dto = new TaskRequestDTO();

        dto.setTitle("Learn Spring Boot");
        dto.setDescription("Practice REST APIs");
        dto.setStatus(TaskStatus.TODO);
        dto.setUserId(1L);
        dto.setDueDate(LocalDate.of(2026, 12, 31));

        return dto;
    }

    @Test
    void shouldSetAndGetAllFields_whenValidValuesAreProvided() {

        TaskRequestDTO dto = createValidTaskRequest();

        assertEquals("Learn Spring Boot", dto.getTitle());
        assertEquals("Practice REST APIs", dto.getDescription());
        assertEquals(TaskStatus.TODO, dto.getStatus());
        assertEquals(1L, dto.getUserId());
        assertEquals(
                LocalDate.of(2026, 12, 31),
                dto.getDueDate()
        );
    }

    @Test
    void shouldPassValidation_whenRequestIsValid() {

        TaskRequestDTO dto = createValidTaskRequest();

        Set<ConstraintViolation<TaskRequestDTO>> violations =
                validator.validate(dto);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldFailValidation_whenTitleIsBlank() {

        TaskRequestDTO dto = createValidTaskRequest();
        dto.setTitle("");

        Set<ConstraintViolation<TaskRequestDTO>> violations =
                validator.validate(dto);

        assertTrue(violations.stream().anyMatch(
                violation ->
                        violation.getPropertyPath().toString().equals("title")
                                && violation.getMessage()
                                .equals("Title is required")
        ));
    }

    @Test
    void shouldFailValidation_whenTitleExceeds100Characters() {

        TaskRequestDTO dto = createValidTaskRequest();
        dto.setTitle("A".repeat(101));

        Set<ConstraintViolation<TaskRequestDTO>> violations =
                validator.validate(dto);

        assertTrue(violations.stream().anyMatch(
                violation ->
                        violation.getPropertyPath().toString().equals("title")
                                && violation.getMessage()
                                .equals("Title cannot exceed 100 characters")
        ));
    }

    @Test
    void shouldFailValidation_whenStatusIsNull() {

        TaskRequestDTO dto = createValidTaskRequest();
        dto.setStatus(null);

        Set<ConstraintViolation<TaskRequestDTO>> violations =
                validator.validate(dto);

        assertTrue(violations.stream().anyMatch(
                violation ->
                        violation.getPropertyPath().toString().equals("status")
                                && violation.getMessage()
                                .equals("Task Status is required")
        ));
    }

    @Test
    void shouldFailValidation_whenUserIdIsNull() {

        TaskRequestDTO dto = createValidTaskRequest();
        dto.setUserId(null);

        Set<ConstraintViolation<TaskRequestDTO>> violations =
                validator.validate(dto);

        assertTrue(violations.stream().anyMatch(
                violation ->
                        violation.getPropertyPath().toString().equals("userId")
                                && violation.getMessage()
                                .equals("User Id is required")
        ));
    }
}
