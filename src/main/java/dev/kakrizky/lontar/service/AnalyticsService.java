package dev.kakrizky.lontar.service;

import dev.kakrizky.lontar.entity.PageView;
import dev.kakrizky.lontar.repository.PageViewRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AnalyticsService {

    private final PageViewRepository pageViewRepository;

    public AnalyticsService(PageViewRepository pageViewRepository) {
        this.pageViewRepository = pageViewRepository;
    }

    public void recordView(Long articleId, String ipAddress, String userAgent, String referer) {
        PageView pv = new PageView();
        pv.setArticleId(articleId);
        pv.setIpAddress(ipAddress);
        pv.setUserAgent(userAgent);
        pv.setReferer(referer);
        pageViewRepository.save(pv);
    }

    public long totalViews(Long publicationId) {
        return pageViewRepository.countByPublicationId(publicationId);
    }

    public long viewsSince(Long publicationId, LocalDateTime since) {
        return pageViewRepository.countByPublicationIdSince(publicationId, since);
    }

    public List<Object[]> topArticles(Long publicationId) {
        return pageViewRepository.topArticlesByViews(publicationId);
    }
}
