package com.example.taskmanagement.service;

import com.example.taskmanagement.model.EmailJob;
import com.example.taskmanagement.model.Task;
import com.example.taskmanagement.repository.EmailJobRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmailJobWorkerTest {
    @Test void marksSuccessfulJobDone() {
        EmailJobRepository repo=mock(EmailJobRepository.class); MockEmailProvider provider=mock(MockEmailProvider.class);
        Task task=new Task(); task.setTitle("Report"); EmailJob job=new EmailJob(task,"a@b.test",LocalDateTime.now());
        when(repo.findDue(any(),any(Pageable.class))).thenReturn(List.of(job));
        new EmailJobWorker(repo,provider).processDueJobs();
        assertEquals(EmailJob.Status.DONE,job.getStatus());
        verify(provider).send("null","a@b.test","Report");
    }
    @Test void schedulesExponentialRetryAndMarksFifthFailureDead() {
        EmailJobRepository repo=mock(EmailJobRepository.class); MockEmailProvider provider=mock(MockEmailProvider.class);
        Task task=new Task(); task.setTitle("Report"); EmailJob retry=new EmailJob(task,"a@b.test",LocalDateTime.now());
        EmailJob dead=new EmailJob(task,"a@b.test",LocalDateTime.now()); dead.setAttempts(4);
        when(repo.findDue(any(),any(Pageable.class))).thenReturn(List.of(retry,dead));
        doThrow(new IllegalStateException()).when(provider).send(anyString(),anyString(),anyString());
        new EmailJobWorker(repo,provider).processDueJobs();
        assertEquals(1,retry.getAttempts()); assertEquals(EmailJob.Status.PENDING,retry.getStatus());
        assertTrue(retry.getNextAttemptAt().isAfter(LocalDateTime.now()));
        assertEquals(5,dead.getAttempts()); assertEquals(EmailJob.Status.DEAD,dead.getStatus());
    }
    @Test void doesNothingWhenThereAreNoDueJobs() {
        EmailJobRepository repo=mock(EmailJobRepository.class); MockEmailProvider provider=mock(MockEmailProvider.class);
        when(repo.findDue(any(),any(Pageable.class))).thenReturn(List.of());
        new EmailJobWorker(repo,provider).processDueJobs(); verifyNoInteractions(provider);
    }
}
