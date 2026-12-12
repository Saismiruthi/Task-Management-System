
package com.example.taskmanagement.service;

import com.example.taskmanagement.dto.UserRequestDTO;
import com.example.taskmanagement.dto.UserResponseDTO;
import com.example.taskmanagement.exception.ResourceNotFoundException;
import com.example.taskmanagement.exception.UserHasTasksException;
import com.example.taskmanagement.exception.DuplicateEmailException;
import com.example.taskmanagement.model.User;
import com.example.taskmanagement.repository.TaskRepository;
import com.example.taskmanagement.repository.UserRepository;
import com.example.taskmanagement.mapper.UserMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository,
                       TaskRepository taskRepository,
                       UserMapper userMapper) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.userMapper = userMapper;
    }



    public UserResponseDTO createUser(UserRequestDTO userDTO) {

        if (userRepository.existsByEmailIgnoreCase(userDTO.getEmail())) {
            throw new DuplicateEmailException("Email already exists");
        }
        User user = new User();
        user.setName(userDTO.getName());
        user.setEmail(userDTO.getEmail());


        User savedUser = userRepository.save(user);

        return userMapper.toResponseDTO(savedUser);
    }

    public List<UserResponseDTO> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(userMapper::toResponseDTO)
                .toList();
    }

    public UserResponseDTO getUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id
                        )
                );

        return userMapper.toResponseDTO(user);
    }

    public UserResponseDTO updateUser(Long id, UserRequestDTO userDTO) {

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
