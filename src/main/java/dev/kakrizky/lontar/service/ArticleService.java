package dev.kakrizky.lontar.service;

import dev.kakrizky.lontar.entity.Article;
import dev.kakrizky.lontar.entity.ArticleStatus;
import dev.kakrizky.lontar.entity.Tag;
import dev.kakrizky.lontar.repository.ArticleRepository;
import dev.kakrizky.lontar.repository.TagRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final TagRepository tagRepository;

    public ArticleService(ArticleRepository articleRepository, TagRepository tagRepository) {
        this.articleRepository = articleRepository;
        this.tagRepository = tagRepository;
    }

    public Optional<Article> findById(Long id) {
        return articleRepository.findById(id);
    }

    public Optional<Article> findBySlug(Long publicationId, String slug) {
        return articleRepository.findByPublicationIdAndSlug(publicationId, slug);
    }

    public List<Article> findPublished(Long publicationId) {
        return articleRepository.findByPublicationIdAndStatusOrderByPublishedAtDesc(
                publicationId, ArticleStatus.PUBLISHED);
    }

    public List<Article> findRecent() {
        return articleRepository.findTop5ByStatusOrderByPublishedAtDesc(ArticleStatus.PUBLISHED);
    }

    public Article create(Long publicationId, String title, String content, String summary,
                          String coverImageUrl, ArticleStatus status, List<String> tagNames) {
        Article article = new Article();
        article.setPublicationId(publicationId);
        article.setTitle(title);
        article.setSlug(slugify(title));
        article.setContent(content);
        article.setSummary(summary);
        article.setCoverImageUrl(coverImageUrl);
        article.setStatus(status);
        if (status == ArticleStatus.PUBLISHED) {
            article.setPublishedAt(LocalDateTime.now());
        }
        article.setTags(resolveTags(publicationId, tagNames));
        return articleRepository.save(article);
    }

    public Article update(Article article, String title, String content, String summary,
                          String coverImageUrl, ArticleStatus status, List<String> tagNames) {
        article.setTitle(title);
        article.setContent(content);
        article.setSummary(summary);
        if (coverImageUrl != null && !coverImageUrl.isBlank()) {
            article.setCoverImageUrl(coverImageUrl);
        }
        if (status == ArticleStatus.PUBLISHED && article.getPublishedAt() == null) {
            article.setPublishedAt(LocalDateTime.now());
        }
        article.setStatus(status);
        article.setTags(resolveTags(article.getPublicationId(), tagNames));
        return articleRepository.save(article);
    }

    public void delete(Long id) {
        articleRepository.deleteById(id);
    }

    public long countByPublication(Long publicationId) {
        return articleRepository.countByPublicationId(publicationId);
    }

    public long countPublished(Long publicationId) {
        return articleRepository.countByPublicationIdAndStatus(publicationId, ArticleStatus.PUBLISHED);
    }

    private List<Tag> resolveTags(Long publicationId, List<String> tagNames) {
        if (tagNames == null || tagNames.isEmpty()) return new ArrayList<>();

        List<Tag> tags = new ArrayList<>();
        for (String name : tagNames) {
            String trimmed = name.trim();
            if (trimmed.isEmpty()) continue;
            Tag tag = tagRepository.findByPublicationIdAndName(publicationId, trimmed)
                    .orElseGet(() -> {
                        Tag t = new Tag();
                        t.setPublicationId(publicationId);
                        t.setName(trimmed);
                        t.setSlug(slugify(trimmed));
                        return tagRepository.save(t);
                    });
            tags.add(tag);
        }
        return tags;
    }

    private String slugify(String input) {
        if (input == null) return "";
        return input.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
    }
}
