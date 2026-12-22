package com.example.taskmanagement.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class MockEmailProvider {
    private static final Logger LOG = LoggerFactory.getLogger(MockEmailProvider.class);
    private final Set<String> sent = ConcurrentHashMap.newKeySet();
    @Value("${mock.failure-rate:0.0}") private double failureRate;
    @Value("${mock.delay-ms:0}") private long delayMs;
    public synchronized void send(String key, String recipient, String subject) {
        if (sent.contains(key)) return;
        try { if (delayMs > 0) Thread.sleep(delayMs); }
        catch (InterruptedException exception) { Thread.currentThread().interrupt(); throw new IllegalStateException("Email send interrupted", exception); }
        if (ThreadLocalRandom.current().nextDouble() < failureRate) throw new IllegalStateException("Mock email provider failed");
        sent.add(key);
        LOG.info("Mock email sent: recipient={}, subject={}, Idempotency-Key={}", recipient, subject, key);
    }
    public boolean hasSent(String key) { return sent.contains(key); }
}
