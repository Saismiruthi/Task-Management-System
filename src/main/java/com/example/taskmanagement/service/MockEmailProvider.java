
package com.example.taskmanagement.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class MockEmailProvider {

    private static final Logger LOG =
            LoggerFactory.getLogger(MockEmailProvider.class);

    private final Set<String> sent = ConcurrentHashMap.newKeySet();

    @Value("${mock.failure-rate:0.0}")
    private double failureRate;

    @Value("${mock.delay-ms:0}")
    private long delayMs;

    public synchronized void send(String key, String recipient, String subject) {

        if (sent.contains(key)) {
            return;
        }

        // Simulate email sending delay without Thread.sleep()
        if (delayMs > 0) {
            LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(delayMs));

            if (Thread.currentThread().isInterrupted()) {
                throw new IllegalStateException("Email send interrupted");
            }
        }

        // Simulate random email provider failure
        if (ThreadLocalRandom.current().nextDouble() < failureRate) {
            throw new IllegalStateException("Mock email provider failed");
        }

        sent.add(key);

        // Sanitize untrusted values before logging
        LOG.info(
                "Mock email sent: recipient={}, subject={}, Idempotency-Key={}",
                sanitizeForLog(recipient),
                sanitizeForLog(subject),
                sanitizeForLog(key)
        );
    }

    private String sanitizeForLog(String value) {
        if (value == null) {
            return "null";
        }

        return value
                .replace('\r', ' ')
                .replace('\n', ' ');
    }

    public boolean hasSent(String key) {
        return sent.contains(key);
    }
}
