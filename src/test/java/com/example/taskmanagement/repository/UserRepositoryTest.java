
package com.example.taskmanagement.repository;

import com.example.taskmanagement.model.User;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    // 1. Check email ignoring uppercase/lowercase differences
    @Test
    void shouldReturnTrue_whenEmailExistsIgnoringCase() {

        User user = new User();
        user.setName("Sais");
        user.setEmail("sais@example.com");

        userRepository.saveAndFlush(user);

        boolean result =
                userRepository.existsByEmailIgnoreCase("SAIS@EXAMPLE.COM");

        assertTrue(result);
    }

    // 2. Check email that does not exist
    @Test
    void shouldReturnFalse_whenEmailDoesNotExist() {

        boolean result =
                userRepository.existsByEmailIgnoreCase("unknown@example.com");

        assertFalse(result);
    }


    @Test
    void shouldUpdateUpdatedAt_whenUserIsModified() {

        // Create and save a user
        User user = new User();
        user.setName("Sais");
        user.setEmail("sais@example.com");

        User savedUser = userRepository.saveAndFlush(user);

        // Set an old timestamp deliberately
        LocalDateTime oldTimestamp =
                LocalDateTime.of(2000, 1, 1, 0, 0);

        savedUser.setUpdatedAt(oldTimestamp);

        // Modify the user
        savedUser.setName("Updated Sais");

        // Save the modified user
        User updatedUser =
                userRepository.saveAndFlush(savedUser);

        // Verify the changes
        assertEquals("Updated Sais", updatedUser.getName());

        assertNotNull(updatedUser.getUpdatedAt());

        assertTrue(
                updatedUser.getUpdatedAt().isAfter(oldTimestamp),
                "Updated timestamp should be refreshed by @PreUpdate"
        );
    }

}
