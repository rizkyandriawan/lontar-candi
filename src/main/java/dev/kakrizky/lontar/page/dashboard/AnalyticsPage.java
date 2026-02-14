package dev.kakrizky.lontar.page.dashboard;

import candi.auth.core.annotation.Protected;
import candi.runtime.Page;
import candi.runtime.Template;
import dev.kakrizky.lontar.config.TenantContext;
import dev.kakrizky.lontar.entity.Article;
import dev.kakrizky.lontar.entity.Publication;
import dev.kakrizky.lontar.service.AnalyticsService;
import dev.kakrizky.lontar.service.ArticleService;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter @Setter
@Page(value = "/dashboard/analytics", layout = "dashboard")
@Protected(loginUrl = "/login")
@Template("""
<div class="mb-6">
    <h1 class="text-2xl font-bold text-gray-900">Analytics</h1>
</div>

{{ if publication == null }}
    {{ widget "cnd-alert" type="warning" message="No publication found." }}
{{ else }}
    <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
        <div class="bg-white rounded-lg border border-gray-200 p-6">
            <div class="text-sm font-medium text-gray-500">Total Views</div>
            <div class="mt-1 text-3xl font-bold text-gray-900">{{ totalViews }}</div>
        </div>
        <div class="bg-white rounded-lg border border-gray-200 p-6">
            <div class="text-sm font-medium text-gray-500">Views (7 days)</div>
            <div class="mt-1 text-3xl font-bold text-indigo-600">{{ weeklyViews }}</div>
        </div>
        <div class="bg-white rounded-lg border border-gray-200 p-6">
            <div class="text-sm font-medium text-gray-500">Views (30 days)</div>
            <div class="mt-1 text-3xl font-bold text-green-600">{{ monthlyViews }}</div>
        </div>
    </div>

    <div class="bg-white rounded-lg border border-gray-200 p-6">
        <h2 class="text-lg font-semibold text-gray-900 mb-4">Top Articles by Views</h2>
        {{ if topArticles | length == 0 }}
            <p class="text-sm text-gray-500">No view data yet.</p>
        {{ else }}
            <table class="min-w-full divide-y divide-gray-200">
                <thead>
                    <tr>
                        <th class="text-left text-xs font-medium text-gray-500 uppercase pb-3">Article</th>
                        <th class="text-right text-xs font-medium text-gray-500 uppercase pb-3">Views</th>
                    </tr>
                </thead>
                <tbody class="divide-y divide-gray-200">
                    {{ for entry in topArticles }}
                    <tr>
                        <td class="py-3 text-sm text-gray-900">{{ entry.title }}</td>
                        <td class="py-3 text-sm text-gray-500 text-right">{{ entry.views }}</td>
                    </tr>
                    {{ end }}
                </tbody>
            </table>
        {{ end }}
    </div>
{{ end }}
""")
public class AnalyticsPage {

    @Autowired private AnalyticsService analyticsService;
    @Autowired private ArticleService articleService;

    private Publication publication;
    private long totalViews;
    private long weeklyViews;
    private long monthlyViews;
    private List<TopArticleEntry> topArticles = new ArrayList<>();

    public void onGet() {
        publication = TenantContext.get();
        if (publication == null) return;

        Long pubId = publication.getId();
        totalViews = analyticsService.totalViews(pubId);
        weeklyViews = analyticsService.viewsSince(pubId, LocalDateTime.now().minusDays(7));
        monthlyViews = analyticsService.viewsSince(pubId, LocalDateTime.now().minusDays(30));

        List<Object[]> raw = analyticsService.topArticles(pubId);
        for (Object[] row : raw) {
            Long articleId = (Long) row[0];
            Long views = (Long) row[1];
            Article article = articleService.findById(articleId).orElse(null);
            if (article != null) {
                topArticles.add(new TopArticleEntry(article.getTitle(), views));
            }
        }
    }

    @Getter
    public static class TopArticleEntry {
        private final String title;
        private final long views;
        public TopArticleEntry(String title, long views) {
            this.title = title;
            this.views = views;
        }
    }
}
