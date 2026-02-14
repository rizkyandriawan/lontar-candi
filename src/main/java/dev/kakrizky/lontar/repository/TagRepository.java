package dev.kakrizky.lontar.repository;

import dev.kakrizky.lontar.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TagRepository extends JpaRepository<Tag, Long> {
    List<Tag> findByPublicationId(Long publicationId);
    Optional<Tag> findByPublicationIdAndSlug(Long publicationId, String slug);
    Optional<Tag> findByPublicationIdAndName(Long publicationId, String name);
}
