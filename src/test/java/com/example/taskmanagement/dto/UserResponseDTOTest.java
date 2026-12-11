
package com.example.taskmanagement.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class UserResponseDTOTest {

    @Test
    void shouldCreateEmptyDTO_whenDefaultConstructorIsUsed() {

        UserResponseDTO dto = new UserResponseDTO();

        assertNull(dto.getId());
        assertNull(dto.getName());
        assertNull(dto.getEmail());
        assertNull(dto.getCreatedAt());
        assertNull(dto.getUpdatedAt());
    }

    @Test
    void shouldSetAndGetAllFields_whenValuesAreProvided() {

        UserResponseDTO dto = new UserResponseDTO();

        LocalDateTime createdAt =
                LocalDateTime.of(2026, 12, 10, 10, 0);

        LocalDateTime updatedAt =
                LocalDateTime.of(2026, 12, 11, 10, 0);

        dto.setId(1L);
        dto.setName("Sais");
        dto.setEmail("sais@example.com");
        dto.setCreatedAt(createdAt);
        dto.setUpdatedAt(updatedAt);

        assertEquals(1L, dto.getId());
        assertEquals("Sais", dto.getName());
        assertEquals("sais@example.com", dto.getEmail());
        assertEquals(createdAt, dto.getCreatedAt());
        assertEquals(updatedAt, dto.getUpdatedAt());
    }

    @Test
    void shouldCreateDTO_whenAllArgumentsConstructorIsUsed() {

        LocalDateTime createdAt =
                LocalDateTime.of(2026, 12, 10, 10, 0);

        LocalDateTime updatedAt =
                LocalDateTime.of(2026, 12, 11, 10, 0);

        UserResponseDTO dto = new UserResponseDTO(
                1L,
                "Sais",
                "sais@example.com",
                createdAt,
                updatedAt
        );

        assertEquals(1L, dto.getId());
        assertEquals("Sais", dto.getName());
        assertEquals("sais@example.com", dto.getEmail());
        assertEquals(createdAt, dto.getCreatedAt());
        assertEquals(updatedAt, dto.getUpdatedAt());
    }
}
