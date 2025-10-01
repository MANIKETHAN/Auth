package com.example.auth_service.controller;

import com.example.auth_service.dto.CreateUserRequest;
import com.example.auth_service.entity.AppUser;
import com.example.auth_service.entity.AuthClient;
import com.example.auth_service.repo.AppUserRepository;
import com.example.auth_service.service.AuthClientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Validated
public class UserController {

    private final AuthClientService authService;
    private final AppUserRepository userRepo;

    @PostMapping("/user")
    public ResponseEntity<?> createUser(
            @RequestHeader("client-key") String clientKey,
            @RequestHeader("secret-key") String secretKey,
            @Valid @RequestBody CreateUserRequest req) {

        if (!authService.validate(clientKey, secretKey)) {
            return ResponseEntity.status(401).body("Invalid client credentials");
        }

        AuthClient client = authService.findActiveByClientKey(clientKey)
                .orElse(null);
        if (client == null) {
            return ResponseEntity.status(403).body("Client is inactive or not found");
        }

        AppUser saved = AppUser.builder()
                .authClient(client)
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .userName(req.getUserName())
                .authType(req.getAuthType())
                .createdBy(clientKey) // example; set appropriately
                .build();

        saved = userRepo.save(saved);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(saved.getUserId())
                .toUri();

        return ResponseEntity.created(location)
                .body(new CreateUserResponse(saved.getUserId(), saved.getUserName()));
    }

    // minimal response DTO (local class for brevity)
    private record CreateUserResponse(Long userId, String userName) {}
}
