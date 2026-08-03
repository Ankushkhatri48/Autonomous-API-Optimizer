package com.optimizer.auth.controller;

import com.optimizer.auth.dto.UserDto;
import com.optimizer.auth.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{username}")
    @PreAuthorize("hasRole('ADMIN') or #username == authentication.name")
    public ResponseEntity<UserDto> getUserByUsername(@PathVariable(name = "username") String username) {
        return ResponseEntity.ok(userService.getUserByUsername(username));
    }
 
    @PostMapping("/{username}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDto> assignRoles(
            @PathVariable(name = "username") String username,
            @RequestBody Set<String> roles,
            @AuthenticationPrincipal UserDetails adminPrincipal,
            HttpServletRequest servletRequest) {
        String ipAddress = servletRequest.getRemoteAddr();
        return ResponseEntity.ok(userService.assignRoles(username, roles, adminPrincipal.getUsername(), ipAddress));
    }
}
