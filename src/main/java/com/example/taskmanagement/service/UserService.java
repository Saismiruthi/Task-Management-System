
package com.example.taskmanagement.service;

import com.example.taskmanagement.dto.UserRequestDTO;
import com.example.taskmanagement.dto.UserUpdateRequestDTO;
import com.example.taskmanagement.dto.UserResponseDTO;
import com.example.taskmanagement.exception.DuplicateEmailException;
import com.example.taskmanagement.exception.ResourceNotFoundException;
import com.example.taskmanagement.exception.UserHasTasksException;
import com.example.taskmanagement.mapper.UserMapper;
import com.example.taskmanagement.model.User;
import com.example.taskmanagement.repository.TaskRepository;
import com.example.taskmanagement.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            TaskRepository taskRepository,
            UserMapper userMapper,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    // CREATE USER
    @Transactional
    public UserResponseDTO createUser(UserRequestDTO userDTO) {

        if (userRepository.existsByEmailIgnoreCase(userDTO.getEmail())) {
            throw new DuplicateEmailException("Email already exists");
        }

        User user = new User();
        user.setName(userDTO.getName());
        user.setEmail(userDTO.getEmail());

        // Hash password before saving
        user.setPassword(
                passwordEncoder.encode(userDTO.getPassword())
        );

        User savedUser = userRepository.save(user);

        return userMapper.toResponseDTO(savedUser);
    }

    // GET ALL USERS
    @Transactional(readOnly = true)
    public List<UserResponseDTO> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(userMapper::toResponseDTO)
                .toList();
    }

    // GET USER BY ID
    @Transactional(readOnly = true)
    public UserResponseDTO getUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id
                        )
                );

        return userMapper.toResponseDTO(user);
    }

    // UPDATE USER
    @Transactional
    public UserResponseDTO updateUser(
            Long id,
            UserUpdateRequestDTO userDTO) {

        User existingUser = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id
                        )
                );

        if (!existingUser.getEmail().equalsIgnoreCase(userDTO.getEmail())
                && userRepository.existsByEmailIgnoreCase(userDTO.getEmail())) {

            throw new DuplicateEmailException("Email already exists");
        }

        existingUser.setName(userDTO.getName());
        existingUser.setEmail(userDTO.getEmail());

        User savedUser = userRepository.save(existingUser);

        return userMapper.toResponseDTO(savedUser);
    }

    // DELETE USER
    @Transactional
    public void deleteUser(Long id) {

        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "User not found with ID: " + id
            );
        }

        if (taskRepository.existsByUser_Id(id)) {
            throw new UserHasTasksException(
                    "Cannot delete user with ID: " + id
                            + " because tasks are assigned to this user"
            );
        }

        userRepository.deleteById(id);
    }
}
