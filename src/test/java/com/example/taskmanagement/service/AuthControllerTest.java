package com.example.taskmanagement.service;

import com.example.taskmanagement.controller.AuthController;
import com.example.taskmanagement.dto.LoginRequestDTO;
import com.example.taskmanagement.model.User;
import com.example.taskmanagement.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthControllerTest {
    @Test void createsSignedTokenForValidCredentials() {
        UserRepository users=mock(UserRepository.class); PasswordEncoder passwords=mock(PasswordEncoder.class); JwtEncoder encoder=mock(JwtEncoder.class);
        User user=new User(); user.setId(8L); user.setEmail("a@b.test"); user.setPassword("encoded");
        when(users.findByEmailIgnoreCase("a@b.test")).thenReturn(Optional.of(user)); when(passwords.matches("pw","encoded")).thenReturn(true);
        when(encoder.encode(any(JwtEncoderParameters.class))).thenReturn(Jwt.withTokenValue("signed").header("alg","RS256").subject("8").issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(900)).build());
        LoginRequestDTO dto=new LoginRequestDTO();dto.setEmail("a@b.test");dto.setPassword("pw");
        assertEquals("signed",new AuthController(users,passwords,encoder,"issuer").login(dto).get("token"));
    }
    @Test void rejectsUnknownUserOrWrongPassword() {
        UserRepository users=mock(UserRepository.class); PasswordEncoder passwords=mock(PasswordEncoder.class); JwtEncoder encoder=mock(JwtEncoder.class);
        LoginRequestDTO dto=new LoginRequestDTO();dto.setEmail("a@b.test");dto.setPassword("wrong");
        AuthController controller=new AuthController(users,passwords,encoder,"issuer");
        when(users.findByEmailIgnoreCase("a@b.test")).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class,()->controller.login(dto));
        User user=new User();user.setPassword("encoded"); when(users.findByEmailIgnoreCase("a@b.test")).thenReturn(Optional.of(user));
        when(passwords.matches("wrong","encoded")).thenReturn(false);
        assertThrows(ResponseStatusException.class,()->controller.login(dto)); verifyNoInteractions(encoder);
    }
}
