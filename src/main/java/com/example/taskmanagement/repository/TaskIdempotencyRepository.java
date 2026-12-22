package com.example.taskmanagement.repository;

import com.example.taskmanagement.model.TaskIdempotency;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.Optional;

public interface TaskIdempotencyRepository extends JpaRepository<TaskIdempotency, Long> {
    Optional<TaskIdempotency> findByKey(String key);
    void deleteByExpiresAtBefore(LocalDateTime expiration);
    void deleteByTask_Id(Long taskId);
}
