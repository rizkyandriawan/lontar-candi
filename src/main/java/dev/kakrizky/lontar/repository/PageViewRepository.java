package dev.kakrizky.lontar.repository;

import dev.kakrizky.lontar.entity.PageView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface PageViewRepository extends JpaRepository<PageView, Long> {
    long countByArticleId(Long articleId);

    @Query("SELECT COUNT(pv) FROM PageView pv WHERE pv.articleId IN " +
           "(SELECT a.id FROM Article a WHERE a.publicationId = :pubId)")
    long countByPublicationId(Long pubId);

    @Query("SELECT COUNT(pv) FROM PageView pv WHERE pv.articleId IN " +
           "(SELECT a.id FROM Article a WHERE a.publicationId = :pubId) " +
           "AND pv.viewedAt >= :since")
    long countByPublicationIdSince(Long pubId, LocalDateTime since);

    @Query("SELECT pv.articleId, COUNT(pv) FROM PageView pv WHERE pv.articleId IN " +
           "(SELECT a.id FROM Article a WHERE a.publicationId = :pubId) " +
           "GROUP BY pv.articleId ORDER BY COUNT(pv) DESC")
    List<Object[]> topArticlesByViews(Long pubId);
}
