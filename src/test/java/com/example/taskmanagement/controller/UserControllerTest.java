
package com.example.taskmanagement.controller;

import com.example.taskmanagement.dto.UserRequestDTO;
import com.example.taskmanagement.dto.UserUpdateRequestDTO;
import com.example.taskmanagement.dto.UserResponseDTO;
import com.example.taskmanagement.exception.DuplicateEmailException;
import com.example.taskmanagement.exception.ResourceNotFoundException;
import com.example.taskmanagement.exception.UserHasTasksException;
import com.example.taskmanagement.service.UserService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    private UserResponseDTO createSampleUser() {
        return new UserResponseDTO(
                1L,
                "Sais",
                "sais@example.com",
                LocalDateTime.of(2026, 12, 10, 10, 0),
                LocalDateTime.of(2026, 12, 10, 10, 0)
        );
    }

    // Registration JSON: includes password
    private String validUserJson() {
        return """
                {
                    "name": "Sais",
                    "email": "sais@example.com",
                    "password": "Sais@12345"
                }
                """;
    }

    // Update JSON: no password
    private String validUpdateUserJson() {
        return """
                {
                    "name": "Sais",
                    "email": "sais@example.com"
                }
                """;
    }

    // 1. CREATE USER
    @Test
    void shouldCreateUser_whenValidRequestIsProvided() throws Exception {
        UserResponseDTO user = createSampleUser();

        when(userService.createUser(any(UserRequestDTO.class)))
                .thenReturn(user);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUserJson()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Sais"))
                .andExpect(jsonPath("$.email").value("sais@example.com"));

        verify(userService).createUser(any(UserRequestDTO.class));
    }

    // 2. GET ALL USERS
    @Test
    void shouldReturnAllUsers_whenGetAllUsersIsCalled() throws Exception {
        UserResponseDTO user = createSampleUser();

        when(userService.getAllUsers()).thenReturn(List.of(user));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Sais"))
                .andExpect(jsonPath("$[0].email").value("sais@example.com"));

        verify(userService).getAllUsers();
    }

    // 3. GET USER BY ID
    @Test
    void shouldReturnUser_whenUserIdExists() throws Exception {
        UserResponseDTO user = createSampleUser();

        when(userService.getUserById(1L)).thenReturn(user);

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Sais"))
                .andExpect(jsonPath("$.email").value("sais@example.com"));

        verify(userService).getUserById(1L);
    }

    // 4. UPDATE USER
    @Test
    void shouldUpdateUser_whenValidRequestIsProvided() throws Exception {
        UserResponseDTO user = createSampleUser();

        when(userService.updateUser(
                eq(1L), any(UserUpdateRequestDTO.class)))
                .thenReturn(user);

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUpdateUserJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Sais"))
                .andExpect(jsonPath("$.email").value("sais@example.com"));

        verify(userService).updateUser(
                eq(1L), any(UserUpdateRequestDTO.class));
    }

    // 5. DELETE USER
    @Test
    void shouldDeleteUser_whenUserIdExists() throws Exception {
        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(userService).deleteUser(1L);
    }

    // 6. VALIDATION - BLANK NAME
    @Test
    void shouldReturnBadRequest_whenUserNameIsBlank() throws Exception {
        String invalidJson = """
                {
                    "name": "",
                    "email": "sais@example.com",
                    "password": "Sais@12345"
                }
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verify(userService, never()).createUser(any(UserRequestDTO.class));
    }

    // 7. VALIDATION - INVALID EMAIL
    @Test
    void shouldReturnBadRequest_whenEmailIsInvalid() throws Exception {
        String invalidJson = """
                {
                    "name": "Sais",
                    "email": "invalid-email",
                    "password": "Sais@12345"
                }
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verify(userService, never()).createUser(any(UserRequestDTO.class));
    }

    // 8. RESOURCE NOT FOUND
    @Test
    void shouldReturnNotFound_whenUserDoesNotExist() throws Exception {
        when(userService.getUserById(99L))
                .thenThrow(new ResourceNotFoundException(
                        "User not found with ID: 99"
                ));

        mockMvc.perform(get("/api/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not found"))
                .andExpect(jsonPath("$.message")
                        .value("User not found with ID: 99"));

        verify(userService).getUserById(99L);
    }

    // 9. DUPLICATE EMAIL
    @Test
    void shouldReturnConflict_whenEmailAlreadyExists() throws Exception {
        when(userService.createUser(any(UserRequestDTO.class)))
                .thenThrow(new DuplicateEmailException(
                        "Email already exists"
                ));

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUserJson()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message")
                        .value("Email already exists"));

        verify(userService).createUser(any(UserRequestDTO.class));
    }

    // 10. USER HAS ASSIGNED TASKS
    @Test
    void shouldReturnConflict_whenUserHasAssignedTasks() throws Exception {
        doThrow(new UserHasTasksException(
                "Cannot delete user with ID: 1 because tasks are assigned to this user"
        )).when(userService).deleteUser(1L);

        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message")
                        .value("Cannot delete user with ID: 1 because tasks are assigned to this user"));

        verify(userService).deleteUser(1L);
    }
}
