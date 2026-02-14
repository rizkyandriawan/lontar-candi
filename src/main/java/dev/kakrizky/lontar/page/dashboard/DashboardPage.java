package dev.kakrizky.lontar.page.dashboard;

import candi.auth.core.CandiAuthService;
import candi.auth.core.annotation.Protected;
import candi.runtime.Page;
import candi.runtime.Template;
import dev.kakrizky.lontar.config.TenantContext;
import dev.kakrizky.lontar.entity.Publication;
import dev.kakrizky.lontar.service.AnalyticsService;
import dev.kakrizky.lontar.service.ArticleService;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;

@Getter @Setter
@Page(value = "/dashboard", layout = "dashboard")
@Protected(loginUrl = "/login")
@Template("""
<div class="mb-8">
    <h1 class="text-2xl font-bold text-gray-900">Dashboard</h1>
    {{ if publication != null }}
        <p class="text-sm text-gray-500 mt-1">{{ publication.name }}</p>
    {{ end }}
</div>

{{ if publication == null }}
    {{ widget "cnd-alert" type="warning" message="No publication found. Please contact admin." }}
{{ else }}
    <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
        <div class="bg-white rounded-lg border border-gray-200 p-6">
            <div class="text-sm font-medium text-gray-500">Total Articles</div>
            <div class="mt-1 text-3xl font-bold text-gray-900">{{ totalArticles }}</div>
        </div>
        <div class="bg-white rounded-lg border border-gray-200 p-6">
            <div class="text-sm font-medium text-gray-500">Published</div>
            <div class="mt-1 text-3xl font-bold text-green-600">{{ publishedArticles }}</div>
        </div>
        <div class="bg-white rounded-lg border border-gray-200 p-6">
            <div class="text-sm font-medium text-gray-500">Total Views</div>
            <div class="mt-1 text-3xl font-bold text-indigo-600">{{ totalViews }}</div>
        </div>
    </div>

    <div class="bg-white rounded-lg border border-gray-200 p-6">
        <h2 class="text-lg font-semibold text-gray-900 mb-4">Quick Actions</h2>
        <div class="flex flex-wrap gap-3">
            <a href="/dashboard/articles/new"
               class="inline-flex items-center px-4 py-2 bg-indigo-600 text-white text-sm font-medium rounded-md hover:bg-indigo-700">
                New Article
            </a>
            <a href="/dashboard/articles"
               class="inline-flex items-center px-4 py-2 bg-white border border-gray-300 text-gray-700 text-sm font-medium rounded-md hover:bg-gray-50">
                Manage Articles
            </a>
            <a href="/dashboard/settings"
               class="inline-flex items-center px-4 py-2 bg-white border border-gray-300 text-gray-700 text-sm font-medium rounded-md hover:bg-gray-50">
                Settings
            </a>
        </div>
    </div>
{{ end }}
""")
public class DashboardPage {

    @Autowired private ArticleService articleService;
    @Autowired private AnalyticsService analyticsService;

    private Publication publication;
    private long totalArticles;
    private long publishedArticles;
    private long totalViews;

    public void onGet() {
        publication = TenantContext.get();
        if (publication != null) {
            totalArticles = articleService.countByPublication(publication.getId());
            publishedArticles = articleService.countPublished(publication.getId());
            totalViews = analyticsService.totalViews(publication.getId());
        }
    }
}
