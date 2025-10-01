package com.example.auth_service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Value;

/**
 * DTO for receiving update requests for an AppUser.
 */
@Value
public class UpdateUserRequest {
    // Optional fields: only set what you want to update
    String firstName;
    String lastName;

    // Require userName (since it's unique/mandatory in your entity)
    @NotBlank
    String userName;

    String authType;  // e.g., "Google"
}

