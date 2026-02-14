package dev.kakrizky.lontar.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "page_views")
@Getter @Setter
public class PageView {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long articleId;

    private String ipAddress;

    private String userAgent;

    private String referer;

    private LocalDateTime viewedAt;

    @PrePersist
    void prePersist() {
        if (viewedAt == null) viewedAt = LocalDateTime.now();
    }
}
