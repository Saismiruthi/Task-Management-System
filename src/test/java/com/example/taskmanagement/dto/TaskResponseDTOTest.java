
package com.example.taskmanagement.dto;

import com.example.taskmanagement.model.TaskStatus;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TaskResponseDTOTest {

    @Test
    void shouldCreateEmptyDTO_whenDefaultConstructorIsUsed() {

        TaskResponseDTO dto = new TaskResponseDTO();

        assertNull(dto.getId());
        assertNull(dto.getTitle());
        assertNull(dto.getDescription());
        assertNull(dto.getStatus());
        assertNull(dto.getUserId());
        assertNull(dto.getDueDate());
        assertNull(dto.getCreatedAt());
        assertNull(dto.getUpdatedAt());
    }

    @Test
    void shouldSetAndGetAllFields_whenValuesAreProvided() {

        TaskResponseDTO dto = new TaskResponseDTO();

        LocalDate dueDate = LocalDate.of(2026, 12, 31);

        LocalDateTime createdAt =
                LocalDateTime.of(2026, 12, 10, 10, 0);

        LocalDateTime updatedAt =
                LocalDateTime.of(2026, 12, 11, 10, 0);

        dto.setId(1L);
        dto.setTitle("Learn Spring Boot");
        dto.setDescription("Practice REST APIs");
        dto.setStatus(TaskStatus.TODO);
        dto.setUserId(10L);
        dto.setDueDate(dueDate);
        dto.setCreatedAt(createdAt);
        dto.setUpdatedAt(updatedAt);

        assertEquals(1L, dto.getId());
        assertEquals("Learn Spring Boot", dto.getTitle());
        assertEquals("Practice REST APIs", dto.getDescription());
        assertEquals(TaskStatus.TODO, dto.getStatus());
        assertEquals(10L, dto.getUserId());
        assertEquals(dueDate, dto.getDueDate());
        assertEquals(createdAt, dto.getCreatedAt());
        assertEquals(updatedAt, dto.getUpdatedAt());
    }

    @Test
    void shouldCreateDTO_whenAllArgumentsConstructorIsUsed() {

        LocalDate dueDate = LocalDate.of(2026, 12, 31);

        LocalDateTime createdAt =
                LocalDateTime.of(2026, 12, 10, 10, 0);

        LocalDateTime updatedAt =
                LocalDateTime.of(2026, 12, 11, 10, 0);

        TaskResponseDTO dto = new TaskResponseDTO(
                1L,
                "Learn Spring Boot",
                "Practice REST APIs",
                TaskStatus.TODO,
                10L,
                dueDate,
                createdAt,
                updatedAt
        );

        assertEquals(1L, dto.getId());
        assertEquals("Learn Spring Boot", dto.getTitle());
        assertEquals("Practice REST APIs", dto.getDescription());
        assertEquals(TaskStatus.TODO, dto.getStatus());
        assertEquals(10L, dto.getUserId());
        assertEquals(dueDate, dto.getDueDate());
        assertEquals(createdAt, dto.getCreatedAt());
        assertEquals(updatedAt, dto.getUpdatedAt());
    }
}
