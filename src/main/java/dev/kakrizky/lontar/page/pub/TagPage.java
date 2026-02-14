package dev.kakrizky.lontar.page.pub;

import candi.auth.core.annotation.Public;
import candi.runtime.Page;
import candi.runtime.PathVariable;
import candi.runtime.Template;
import candi.web.seo.Seo;
import candi.web.seo.SeoField;
import candi.web.seo.SeoRole;
import dev.kakrizky.lontar.entity.Article;
import dev.kakrizky.lontar.entity.ArticleStatus;
import dev.kakrizky.lontar.entity.Publication;
import dev.kakrizky.lontar.entity.Tag;
import dev.kakrizky.lontar.service.ArticleService;
import dev.kakrizky.lontar.service.PublicationService;
import dev.kakrizky.lontar.service.TagService;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

@Getter @Setter
@Page(value = "/@{slug}/tag/{tagSlug}", layout = "public")
@Public
@Seo(type = "website")
@Template("""
{{ if publication == null }}
    <div class="max-w-4xl mx-auto px-4 py-16 text-center">
        <h1 class="text-2xl font-bold text-gray-900">Not Found</h1>
    </div>
{{ else }}
    <div class="max-w-4xl mx-auto px-4 py-12">
        <div class="mb-8">
            <a href="/@{{ slug }}" class="text-sm text-indigo-600 hover:text-indigo-800 mb-2 inline-block">{{ publication.name }}</a>
            <h1 class="text-3xl font-bold text-gray-900">
                {{ if tag != null }}
                    Articles tagged "{{ tag.name }}"
                {{ else }}
                    Tag Not Found
                {{ end }}
            </h1>
        </div>

        {{ if articles | length == 0 }}
            <p class="text-gray-500">No articles found with this tag.</p>
        {{ else }}
            <div class="space-y-8">
                {{ for article in articles }}
                    <article class="group">
                        <h2 class="text-xl font-bold text-gray-900 group-hover:text-indigo-600 mb-2">
                            <a href="/@{{ slug }}/{{ article.slug }}">{{ article.title }}</a>
                        </h2>
                        {{ if article.summary != null }}
                            <p class="text-gray-500 mb-2">{{ article.summary }}</p>
                        {{ end }}
                        <time class="text-sm text-gray-400">{{ article.publishedAt | date("MMM d, yyyy") }}</time>
                    </article>
                {{ end }}
            </div>
        {{ end }}
    </div>
{{ end }}
""")
public class TagPage {

    @Autowired private PublicationService publicationService;
    @Autowired private ArticleService articleService;
    @Autowired private TagService tagService;

    @PathVariable @Setter private String slug;
    @PathVariable @Setter private String tagSlug;

    private Publication publication;
    private Tag tag;
    private List<Article> articles = List.of();

    @SeoField(SeoRole.TITLE) private String seoTitle;

    public void onGet() {
        publication = publicationService.findBySlug(slug).orElse(null);
        if (publication == null) return;

        tag = tagService.findBySlug(publication.getId(), tagSlug).orElse(null);
        if (tag == null) return;

        seoTitle = "Tag: " + tag.getName() + " | " + publication.getName();

        // Find published articles with this tag
        articles = articleService.findPublished(publication.getId()).stream()
                .filter(a -> a.getTags().stream().anyMatch(t -> t.getId().equals(tag.getId())))
                .collect(Collectors.toList());
    }
}
