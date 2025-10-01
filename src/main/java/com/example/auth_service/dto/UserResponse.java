package com.example.auth_service.dto;

import lombok.Value;

/**
 * DTO for sending user details in API responses.
 */
@Value
public class UserResponse {
    Long userId;
    String firstName;
    String lastName;
    String userName;
    String authType;
    String createdBy;
}
