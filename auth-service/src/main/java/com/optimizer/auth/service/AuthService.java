package com.optimizer.auth.service;

import com.optimizer.auth.dto.*;
import com.optimizer.auth.entity.Role;
import com.optimizer.auth.entity.User;
import com.optimizer.auth.repository.RoleRepository;
import com.optimizer.auth.repository.UserRepository;
import com.optimizer.auth.security.CustomUserDetails;
import com.optimizer.auth.security.JwtUtils;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final UserDetailsService userDetailsService;
    private final AuditLogService auditLogService;

    public AuthService(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            JwtUtils jwtUtils,
            UserDetailsService userDetailsService,
            AuditLogService auditLogService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
        this.userDetailsService = userDetailsService;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request, String ipAddress) {
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username is already taken");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email is already registered");
        }

        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setEnabled(true);

        // Assign VIEWER role by default
        Role viewerRole = roleRepository.findByName("VIEWER")
                .orElseThrow(() -> new IllegalStateException("Default role VIEWER not found"));
        user.setRoles(Collections.singleton(viewerRole));

        User savedUser = userRepository.save(user);

        // Generate Token
        CustomUserDetails userDetails = new CustomUserDetails(savedUser);
        String token = jwtUtils.generateToken(userDetails);

        // Log registration
        auditLogService.log(savedUser.getId(), savedUser.getUsername(), "REGISTER", ipAddress);

        return new AuthResponse(
                token,
                savedUser.getUsername(),
                savedUser.getEmail(),
                List.of("VIEWER")
        );
    }

    @Transactional
    public AuthResponse login(LoginRequest request, String ipAddress) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        User user = userDetails.getUser();
        String token = jwtUtils.generateToken(userDetails);

        List<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toList());

        // Log login
        auditLogService.log(user.getId(), user.getUsername(), "LOGIN", ipAddress);

        return new AuthResponse(
                token,
                user.getUsername(),
                user.getEmail(),
                roles
        );
    }

    public TokenValidationResponse validateToken(TokenValidationRequest request) {
        try {
            String username = jwtUtils.extractUsername(request.token());
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            if (jwtUtils.validateToken(request.token(), userDetails)) {
                List<String> roles = userDetails.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .filter(auth -> auth.startsWith("ROLE_"))
                        .map(auth -> auth.substring(5))
                        .collect(Collectors.toList());

                List<String> authorities = userDetails.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .collect(Collectors.toList());

                return new TokenValidationResponse(true, username, roles, authorities);
            }
        } catch (Exception e) {
            // Token is invalid
        }
        return new TokenValidationResponse(false, null, Collections.emptyList(), Collections.emptyList());
    }
}
