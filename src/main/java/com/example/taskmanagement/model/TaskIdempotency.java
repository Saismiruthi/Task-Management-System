package com.example.taskmanagement.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "task_idempotency", uniqueConstraints = @UniqueConstraint(name = "uk_task_idempotency_key", columnNames = "idempotency_key"))
public class TaskIdempotency {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "idempotency_key", nullable = false, unique = true, length = 36)
    private String key;
    @Column(nullable = false, length = 64)
    private String requestHash;
    @OneToOne(optional = false)
    @JoinColumn(name = "task_id", nullable = false, unique = true)
    private Task task;
    @Column(nullable = false)
    private LocalDateTime expiresAt;

    protected TaskIdempotency() { }
    public TaskIdempotency(String key, String requestHash, Task task, LocalDateTime expiresAt) {
        this.key = key; this.requestHash = requestHash; this.task = task; this.expiresAt = expiresAt;
    }
    public Long getId() { return id; }
    public String getKey() { return key; }
    public String getRequestHash() { return requestHash; }
    public Task getTask() { return task; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
}
