package dev.kakrizky.lontar.page.dashboard;

import candi.auth.core.annotation.Protected;
import candi.runtime.*;
import dev.kakrizky.lontar.config.TenantContext;
import dev.kakrizky.lontar.entity.Article;
import dev.kakrizky.lontar.entity.ArticleStatus;
import dev.kakrizky.lontar.entity.Publication;
import dev.kakrizky.lontar.entity.Tag;
import dev.kakrizky.lontar.service.ArticleService;
import dev.kakrizky.lontar.service.LocalStorageService;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Getter @Setter
@Page(value = "/dashboard/articles/{id}", layout = "dashboard")
@Protected(loginUrl = "/login")
@Template("""
{{ if article == null }}
    {{ widget "cnd-alert" type="danger" message="Article not found." }}
{{ else }}
    <div class="flex items-center justify-between mb-6">
        <h1 class="text-2xl font-bold text-gray-900">Edit Article</h1>
        <form method="POST" action="/dashboard/articles/{{ article.id }}/delete"
              onsubmit="return confirm('Delete this article?')">
            <input type="hidden" name="{{ _csrfParam }}" value="{{ _csrfToken }}">
            <input type="hidden" name="_action" value="delete">
            <button type="submit" class="text-sm text-red-600 hover:text-red-800">Delete</button>
        </form>
    </div>

    {{ if error != null }}
        {{ widget "cnd-alert" type="danger" message=error }}
    {{ end }}
    {{ if success != null }}
        {{ widget "cnd-alert" type="success" message=success }}
    {{ end }}

    <form method="POST" enctype="multipart/form-data" class="bg-white rounded-lg border border-gray-200 p-6 space-y-6">
        <input type="hidden" name="{{ _csrfParam }}" value="{{ _csrfToken }}">

        {{ widget "cnd-input" name="title" type="text" label="Title" required=true value=article.title }}

        <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">Content</label>
            <textarea name="content" rows="16"
                      class="w-full border border-gray-300 rounded-md px-3 py-2 text-sm font-mono">{{ article.content }}</textarea>
        </div>

        <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">Summary</label>
            <textarea name="summary" rows="3"
                      class="w-full border border-gray-300 rounded-md px-3 py-2 text-sm">{{ article.summary }}</textarea>
        </div>

        <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">Cover Image</label>
            {{ if article.coverImageUrl != null }}
                <div class="mb-2">
                    <img src="{{ article.coverImageUrl }}" alt="Cover" class="h-32 rounded-md object-cover">
                </div>
            {{ end }}
            <input type="file" name="coverImage" accept="image/png,image/jpeg,image/webp"
                   class="block w-full text-sm text-gray-500 file:mr-4 file:py-2 file:px-4 file:rounded-md file:border-0 file:text-sm file:font-medium file:bg-indigo-50 file:text-indigo-700 hover:file:bg-indigo-100">
        </div>

        <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">Tags</label>
            <input type="text" name="tags" value="{{ currentTags }}"
                   placeholder="Comma-separated tags"
                   class="w-full border border-gray-300 rounded-md px-3 py-2 text-sm">
        </div>

        {{ widget "cnd-select" name="status" label="Status" options=statusOptions selected=article.status.name() }}

        <div class="flex justify-end space-x-3">
            <a href="/dashboard/articles"
               class="px-4 py-2 border border-gray-300 rounded-md text-sm font-medium text-gray-700 hover:bg-gray-50">
                Cancel
            </a>
            <button type="submit"
                    class="px-4 py-2 bg-indigo-600 text-white rounded-md text-sm font-medium hover:bg-indigo-700">
                Save Changes
            </button>
        </div>
    </form>
{{ end }}
""")
public class ArticleEditPage {

    @Autowired private ArticleService articleService;
    @Autowired private LocalStorageService storageService;
    @Autowired private RequestContext ctx;

    @PathVariable @Setter private String id;

    private Article article;
    private String currentTags;
    private String error;
    private String success;
    private List<String> statusOptions = List.of("DRAFT", "PUBLISHED", "ARCHIVED");

    public void onGet() {
        loadArticle();
    }

    @Post
    public ActionResult update() {
        loadArticle();
        if (article == null) {
            error = "Article not found.";
            return ActionResult.render();
        }

        String title = ctx.form("title");
        String content = ctx.form("content");
        String summary = ctx.form("summary");
        String status = ctx.form("status");
        String tagsRaw = ctx.form("tags");
        List<String> tagNames = tagsRaw != null && !tagsRaw.isBlank()
                ? Arrays.asList(tagsRaw.split(","))
                : List.of();

        String coverImageUrl = null;
        try {
            var file = ((org.springframework.web.multipart.MultipartHttpServletRequest) ctx.raw())
                    .getFile("coverImage");
            if (file != null && !file.isEmpty()) {
                coverImageUrl = storageService.store(file, "covers");
            }
        } catch (Exception e) {
            // ignore
        }

        ArticleStatus articleStatus = ArticleStatus.valueOf(status);
        article = articleService.update(article, title, content, summary, coverImageUrl,
                articleStatus, tagNames);
        currentTags = article.getTags().stream()
                .map(Tag::getName).collect(Collectors.joining(", "));
        success = "Article saved.";
        return ActionResult.render();
    }

    @Delete
    public ActionResult delete() {
        loadArticle();
        if (article != null) {
            articleService.delete(article.getId());
        }
        return ActionResult.redirect("/dashboard/articles");
    }

    private void loadArticle() {
        try {
            article = articleService.findById(Long.parseLong(id)).orElse(null);
            if (article != null) {
                currentTags = article.getTags().stream()
                        .map(Tag::getName).collect(Collectors.joining(", "));
            }
        } catch (NumberFormatException e) {
            article = null;
        }
    }
}
