package com.example.taskmanagement.controller;

import com.example.taskmanagement.model.EmailJob;
import com.example.taskmanagement.model.Task;
import com.example.taskmanagement.repository.EmailJobRepository;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminJobControllerTest {
    @Test void listsJobsForRequestedStatus() {
        EmailJobRepository repo=mock(EmailJobRepository.class); Task task=new Task();task.setId(3L);
        EmailJob job= new EmailJob(task,"a@b.test",LocalDateTime.now());ReflectionTestUtils.setField(job,"id",9L);
        when(repo.findByStatusOrderByIdAsc(EmailJob.Status.DEAD)).thenReturn(List.of(job));
        var result=new AdminJobController(repo).list(EmailJob.Status.DEAD);
        assertEquals(1,result.size());assertEquals(9L,result.get(0).get("id"));
    }
    @Test void retriesDeadJobAndRejectsMissingJob() {
        EmailJobRepository repo=mock(EmailJobRepository.class);Task task=new Task();
        EmailJob job=new EmailJob(task,"a@b.test",LocalDateTime.now());job.setAttempts(5);job.setStatus(EmailJob.Status.DEAD);
        when(repo.findById(1L)).thenReturn(Optional.of(job));
        assertEquals(202,new AdminJobController(repo).retry(1L).getStatusCode().value());
        assertEquals(EmailJob.Status.PENDING,job.getStatus());assertEquals(0,job.getAttempts());verify(repo).save(job);
        when(repo.findById(2L)).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class,()->new AdminJobController(repo).retry(2L));
    }
}
