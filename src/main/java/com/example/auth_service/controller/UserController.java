package com.example.auth_service.controller;

import com.example.auth_service.dto.CreateUserRequest;
import com.example.auth_service.dto.UpdateUserRequest;
import com.example.auth_service.dto.UserResponse;
import com.example.auth_service.entity.AppUser;
import com.example.auth_service.entity.AuthClient;
import com.example.auth_service.repo.AppUserRepository;
import com.example.auth_service.service.AuthClientService;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Validated
public class UserController {

    private final AuthClientService authService;
    private final AppUserRepository userRepo;

    // ====== helper to validate headers consistently ======
    private Optional<AuthClient> validateAndResolveClient(String clientKey, String secretKey) {
        if (!authService.validate(clientKey, secretKey)) {
            return Optional.empty(); // caller returns 401
        }
        return authService.findActiveByClientKey(clientKey); // caller handles 403 if empty
    }

    private static UserResponse toResponse(AppUser u) {
        return new UserResponse(
                u.getUserId(),
                u.getFirstName(),
                u.getLastName(),
                u.getUserName(),
                u.getAuthType(),
                u.getCreatedBy()
        );
    }

    // ====== POST /user (you already have this; unchanged except using toResponse) ======
    @PostMapping("/user")
    public ResponseEntity<?> createUser(
            @RequestHeader("client-key") String clientKey,
            @RequestHeader("secret-key") String secretKey,
            @Valid @RequestBody CreateUserRequest req) {

        Optional<AuthClient> clientOpt = validateAndResolveClient(clientKey, secretKey);
        if (clientOpt.isEmpty()) {
            return ResponseEntity.status(401).body("Invalid client credentials");
        }
        AuthClient client = clientOpt.get();
        if (!Boolean.TRUE.equals(client.getActive())) {
            return ResponseEntity.status(403).body("Client is inactive or not found");
        }

        AppUser saved = AppUser.builder()
                .authClient(client)
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .userName(req.getUserName())
                .authType(req.getAuthType())
                .createdBy(clientKey)
                .build();

        saved = userRepo.save(saved);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(saved.getUserId())
                .toUri();

        return ResponseEntity.created(location).body(toResponse(saved));
    }

    // ====== GET /user/{id} ======
    @GetMapping("/user/{id}")
    public ResponseEntity<?> getUserById(
            @RequestHeader("client-key") String clientKey,
            @RequestHeader("secret-key") String secretKey,
            @PathVariable Long id) {

        Optional<AuthClient> clientOpt = validateAndResolveClient(clientKey, secretKey);
        if (clientOpt.isEmpty()) {
            return ResponseEntity.status(401).body("Invalid client credentials");
        }
        if (clientOpt.get().getActive() == null || !clientOpt.get().getActive()) {
            return ResponseEntity.status(403).body("Client is inactive or not found");
        }

        return userRepo.findById(id)
                .map(u -> ResponseEntity.ok(toResponse(u)))
                .orElse(ResponseEntity.notFound().build());
    }

    // ====== GET /users (paged list) ======
    @GetMapping("/users")
    public ResponseEntity<?> listUsers(
            @RequestHeader("client-key") String clientKey,
            @RequestHeader("secret-key") String secretKey,
            Pageable pageable) {

        Optional<AuthClient> clientOpt = validateAndResolveClient(clientKey, secretKey);
        if (clientOpt.isEmpty()) {
            return ResponseEntity.status(401).body("Invalid client credentials");
        }
        if (clientOpt.get().getActive() == null || !clientOpt.get().getActive()) {
            return ResponseEntity.status(403).body("Client is inactive or not found");
        }

        Page<AppUser> page = userRepo.findAll(pageable);
        // Map to DTOs while preserving paging metadata
        Page<UserResponse> dtoPage = page.map(UserController::toResponse);
        return ResponseEntity.ok(dtoPage);
    }

    // ====== PUT /user/{id} ======
    @PutMapping("/user/{id}")
    @Transactional
    public ResponseEntity<?> updateUser(
            @RequestHeader("client-key") String clientKey,
            @RequestHeader("secret-key") String secretKey,
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest req) {

        Optional<AuthClient> clientOpt = validateAndResolveClient(clientKey, secretKey);
        if (clientOpt.isEmpty()) {
            return ResponseEntity.status(401).body("Invalid client credentials");
        }
        if (clientOpt.get().getActive() == null || !clientOpt.get().getActive()) {
            return ResponseEntity.status(403).body("Client is inactive or not found");
        }

        return userRepo.findById(id)
                .map(u -> {
                    if (req.getFirstName() != null) u.setFirstName(req.getFirstName());
                    if (req.getLastName() != null)  u.setLastName(req.getLastName());
                    if (req.getUserName() != null)  u.setUserName(req.getUserName());
                    if (req.getAuthType() != null)  u.setAuthType(req.getAuthType());
                    // you could also set an updatedBy/updatedAt if your table has it
                    return ResponseEntity.ok(toResponse(u)); // @Transactional flushes automatically
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
