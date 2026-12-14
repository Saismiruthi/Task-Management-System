
package com.example.taskmanagement.service;

import com.example.taskmanagement.dto.UserRequestDTO;
import com.example.taskmanagement.dto.UserResponseDTO;
import com.example.taskmanagement.exception.DuplicateEmailException;
import com.example.taskmanagement.exception.ResourceNotFoundException;
import com.example.taskmanagement.exception.UserHasTasksException;
import com.example.taskmanagement.mapper.UserMapper;
import com.example.taskmanagement.model.User;
import com.example.taskmanagement.repository.TaskRepository;
import com.example.taskmanagement.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private TaskRepository taskRepository;

    @Spy
    private UserMapper userMapper = new UserMapper();

    @InjectMocks
    private UserService userService;

    // ---------------- TEST DATA ----------------

    private User createUser() {
        return createUser(10L, "Sais", "sais@example.com");
    }

    private User createUser(Long id, String name, String email) {
        LocalDateTime time = LocalDateTime.of(2026, 12, 1, 10, 0);

        return new User(
                id,
                name,
                email,
                time,
                time
        );
    }

    private UserRequestDTO createUserRequest() {
        UserRequestDTO dto = new UserRequestDTO();

        dto.setName("Sais");
        dto.setEmail("sais@example.com");

        return dto;
    }

    // ---------------- CREATE USER ----------------

    @Test
    void shouldCreateUser_whenEmailIsUnique() {

        UserRequestDTO request = createUserRequest();

        when(userRepository.existsByEmailIgnoreCase("sais@example.com"))
                .thenReturn(false);

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User user = invocation.getArgument(0);
                    user.setId(10L);
                    return user;
                });

        UserResponseDTO result = userService.createUser(request);

        assertNotNull(result);
        assertEquals(10L, result.getId());
        assertEquals("Sais", result.getName());
        assertEquals("sais@example.com", result.getEmail());

        verify(userRepository).existsByEmailIgnoreCase("sais@example.com");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldThrowDuplicateEmailException_whenCreatingUserWithExistingEmail() {

        UserRequestDTO request = createUserRequest();

        when(userRepository.existsByEmailIgnoreCase("sais@example.com"))
                .thenReturn(true);

        DuplicateEmailException exception = assertThrows(
                DuplicateEmailException.class,
                () -> userService.createUser(request)
        );

        assertEquals("Email already exists", exception.getMessage());

        verify(userRepository, never()).save(any(User.class));
    }

    // ---------------- GET ALL USERS ----------------

    @Test
    void shouldReturnAllUsers_whenUsersExist() {

        List<User> users = List.of(
                createUser(10L, "Sais", "sais@example.com"),
                createUser(11L, "Arun", "arun@example.com")
        );

        when(userRepository.findAll()).thenReturn(users);

        List<UserResponseDTO> result = userService.getAllUsers();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Sais", result.get(0).getName());
        assertEquals("Arun", result.get(1).getName());

        verify(userRepository).findAll();
    }

    @Test
    void shouldReturnEmptyList_whenNoUsersExist() {

        when(userRepository.findAll()).thenReturn(List.of());

        List<UserResponseDTO> result = userService.getAllUsers();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(userRepository).findAll();
    }

    // ---------------- GET USER BY ID ----------------

    @Test
    void shouldReturnUser_whenUserExists() {

        User user = createUser();

        when(userRepository.findById(10L))
                .thenReturn(Optional.of(user));

        UserResponseDTO result = userService.getUserById(10L);

        assertNotNull(result);
        assertEquals(10L, result.getId());
        assertEquals("Sais", result.getName());
        assertEquals("sais@example.com", result.getEmail());

        verify(userRepository).findById(10L);
    }

    @Test
    void shouldThrowResourceNotFoundException_whenUserDoesNotExist() {

        when(userRepository.findById(10L))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> userService.getUserById(10L)
        );

        assertEquals(
                "User not found with ID: 10",
                exception.getMessage()
        );

        verify(userRepository).findById(10L);
    }

    // ---------------- UPDATE USER ----------------

    @Test
    void shouldUpdateUser_whenEmailRemainsUnchanged() {

        User existingUser = createUser();
        UserRequestDTO request = createUserRequest();
        request.setName("Sais Updated");

        when(userRepository.findById(10L))
                .thenReturn(Optional.of(existingUser));

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponseDTO result = userService.updateUser(10L, request);

        assertEquals("Sais Updated", result.getName());
        assertEquals("sais@example.com", result.getEmail());

        // Same email: duplicate check should not execute.
        verify(userRepository, never())
                .existsByEmailIgnoreCase(anyString());

        verify(userRepository).save(existingUser);
    }

    @Test
    void shouldUpdateUser_whenNewEmailIsUnique() {

        User existingUser = createUser();
        UserRequestDTO request = createUserRequest();

        request.setName("Sais Updated");
        request.setEmail("new@example.com");

        when(userRepository.findById(10L))
                .thenReturn(Optional.of(existingUser));

        when(userRepository.existsByEmailIgnoreCase("new@example.com"))
                .thenReturn(false);

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponseDTO result = userService.updateUser(10L, request);

        assertEquals("Sais Updated", result.getName());
        assertEquals("new@example.com", result.getEmail());

        verify(userRepository)
                .existsByEmailIgnoreCase("new@example.com");

        verify(userRepository).save(existingUser);
    }

    @Test
    void shouldThrowDuplicateEmailException_whenUpdatingWithExistingEmail() {

        User existingUser = createUser();
        UserRequestDTO request = createUserRequest();

        request.setEmail("another@example.com");

        when(userRepository.findById(10L))
                .thenReturn(Optional.of(existingUser));

        when(userRepository.existsByEmailIgnoreCase("another@example.com"))
                .thenReturn(true);

        DuplicateEmailException exception = assertThrows(
                DuplicateEmailException.class,
                () -> userService.updateUser(10L, request)
        );

        assertEquals("Email already exists", exception.getMessage());

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldThrowResourceNotFoundException_whenUpdatingMissingUser() {

        UserRequestDTO request = createUserRequest();

        when(userRepository.findById(10L))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> userService.updateUser(10L, request)
        );

        assertEquals(
                "User not found with ID: 10",
                exception.getMessage()
        );

        verify(userRepository, never()).save(any(User.class));

        verify(userRepository, never())
                .existsByEmailIgnoreCase(anyString());
    }

    // ---------------- DELETE USER ----------------

    @Test
    void shouldDeleteUser_whenUserExistsAndHasNoTasks() {

        when(userRepository.existsById(10L)).thenReturn(true);

        when(taskRepository.existsByUser_Id(10L))
                .thenReturn(false);

        assertDoesNotThrow(() -> userService.deleteUser(10L));

        verify(userRepository).existsById(10L);
        verify(taskRepository).existsByUser_Id(10L);
        verify(userRepository).deleteById(10L);
    }

    @Test
    void shouldThrowResourceNotFoundException_whenDeletingMissingUser() {

        when(userRepository.existsById(10L))
                .thenReturn(false);

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> userService.deleteUser(10L)
        );

        assertEquals(
                "User not found with ID: 10",
                exception.getMessage()
        );

        verify(taskRepository, never()).existsByUser_Id(any());
        verify(userRepository, never()).deleteById(any());
    }

    @Test
    void shouldThrowUserHasTasksException_whenDeletingUserWithAssignedTasks() {

        when(userRepository.existsById(10L))
                .thenReturn(true);

        when(taskRepository.existsByUser_Id(10L))
                .thenReturn(true);

        UserHasTasksException exception = assertThrows(
                UserHasTasksException.class,
                () -> userService.deleteUser(10L)
        );

        assertEquals(
                "Cannot delete user with ID: 10 because tasks are assigned to this user",
                exception.getMessage()
        );

        verify(userRepository, never()).deleteById(any());
    }
}
