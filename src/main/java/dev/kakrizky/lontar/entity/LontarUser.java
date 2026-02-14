package dev.kakrizky.lontar.entity;

import candi.auth.core.CandiUser;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "users")
@Getter @Setter
public class LontarUser implements CandiUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;

    private String passwordHash;

    private String displayName;

    private String avatarUrl;

    @Column(nullable = false)
    private String provider; // "local" or "google"

    private String providerId;

    @Column(nullable = false)
    private String role; // "USER" or "ADMIN"

    private LocalDateTime createdAt;

    @PrePersist
    void prePersist() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }

    // CandiUser interface

    @Override
    public Object getId() {
        return id;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public String getEmail() {
        return email;
    }

    @Override
    public Set<String> getRoles() {
        return Set.of(role);
    }

    @Override
    public String getDisplayName() {
        return displayName != null ? displayName : email;
    }

    @Override
    public String getAvatar() {
        return avatarUrl;
    }

    public String getPassword() {
        return passwordHash;
    }
}
