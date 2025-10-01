package com.example.auth_service.repo;

import com.example.auth_service.entity.AppUser;
import com.example.auth_service.entity.AuthClient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AuthClientRepository extends JpaRepository<AuthClient, Long> {
    Optional<AuthClient> findByClientKey(String clientKey);
    Optional<AuthClient> findByClientKeyAndSecretKey(String clientKey, String secretKey);
}

