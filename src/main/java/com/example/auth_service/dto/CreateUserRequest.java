package com.example.auth_service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Value;

@Value
public class CreateUserRequest {
    @NotBlank String firstName;
    @NotBlank String lastName;
    @NotBlank String userName;
    String authType; // e.g., "Google"
}
