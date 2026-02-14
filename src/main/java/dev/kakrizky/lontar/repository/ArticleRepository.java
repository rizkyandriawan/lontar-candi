package dev.kakrizky.lontar.repository;

import dev.kakrizky.lontar.entity.Article;
import dev.kakrizky.lontar.entity.ArticleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ArticleRepository extends JpaRepository<Article, Long> {
    List<Article> findByPublicationIdAndStatusOrderByPublishedAtDesc(Long publicationId, ArticleStatus status);
    Optional<Article> findByPublicationIdAndSlug(Long publicationId, String slug);
    Page<Article> findByPublicationId(Long publicationId, Pageable pageable);
    long countByPublicationId(Long publicationId);
    long countByPublicationIdAndStatus(Long publicationId, ArticleStatus status);
    List<Article> findTop5ByStatusOrderByPublishedAtDesc(ArticleStatus status);
}
