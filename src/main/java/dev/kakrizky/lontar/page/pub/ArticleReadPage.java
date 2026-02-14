package dev.kakrizky.lontar.page.pub;

import candi.auth.core.annotation.Public;
import candi.runtime.Page;
import candi.runtime.PathVariable;
import candi.runtime.Template;
import candi.web.seo.Seo;
import candi.web.seo.SeoField;
import candi.web.seo.SeoRole;
import dev.kakrizky.lontar.entity.Article;
import dev.kakrizky.lontar.entity.Publication;
import dev.kakrizky.lontar.service.AnalyticsService;
import dev.kakrizky.lontar.service.ArticleService;
import dev.kakrizky.lontar.service.PublicationService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;

@Getter @Setter
@Page(value = "/@{slug}/{articleSlug}", layout = "public")
@Public
@Seo(type = "article")
@Template("""
{{ if article == null }}
    <div class="max-w-4xl mx-auto px-4 py-16 text-center">
        <h1 class="text-2xl font-bold text-gray-900 mb-2">Article Not Found</h1>
        <p class="text-gray-500">The article you're looking for doesn't exist.</p>
        {{ if publication != null }}
            <a href="/@{{ slug }}" class="mt-4 inline-block text-indigo-600 hover:text-indigo-800">Back to {{ publication.name }}</a>
        {{ end }}
    </div>
{{ else }}
    <article class="max-w-3xl mx-auto px-4 py-12">
        <header class="mb-8">
            <h1 class="text-4xl font-bold text-gray-900 leading-tight mb-4">{{ article.title }}</h1>
            {{ if article.summary != null }}
                <p class="text-xl text-gray-500 mb-4">{{ article.summary }}</p>
            {{ end }}
            <div class="flex items-center space-x-4 text-sm text-gray-400">
                <a href="/@{{ slug }}" class="text-indigo-600 hover:text-indigo-800">{{ publication.name }}</a>
                <time>{{ article.publishedAt | date("MMMM d, yyyy") }}</time>
            </div>
            {{ if article.tags | length > 0 }}
                <div class="flex flex-wrap gap-2 mt-4">
                    {{ for tag in article.tags }}
                        <a href="/@{{ slug }}/tag/{{ tag.slug }}"
                           class="text-sm px-3 py-1 rounded-full bg-gray-100 text-gray-600 hover:bg-gray-200">
                            {{ tag.name }}
                        </a>
                    {{ end }}
                </div>
            {{ end }}
        </header>

        {{ if article.coverImageUrl != null }}
            <img src="{{ article.coverImageUrl }}" alt="{{ article.title }}"
                 class="w-full rounded-lg mb-8">
        {{ end }}

        <div class="prose prose-lg max-w-none">
            {{ raw article.content }}
        </div>

        <footer class="mt-12 pt-8 border-t border-gray-100">
            <a href="/@{{ slug }}" class="text-indigo-600 hover:text-indigo-800 font-medium">
                More from {{ publication.name }}
            </a>
        </footer>
    </article>
{{ end }}
""")
public class ArticleReadPage {

    @Autowired private PublicationService publicationService;
    @Autowired private ArticleService articleService;
    @Autowired private AnalyticsService analyticsService;

    @PathVariable @Setter private String slug;
    @PathVariable @Setter private String articleSlug;

    @Autowired private HttpServletRequest request;

    private Publication publication;
    private Article article;

    @SeoField(SeoRole.TITLE) private String seoTitle;
    @SeoField(SeoRole.DESCRIPTION) private String seoDescription;
    @SeoField(SeoRole.IMAGE) private String seoImage;

    public void onGet() {
        publication = publicationService.findBySlug(slug).orElse(null);
        if (publication == null) return;

        article = articleService.findBySlug(publication.getId(), articleSlug).orElse(null);
        if (article == null) return;

        seoTitle = article.getTitle();
        seoDescription = article.getSummary();
        seoImage = article.getCoverImageUrl();

        // Record page view
        analyticsService.recordView(article.getId(),
                request.getRemoteAddr(),
                request.getHeader("User-Agent"),
                request.getHeader("Referer"));
    }
}
