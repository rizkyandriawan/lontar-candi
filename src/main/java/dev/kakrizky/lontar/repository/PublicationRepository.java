package dev.kakrizky.lontar.repository;

import dev.kakrizky.lontar.entity.Publication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PublicationRepository extends JpaRepository<Publication, Long> {
    Optional<Publication> findBySlug(String slug);
    Optional<Publication> findByOwnerId(Long ownerId);
    List<Publication> findAllByOrderByCreatedAtDesc();
}
