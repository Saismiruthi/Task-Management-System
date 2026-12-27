
package com.example.taskmanagement.service;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class MockEmailProviderTest {

    @Test
    void sendsOncePerIdempotencyKey() {
        MockEmailProvider provider = new MockEmailProvider();

        provider.send("k1", "a@b.test", "subject");
        provider.send("k1", "a@b.test", "subject");

        assertTrue(provider.hasSent("k1"));
        assertFalse(provider.hasSent("unknown"));
    }

    @Test
    void failsAtConfiguredFailureRate() {
        MockEmailProvider provider = new MockEmailProvider();
        ReflectionTestUtils.setField(provider, "failureRate", 1.0);

        assertThrows(
                IllegalStateException.class,
                () -> provider.send("k2", "a@b.test", "subject")
        );

        assertFalse(provider.hasSent("k2"));
    }

    @Test
    void handlesInterruptedDelayAndRestoresInterruptFlag() {
        MockEmailProvider provider = new MockEmailProvider();
        ReflectionTestUtils.setField(provider, "delayMs", 100L);

        Thread.currentThread().interrupt();

        try {
            assertThrows(
                    IllegalStateException.class,
                    () -> provider.send("k3", "a@b.test", "subject")
            );

            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }

    @Test
    void sendsSuccessfullyAfterConfiguredDelay() {
        MockEmailProvider provider = new MockEmailProvider();
        ReflectionTestUtils.setField(provider, "delayMs", 1L);

        assertDoesNotThrow(
                () -> provider.send("k4", "a@b.test", "subject")
        );

        assertTrue(provider.hasSent("k4"));
    }

    @Test
    void handlesNullRecipientAndSubject() {
        MockEmailProvider provider = new MockEmailProvider();

        assertDoesNotThrow(
                () -> provider.send("k5", null, null)
        );

        assertTrue(provider.hasSent("k5"));
    }
}
