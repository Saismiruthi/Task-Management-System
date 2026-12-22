package com.example.taskmanagement.service;

import com.example.taskmanagement.model.EmailJob;
import com.example.taskmanagement.repository.EmailJobRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class EmailJobWorker {
    private final EmailJobRepository jobs;
    private final MockEmailProvider provider;
    public EmailJobWorker(EmailJobRepository jobs, MockEmailProvider provider) { this.jobs=jobs;this.provider=provider; }
    @Scheduled(fixedDelay = 1000)
    @Transactional
    public void processDueJobs() {
        for (EmailJob job : jobs.findDue(LocalDateTime.now(), PageRequest.of(0, 10))) {
            try {
                provider.send(String.valueOf(job.getId()), job.getRecipient(), job.getTask().getTitle());
                job.setStatus(EmailJob.Status.DONE);
            } catch (RuntimeException exception) {
                int attempts = job.getAttempts() + 1;
                job.setAttempts(attempts);
                if (attempts >= 5) job.setStatus(EmailJob.Status.DEAD);
                else job.setNextAttemptAt(LocalDateTime.now().plusSeconds(1L << attempts));
            }
        }
    }
}
