package com.example.taskmanagement.repository;
import com.example.taskmanagement.model.EmailJob;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDateTime;
import java.util.List;
public interface EmailJobRepository extends JpaRepository<EmailJob, Long> {
    List<EmailJob> findByStatusOrderByIdAsc(EmailJob.Status status);
    void deleteByTask_Id(Long taskId);
    @Query("select j from EmailJob j where j.status = 'PENDING' and j.nextAttemptAt <= :now order by j.id")
    List<EmailJob> findDue(LocalDateTime now, Pageable pageable);
}
