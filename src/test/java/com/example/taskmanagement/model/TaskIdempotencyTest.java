package com.example.taskmanagement.model;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class TaskIdempotencyTest {
    @Test void retainsRequestKeyHashTaskAndExpiration() {
        Task task=new Task();LocalDateTime expiry=LocalDateTime.now().plusHours(24);
        TaskIdempotency record=new TaskIdempotency("key","hash",task,expiry);
        ReflectionTestUtils.setField(record,"id",5L);
        assertEquals(5L,record.getId());assertEquals("key",record.getKey());assertEquals("hash",record.getRequestHash());
        assertSame(task,record.getTask());assertEquals(expiry,record.getExpiresAt());
    }
}
