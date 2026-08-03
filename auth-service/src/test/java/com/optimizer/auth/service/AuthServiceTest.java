package com.optimizer.auth.service;

import com.optimizer.auth.dto.LoginRequest;
import com.optimizer.auth.dto.RegisterRequest;
import com.optimizer.auth.dto.AuthResponse;
import com.optimizer.auth.entity.Role;
import com.optimizer.auth.entity.User;
import com.optimizer.auth.repository.RoleRepository;
import com.optimizer.auth.repository.UserRepository;
import com.optimizer.auth.security.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    private AuthService authService;

    @Mock private AuthenticationManager authenticationManager;
    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtUtils jwtUtils;
    @Mock private UserDetailsService userDetailsService;
    @Mock private AuditLogService auditLogService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        authService = new AuthService(
                authenticationManager,
                userRepository,
                roleRepository,
                passwordEncoder,
                jwtUtils,
                userDetailsService,
                auditLogService
        );
    }

    @Test
    void testRegisterSuccessfully() {
        RegisterRequest request = new RegisterRequest("testuser", "test@optimizer.com", "password123");
        
        when(userRepository.existsByUsername("testuser")).thenReturn(false);
        when(userRepository.existsByEmail("test@optimizer.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded_pass");

        Role role = new Role(1L, "VIEWER", "Viewer Access");
        when(roleRepository.findByName("VIEWER")).thenReturn(Optional.of(role));

        User user = new User();
        user.setId(10L);
        user.setUsername("testuser");
        user.setEmail("test@optimizer.com");
        user.setPasswordHash("encoded_pass");
        user.setRoles(Collections.singleton(role));

        when(userRepository.save(any(User.class))).thenReturn(user);
        when(jwtUtils.generateToken(any())).thenReturn("dummy_token");

        AuthResponse response = authService.register(request, "127.0.0.1");

        assertNotNull(response);
        assertEquals("dummy_token", response.token());
        assertEquals("testuser", response.username());
        verify(userRepository, times(1)).save(any(User.class));
        verify(auditLogService, times(1)).log(eq(10L), eq("testuser"), eq("REGISTER"), eq("127.0.0.1"));
    }

    @Test
    void testRegisterFailureUsernameTaken() {
        RegisterRequest request = new RegisterRequest("takenuser", "taken@optimizer.com", "password123");
        when(userRepository.existsByUsername("takenuser")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> authService.register(request, "127.0.0.1"));
        verify(userRepository, never()).save(any(User.class));
    }
}
