
package com.example.taskmanagement.repository;

import com.example.taskmanagement.model.Task;
import com.example.taskmanagement.model.TaskStatus;
import com.example.taskmanagement.model.User;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    // Save a user before creating tasks
    private User createUser(String email) {

        User user = new User();
        user.setName("Test User");
        user.setEmail(email);

        return userRepository.saveAndFlush(user);
    }

    // Create and save a task associated with a user
    private Task createTask(User user, String title, TaskStatus status) {

        Task task = new Task();

        task.setTitle(title);
        task.setDescription("Test description");
        task.setStatus(status);
        task.setUser(user);
        task.setDueDate(LocalDate.of(2026, 12, 31));

        return taskRepository.saveAndFlush(task);
    }

    // 1. Find tasks belonging to a user
    @Test
    void shouldFindTasksByUserId_whenTasksBelongToUser() {

        User user = createUser("user1@example.com");
        User anotherUser = createUser("user2@example.com");

        createTask(user, "User 1 Task", TaskStatus.TODO);
        createTask(anotherUser, "User 2 Task", TaskStatus.IN_PROGRESS);

        List<Task> result =
                taskRepository.findByUser_Id(user.getId());

        assertEquals(1, result.size());
        assertEquals("User 1 Task", result.get(0).getTitle());
        assertEquals(user.getId(), result.get(0).getUser().getId());
    }

    // 2. Return empty list when user has no tasks
    @Test
    void shouldReturnEmptyList_whenUserHasNoTasks() {

        User user = createUser("user@example.com");

        List<Task> result =
                taskRepository.findByUser_Id(user.getId());

        assertTrue(result.isEmpty());
    }

    // 3. Find tasks by status
    @Test
    void shouldFindTasksByStatus_whenStatusMatches() {

        User user = createUser("user@example.com");

        createTask(user, "Pending Task", TaskStatus.TODO);
        createTask(user, "Ongoing Task", TaskStatus.IN_PROGRESS);

        List<Task> result =
                taskRepository.findByStatus(TaskStatus.TODO);

        assertEquals(1, result.size());
        assertEquals("Pending Task", result.get(0).getTitle());
        assertEquals(TaskStatus.TODO, result.get(0).getStatus());
    }

    // 4. Return empty list when no task matches status
    @Test
    void shouldReturnEmptyList_whenNoTasksMatchStatus() {

        User user = createUser("user@example.com");

        createTask(user, "Pending Task", TaskStatus.TODO);

        List<Task> result =
                taskRepository.findByStatus(TaskStatus.COMPLETED);

        assertTrue(result.isEmpty());
    }

    // 5. Check whether user has assigned tasks
    @Test
    void shouldReturnTrue_whenUserHasAssignedTasks() {

        User user = createUser("user@example.com");

        createTask(user, "My Task", TaskStatus.TODO);

        boolean result =
                taskRepository.existsByUser_Id(user.getId());

        assertTrue(result);
    }

    // 6. Check whether user has no assigned tasks
    @Test
    void shouldReturnFalse_whenUserHasNoAssignedTasks() {

        User user = createUser("user@example.com");

        boolean result =
                taskRepository.existsByUser_Id(user.getId());

        assertFalse(result);
    }


    // ---------------- NATIVE SQL QUERY TESTS ----------------

    @Test
    void shouldReturnAllTasks_whenNativeSearchFiltersAreNull() {

        User user1 = createUser("native1@example.com");
        User user2 = createUser("native2@example.com");

        createTask(user1, "Task One", TaskStatus.TODO);
        createTask(user2, "Task Two", TaskStatus.IN_PROGRESS);

        List<Task> result =
                taskRepository.searchTasksNative(null, null);

        assertEquals(2, result.size());
    }

    @Test
    void shouldFilterByStatus_whenUserIdIsNull() {

        User user = createUser("native3@example.com");

        createTask(user, "TODO Task", TaskStatus.TODO);
        createTask(user, "Progress Task", TaskStatus.IN_PROGRESS);

        List<Task> result =
                taskRepository.searchTasksNative("TODO", null);

        assertEquals(1, result.size());
        assertEquals("TODO Task", result.get(0).getTitle());
    }

    @Test
    void shouldFilterByUserId_whenStatusIsNull() {

        User user1 = createUser("native4@example.com");
        User user2 = createUser("native5@example.com");

        createTask(user1, "User One Task", TaskStatus.TODO);
        createTask(user2, "User Two Task", TaskStatus.TODO);

        List<Task> result =
                taskRepository.searchTasksNative(null, user1.getId());

        assertEquals(1, result.size());
        assertEquals("User One Task", result.get(0).getTitle());
    }

    @Test
    void shouldFilterByStatusAndUserId_whenBothAreProvided() {

        User user1 = createUser("native6@example.com");
        User user2 = createUser("native7@example.com");

        createTask(user1, "Matching Task", TaskStatus.TODO);
        createTask(user1, "Different Status", TaskStatus.IN_PROGRESS);
        createTask(user2, "Different User", TaskStatus.TODO);

        List<Task> result =
                taskRepository.searchTasksNative("TODO", user1.getId());

        assertEquals(1, result.size());
        assertEquals("Matching Task", result.get(0).getTitle());
    }

}
