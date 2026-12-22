
package com.example.taskmanagement.repository;

import com.example.taskmanagement.model.Task;
import com.example.taskmanagement.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByUser_Id(Long userId);

    List<Task> findByStatus(TaskStatus status);

    boolean existsByUser_Id(Long userId);

    @Query(value = """
    SELECT t.*
    FROM tasks t
    WHERE t.user_id = :userId
      AND (:status IS NULL OR t.status = :status)
      AND (:afterId IS NULL OR t.id < :afterId)
    ORDER BY t.id DESC
    """, nativeQuery = true)
    List<Task> findCursorPage(
            @Param("userId") Long userId,
            @Param("status") String status,
            @Param("afterId") Long afterId,
            Pageable pageable
    );

    @Query(value = """
        SELECT t.*
        FROM tasks t
        WHERE (:status IS NULL OR t.status = :status)
          AND (:userId IS NULL OR t.user_id = :userId)
        """, nativeQuery = true)
    List<Task> searchTasksNative(
            @Param("status") String status,
            @Param("userId") Long userId
    );

}
