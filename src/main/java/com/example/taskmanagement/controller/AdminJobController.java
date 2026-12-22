package com.example.taskmanagement.controller;

import com.example.taskmanagement.model.EmailJob;
import com.example.taskmanagement.repository.EmailJobRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/jobs")
public class AdminJobController {
    private final EmailJobRepository jobs;
    public AdminJobController(EmailJobRepository jobs) { this.jobs=jobs; }
    @GetMapping
    public List<Map<String,Object>> list(@RequestParam(defaultValue="PENDING") EmailJob.Status status) {
        return jobs.findByStatusOrderByIdAsc(status).stream().map(j -> Map.<String,Object>of(
                "id",j.getId(),"taskId",j.getTask().getId(),"recipient",j.getRecipient(),"status",j.getStatus(),
                "attempts",j.getAttempts(),"nextAttemptAt",j.getNextAttemptAt())).toList();
    }
    @PostMapping("/{id}/retry")
    public ResponseEntity<Void> retry(@PathVariable Long id) {
        EmailJob job=jobs.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Job not found"));
        job.setStatus(EmailJob.Status.PENDING); job.setAttempts(0); job.setNextAttemptAt(LocalDateTime.now());
        jobs.save(job); return ResponseEntity.accepted().build();
    }
}
