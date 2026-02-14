package dev.kakrizky.lontar.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "tags")
@Getter @Setter
public class Tag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long publicationId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String slug;
}
