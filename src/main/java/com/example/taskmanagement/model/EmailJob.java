package com.example.taskmanagement.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "email_jobs", indexes = @Index(name = "idx_email_jobs_due", columnList = "status, next_attempt_at"))
public class EmailJob {
    public enum Status { PENDING, DONE, DEAD }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "task_id", nullable = false) private Task task;
    @Column(nullable = false) private String recipient;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 16) private Status status = Status.PENDING;
    @Column(nullable = false) private int attempts;
    @Column(name = "next_attempt_at", nullable = false) private LocalDateTime nextAttemptAt;
    protected EmailJob() { }
    public EmailJob(Task task, String recipient, LocalDateTime now) { this.task=task;this.recipient=recipient;this.nextAttemptAt=now; }
    public Long getId(){return id;} public Task getTask(){return task;} public String getRecipient(){return recipient;}
    public Status getStatus(){return status;} public int getAttempts(){return attempts;} public LocalDateTime getNextAttemptAt(){return nextAttemptAt;}
    public void setStatus(Status status){this.status=status;} public void setAttempts(int attempts){this.attempts=attempts;} public void setNextAttemptAt(LocalDateTime at){this.nextAttemptAt=at;}
}
