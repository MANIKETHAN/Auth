package com.example.auth_service.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@Entity
@Table(name = "auth_client")
public class AuthClient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "auth_client_id")
    private Long id;

    @Column(name = "client_key", nullable = false, unique = true, length = 255)
    private String clientKey;

    @JsonIgnore
    @Column(name = "secret_key", nullable = false, length = 255)
    private String secretKey;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = Boolean.TRUE;

    @CreationTimestamp
    @Column(name = "created_datetime", updatable = false)
    private OffsetDateTime createdDatetime;

    @Column(name = "created_by", length = 255)
    private String createdBy;
}
