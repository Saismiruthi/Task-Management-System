package com.example.taskmanagement.controller;

import com.example.taskmanagement.dto.LoginRequestDTO;
import com.example.taskmanagement.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final JwtEncoder encoder;
    private final String issuer;

    public AuthController(UserRepository users, PasswordEncoder passwords, JwtEncoder encoder,
                          @org.springframework.beans.factory.annotation.Value("${security.jwt.issuer:task-management-api}") String issuer) {
        this.users = users;
        this.passwords = passwords;
        this.encoder = encoder;
        this.issuer = issuer;
    }

    @PostMapping("/login")
    public Map<String, String> login(@Valid @RequestBody LoginRequestDTO request) {
        var user = users.findByEmailIgnoreCase(request.getEmail())
                .filter(found -> passwords.matches(request.getPassword(), found.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder().issuer(issuer).issuedAt(now).expiresAt(now.plusSeconds(900))
                .subject(user.getId().toString()).build();
        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).build();
        return Map.of("token", encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue());
    }
}
