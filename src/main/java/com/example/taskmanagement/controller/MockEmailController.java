package com.example.taskmanagement.controller;

import com.example.taskmanagement.service.MockEmailProvider;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
public class MockEmailController {
    private final MockEmailProvider provider;
    public MockEmailController(MockEmailProvider provider) { this.provider=provider; }
    @PostMapping("/mock/email")
    public ResponseEntity<Map<String,String>> send(@RequestHeader("Idempotency-Key") String key,
                                                   @RequestBody Map<String,String> message) {
        provider.send(key, message.getOrDefault("to", ""), message.getOrDefault("subject", ""));
        return ResponseEntity.ok(Map.of("status","sent"));
    }
}
