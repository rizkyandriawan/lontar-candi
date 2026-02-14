package dev.kakrizky.lontar.page.pub;

import candi.auth.core.annotation.Public;
import candi.runtime.Page;
import candi.runtime.Template;
import candi.web.seo.Seo;
import dev.kakrizky.lontar.entity.Article;
import dev.kakrizky.lontar.entity.Publication;
import dev.kakrizky.lontar.service.ArticleService;
import dev.kakrizky.lontar.service.PublicationService;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter @Setter
@Page(value = "/", layout = "public")
@Public
@Seo(title = "Lontar", description = "A publishing platform powered by Candi framework")
@Template("""
<div class="max-w-4xl mx-auto px-4 py-16">
    <div class="text-center mb-16">
        <h1 class="text-5xl font-bold text-gray-900 mb-4">Lontar</h1>
        <p class="text-xl text-gray-500 max-w-2xl mx-auto">
            A multi-tenant publishing platform. Built with one file per page.
            Powered by the Candi framework.
        </p>
        <div class="mt-8 flex justify-center space-x-4">
            <a href="/login"
               class="px-6 py-3 bg-indigo-600 text-white font-medium rounded-lg hover:bg-indigo-700">
                Start Writing
            </a>
            <a href="#publications"
               class="px-6 py-3 border border-gray-300 text-gray-700 font-medium rounded-lg hover:bg-gray-50">
                Browse Publications
            </a>
        </div>
    </div>

    {{ if recentEntries | length > 0 }}
        <div class="mb-16">
            <h2 class="text-2xl font-bold text-gray-900 mb-6">Recent Articles</h2>
            <div class="grid gap-8">
                {{ for entry in recentEntries }}
                    <article class="bg-white rounded-lg border border-gray-200 overflow-hidden hover:shadow-md transition-shadow">
                        <div class="p-6">
                            {{ if entry.pubSlug != null }}
                                <a href="/@{{ entry.pubSlug }}" class="text-sm text-indigo-600 hover:text-indigo-800 mb-2 inline-block">
                                    @{{ entry.pubSlug }}
                                </a>
                            {{ end }}
                            <h3 class="text-xl font-bold text-gray-900 mb-2">
                                {{ if entry.pubSlug != null }}
                                    <a href="/@{{ entry.pubSlug }}/{{ entry.article.slug }}" class="hover:text-indigo-600">{{ entry.article.title }}</a>
                                {{ else }}
                                    {{ entry.article.title }}
                                {{ end }}
                            </h3>
                            {{ if entry.article.summary != null }}
                                <p class="text-gray-500">{{ entry.article.summary }}</p>
                            {{ end }}
                            <div class="mt-3 text-sm text-gray-400">
                                {{ entry.article.publishedAt | date("MMM d, yyyy") }}
                            </div>
                        </div>
                    </article>
                {{ end }}
            </div>
        </div>
    {{ end }}

    <div id="publications">
        <h2 class="text-2xl font-bold text-gray-900 mb-6">Publications</h2>
        {{ if publications | length == 0 }}
            <p class="text-gray-500">No publications yet. Be the first to create one!</p>
        {{ else }}
            <div class="grid sm:grid-cols-2 gap-6">
                {{ for pub in publications }}
                    <a href="/@{{ pub.slug }}"
                       class="bg-white rounded-lg border border-gray-200 p-6 hover:shadow-md transition-shadow">
                        <div class="flex items-center space-x-3">
                            {{ if pub.logoUrl != null }}
                                <img src="{{ pub.logoUrl }}" alt="{{ pub.name }}" class="w-10 h-10 rounded-full">
                            {{ else }}
                                <div class="w-10 h-10 rounded-full bg-indigo-100 flex items-center justify-center">
                                    <span class="text-sm font-bold text-indigo-600">{{ pub.name | truncate(1) }}</span>
                                </div>
                            {{ end }}
                            <div>
                                <p class="font-medium text-gray-900">{{ pub.name }}</p>
                                <p class="text-sm text-gray-500">@{{ pub.slug }}</p>
                            </div>
                        </div>
                        {{ if pub.description != null }}
                            <p class="mt-3 text-sm text-gray-500">{{ pub.description }}</p>
                        {{ end }}
                    </a>
                {{ end }}
            </div>
        {{ end }}
    </div>
</div>
""")
public class HomePage {

    @Autowired private ArticleService articleService;
    @Autowired private PublicationService publicationService;

    private List<RecentEntry> recentEntries;
    private List<Publication> publications;

    @Getter @AllArgsConstructor
    public static class RecentEntry {
        private Article article;
        private String pubSlug;
    }

    public void onGet() {
        List<Article> recentArticles = articleService.findRecent();
        publications = publicationService.findAll();

        Map<Long, Publication> pubMap = new HashMap<>();
        for (Publication pub : publications) {
            pubMap.put(pub.getId(), pub);
        }

        recentEntries = new ArrayList<>();
        for (Article article : recentArticles) {
            Publication pub = pubMap.get(article.getPublicationId());
            recentEntries.add(new RecentEntry(article, pub != null ? pub.getSlug() : null));
        }
    }
}
