package com.optimizer.auth.dto;

import java.time.Instant;
import java.util.Set;

public record UserDto(
    Long id,
    String username,
    String email,
    boolean enabled,
    Instant createdAt,
    Set<String> roles
) {}
