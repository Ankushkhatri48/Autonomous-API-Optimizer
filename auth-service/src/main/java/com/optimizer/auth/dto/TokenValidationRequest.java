package com.optimizer.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record TokenValidationRequest(
    @NotBlank(message = "Token cannot be blank")
    String token
) {}
