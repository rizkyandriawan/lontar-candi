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
import dev.kakrizky.lontar.entity.Tag;
import dev.kakrizky.lontar.service.ArticleService;
import dev.kakrizky.lontar.service.PublicationService;
import dev.kakrizky.lontar.service.TagService;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Getter @Setter
@Page(value = "/@{slug}", layout = "public")
@Public
@Seo(type = "website")
@Template("""
{{ if publication == null }}
    <div class="max-w-4xl mx-auto px-4 py-16 text-center">
        <h1 class="text-2xl font-bold text-gray-900 mb-2">Publication Not Found</h1>
        <p class="text-gray-500">The publication you're looking for doesn't exist.</p>
        <a href="/" class="mt-4 inline-block text-indigo-600 hover:text-indigo-800">Back to Home</a>
    </div>
{{ else }}
    <div class="max-w-4xl mx-auto px-4 py-12">
        <div class="text-center mb-12 pb-8 border-b border-gray-100">
            {{ if publication.logoUrl != null }}
                <img src="{{ publication.logoUrl }}" alt="{{ publication.name }}" class="w-20 h-20 rounded-full mx-auto mb-4">
            {{ end }}
            <h1 class="text-3xl font-bold text-gray-900 mb-2">{{ publication.name }}</h1>
            {{ if publication.description != null }}
                <p class="text-gray-500 max-w-xl mx-auto">{{ publication.description }}</p>
            {{ end }}
        </div>

        {{ if tags | length > 0 }}
            <div class="flex flex-wrap gap-2 mb-8">
                {{ for tag in tags }}
                    <a href="/@{{ slug }}/tag/{{ tag.slug }}"
                       class="text-sm px-3 py-1 rounded-full bg-gray-100 text-gray-600 hover:bg-gray-200">
                        {{ tag.name }}
                    </a>
                {{ end }}
            </div>
        {{ end }}

        {{ if articles | length == 0 }}
            <div class="text-center py-12 text-gray-500">
                No published articles yet.
            </div>
        {{ else }}
            <div class="space-y-8">
                {{ for article in articles }}
                    <article class="group">
                        {{ if article.coverImageUrl != null }}
                            <a href="/@{{ slug }}/{{ article.slug }}">
                                <img src="{{ article.coverImageUrl }}" alt="{{ article.title }}"
                                     class="w-full h-48 object-cover rounded-lg mb-4">
                            </a>
                        {{ end }}
                        <h2 class="text-xl font-bold text-gray-900 group-hover:text-indigo-600 mb-2">
                            <a href="/@{{ slug }}/{{ article.slug }}">{{ article.title }}</a>
                        </h2>
                        {{ if article.summary != null }}
                            <p class="text-gray-500 mb-3">{{ article.summary }}</p>
                        {{ end }}
                        <div class="flex items-center space-x-4 text-sm text-gray-400">
                            <time>{{ article.publishedAt | date("MMM d, yyyy") }}</time>
                            {{ if article.tags | length > 0 }}
                                <div class="flex gap-2">
                                    {{ for tag in article.tags }}
                                        <span class="text-indigo-500">{{ tag.name }}</span>
                                    {{ end }}
                                </div>
                            {{ end }}
                        </div>
                    </article>
                {{ end }}
            </div>
        {{ end }}
    </div>
{{ end }}
""")
public class PublicationPage {

    @Autowired private PublicationService publicationService;
    @Autowired private ArticleService articleService;
    @Autowired private TagService tagService;

    @PathVariable @Setter private String slug;

    private Publication publication;
    private List<Article> articles;
    private List<Tag> tags;

    @SeoField(SeoRole.TITLE) private String seoTitle;
    @SeoField(SeoRole.DESCRIPTION) private String seoDescription;

    public void onGet() {
        publication = publicationService.findBySlug(slug).orElse(null);
        if (publication != null) {
            articles = articleService.findPublished(publication.getId());
            tags = tagService.findByPublication(publication.getId());
            seoTitle = publication.getName();
            seoDescription = publication.getDescription();
        }
    }
}
