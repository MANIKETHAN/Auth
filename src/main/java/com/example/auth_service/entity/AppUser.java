package com.example.auth_service.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@Entity
@Table(name = "app_user")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "auth_client_id")
    private AuthClient authClient;

    @Column(name = "user_first_name", length = 255)
    private String firstName;

    @Column(name = "user_last_name", length = 255)
    private String lastName;

    @Column(name = "user_name", length = 255, unique = true)
    private String userName;

    @Column(name = "auth_type", length = 50)
    private String authType;

    @CreationTimestamp
    @Column(name = "created_datetime", updatable = false)
    private OffsetDateTime createdDatetime;

    @Column(name = "created_by", length = 255)
    private String createdBy;
}
