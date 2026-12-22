package com.example.taskmanagement.service;

import com.example.taskmanagement.dto.TaskPageResponseDTO;
import com.example.taskmanagement.dto.TaskRequestDTO;
import com.example.taskmanagement.exception.IdempotencyConflictException;
import com.example.taskmanagement.mapper.TaskMapper;
import com.example.taskmanagement.model.Task;
import com.example.taskmanagement.model.TaskIdempotency;
import com.example.taskmanagement.model.TaskStatus;
import com.example.taskmanagement.model.User;
import com.example.taskmanagement.repository.EmailJobRepository;
import com.example.taskmanagement.repository.TaskIdempotencyRepository;
import com.example.taskmanagement.repository.TaskRepository;
import com.example.taskmanagement.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class TaskServicePaginationTest {

    private final TaskRepository tasks = mock(TaskRepository.class);

    private final TaskService service = new TaskService(
            tasks,
            mock(UserRepository.class),
            new TaskMapper(),
            mock(TaskStatusPolicy.class),
            mock(TaskIdempotencyRepository.class),
            mock(EmailJobRepository.class)
    );

    private Task item(long id) {
        Task task = new Task();
        task.setId(id);
        task.setTitle("task");
        task.setStatus(TaskStatus.TODO);

        User user = new User();
        user.setId(1L);
        task.setUser(user);

        return task;
    }

    @Test
    void appliesDefaultAndBuildsNextCursorWhenMoreRowsExist() {

        List<Task> found = new ArrayList<>();

        for (long id = 21; id > 0; id--) {
            found.add(item(id));
        }

        when(tasks.findCursorPage(
                eq(1L),
                isNull(),
                isNull(),
                any(Pageable.class)
        )).thenReturn(found);

        TaskPageResponseDTO page =
                service.getTaskPage(null, null, null, 1L);

        assertEquals(20, page.items().size());
        assertEquals("2", page.nextCursor());

        verify(tasks).findCursorPage(
                eq(1L), isNull(), isNull(), any(Pageable.class)
        );
    }

    @Test
    void capsMaximumAndCarriesStatusAndCursor() {

        List<Task> found = new ArrayList<>();

        for (long id = 101; id >= 1; id--) {
            found.add(item(id));
        }

        when(tasks.findCursorPage(
                eq(1L),
                eq("TODO"),
                eq(50L),
                any(Pageable.class)
        )).thenReturn(found);

        TaskPageResponseDTO page =
                service.getTaskPage(500, "50", TaskStatus.TODO, 1L);

        assertEquals(100, page.items().size());
        assertEquals("2", page.nextCursor());

        verify(tasks).findCursorPage(
                eq(1L), eq("TODO"), eq(50L), any(Pageable.class)
        );
    }

    @Test
    void clampsSmallLimitAndRejectsMalformedOrNonpositiveCursor() {

        when(tasks.findCursorPage(
                eq(1L),
                isNull(),
                isNull(),
                any(Pageable.class)
        )).thenReturn(List.of(item(1)));

        assertEquals(
                1,
                service.getTaskPage(0, " ", null, 1L).items().size()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.getTaskPage(1, "abc", null, 1L)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.getTaskPage(1, "0", null, 1L)
        );
    }

    @Test
    void resolvesPriorIdempotentResponseAndRejectsMissingOrMismatchedRecords() {

        TaskIdempotencyRepository idem =
                mock(TaskIdempotencyRepository.class);

        TaskService local = new TaskService(
                tasks,
                mock(UserRepository.class),
                new TaskMapper(),
                mock(TaskStatusPolicy.class),
                idem,
                mock(EmailJobRepository.class)
        );

        TaskRequestDTO body = new TaskRequestDTO();

        body.setTitle("task");
        body.setDescription("desc");
        body.setStatus(TaskStatus.TODO);
        body.setUserId(1L);
        body.setDueDate(LocalDate.of(2026, 12, 31));

        Task task = item(1);
        task.setDescription("desc");
        task.setDueDate(body.getDueDate());

        String correctHash =
                "594c685c2aaf4ac2bf70375a9771470a258d24c28ee32d9ac1588c3182d2288e";

        when(idem.findByKey("key"))
                .thenReturn(Optional.of(
                        new TaskIdempotency(
                                "key",
                                correctHash,
                                task,
                                LocalDateTime.now().plusHours(24)
                        )
                ));

        assertEquals(
                1L,
                local.resolveIdempotentResult("key", body, 1L).getId()
        );

        body.setTitle("other");

        assertThrows(
                IdempotencyConflictException.class,
                () -> local.resolveIdempotentResult("key", body, 1L)
        );

        when(idem.findByKey("missing"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalStateException.class,
                () -> local.resolveIdempotentResult("missing", body, 1L)
        );
    }
}
