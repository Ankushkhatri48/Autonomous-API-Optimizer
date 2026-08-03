package com.optimizer.auth.dto;

import java.util.List;

public record TokenValidationResponse(
    boolean valid,
    String username,
    List<String> roles,
    List<String> authorities
) {}
