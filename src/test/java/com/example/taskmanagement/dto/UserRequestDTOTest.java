
package com.example.taskmanagement.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.ConstraintViolation;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UserRequestDTOTest {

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

    private UserRequestDTO createValidUserRequest() {
        UserRequestDTO dto = new UserRequestDTO();

        dto.setName("Sais");
        dto.setEmail("sais@example.com");
        dto.setPassword("Sais@12345");

        return dto;
    }

    @Test
    void shouldSetAndGetAllFields_whenValidValuesAreProvided() {
        UserRequestDTO dto = createValidUserRequest();

        assertEquals("Sais", dto.getName());
        assertEquals("sais@example.com", dto.getEmail());
        assertEquals("Sais@12345", dto.getPassword());
    }

    @Test
    void shouldPassValidation_whenRequestIsValid() {
        UserRequestDTO dto = createValidUserRequest();

        Set<ConstraintViolation<UserRequestDTO>> violations =
                validator.validate(dto);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldFailValidation_whenNameIsBlank() {
        UserRequestDTO dto = createValidUserRequest();
        dto.setName("");

        Set<ConstraintViolation<UserRequestDTO>> violations =
                validator.validate(dto);

        assertTrue(violations.stream().anyMatch(
                violation ->
                        violation.getPropertyPath().toString().equals("name")
                                && violation.getMessage()
                                .equals("Name is required")
        ));
    }

    @Test
    void shouldFailValidation_whenNameIsTooShort() {
        UserRequestDTO dto = createValidUserRequest();
        dto.setName("A");

        Set<ConstraintViolation<UserRequestDTO>> violations =
                validator.validate(dto);

        assertTrue(violations.stream().anyMatch(
                violation ->
                        violation.getPropertyPath().toString().equals("name")
                                && violation.getMessage()
                                .equals("Name must be between 2 and 50 characters")
        ));
    }

    @Test
    void shouldFailValidation_whenNameExceeds50Characters() {
        UserRequestDTO dto = createValidUserRequest();
        dto.setName("A".repeat(51));

        Set<ConstraintViolation<UserRequestDTO>> violations =
                validator.validate(dto);

        assertTrue(violations.stream().anyMatch(
                violation ->
                        violation.getPropertyPath().toString().equals("name")
                                && violation.getMessage()
                                .equals("Name must be between 2 and 50 characters")
        ));
    }

    @Test
    void shouldFailValidation_whenEmailIsBlank() {
        UserRequestDTO dto = createValidUserRequest();
        dto.setEmail("");

        Set<ConstraintViolation<UserRequestDTO>> violations =
                validator.validate(dto);

        assertTrue(violations.stream().anyMatch(
                violation ->
                        violation.getPropertyPath().toString().equals("email")
                                && violation.getMessage()
                                .equals("Email is required")
        ));
    }

    @Test
    void shouldFailValidation_whenEmailFormatIsInvalid() {
        UserRequestDTO dto = createValidUserRequest();
        dto.setEmail("invalid-email");

        Set<ConstraintViolation<UserRequestDTO>> violations =
                validator.validate(dto);

        assertTrue(violations.stream().anyMatch(
                violation ->
                        violation.getPropertyPath().toString().equals("email")
                                && violation.getMessage()
                                .equals("Enter a valid email address")
        ));
    }
}
