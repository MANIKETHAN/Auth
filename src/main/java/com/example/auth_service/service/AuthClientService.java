package com.example.auth_service.service;

import com.example.auth_service.entity.AuthClient;
import com.example.auth_service.repo.AuthClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthClientService {
    private final AuthClientRepository repo;

    public boolean validate(String clientKey, String secretKey) {
        return repo.findByClientKeyAndSecretKey(clientKey, secretKey)
                .filter(AuthClient::getActive)
                .isPresent();
    }

    public Optional<AuthClient> findActiveByClientKey(String clientKey) {
        return repo.findByClientKey(clientKey).filter(AuthClient::getActive);
    }

    // TODO: store hashed/encoded secretKey and verify (e.g., BCrypt) in production.
}
