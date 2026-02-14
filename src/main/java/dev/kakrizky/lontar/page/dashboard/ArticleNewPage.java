package dev.kakrizky.lontar.page.dashboard;

import candi.auth.core.annotation.Protected;
import candi.runtime.*;
import dev.kakrizky.lontar.config.TenantContext;
import dev.kakrizky.lontar.entity.ArticleStatus;
import dev.kakrizky.lontar.entity.Publication;
import dev.kakrizky.lontar.service.ArticleService;
import dev.kakrizky.lontar.service.TagService;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.List;

@Getter @Setter
@Page(value = "/dashboard/articles/new", layout = "dashboard")
@Protected(loginUrl = "/login")
@Template("""
<div class="mb-6">
    <h1 class="text-2xl font-bold text-gray-900">New Article</h1>
</div>

{{ if error != null }}
    {{ widget "cnd-alert" type="danger" message=error }}
{{ end }}

<form method="POST" enctype="multipart/form-data" class="bg-white rounded-lg border border-gray-200 p-6 space-y-6">
    <input type="hidden" name="{{ _csrfParam }}" value="{{ _csrfToken }}">

    {{ widget "cnd-input" name="title" type="text" label="Title" required=true placeholder="Enter article title" }}

    <div>
        <label class="block text-sm font-medium text-gray-700 mb-1">Content</label>
        <textarea name="content" rows="16"
                  class="w-full border border-gray-300 rounded-md px-3 py-2 text-sm font-mono"
                  placeholder="Write your article in HTML or Markdown..."></textarea>
    </div>

    <div>
        <label class="block text-sm font-medium text-gray-700 mb-1">Summary</label>
        <textarea name="summary" rows="3"
                  class="w-full border border-gray-300 rounded-md px-3 py-2 text-sm"
                  placeholder="Brief summary for previews and SEO..."></textarea>
    </div>

    <div>
        <label class="block text-sm font-medium text-gray-700 mb-1">Cover Image</label>
        <input type="file" name="coverImage" accept="image/png,image/jpeg,image/webp"
               class="block w-full text-sm text-gray-500 file:mr-4 file:py-2 file:px-4 file:rounded-md file:border-0 file:text-sm file:font-medium file:bg-indigo-50 file:text-indigo-700 hover:file:bg-indigo-100">
    </div>

    <div>
        <label class="block text-sm font-medium text-gray-700 mb-1">Tags</label>
        <input type="text" name="tags" placeholder="Comma-separated tags"
               class="w-full border border-gray-300 rounded-md px-3 py-2 text-sm">
    </div>

    {{ widget "cnd-select" name="status" label="Status" options=statusOptions selected="DRAFT" }}

    <div class="flex justify-end space-x-3">
        <a href="/dashboard/articles"
           class="px-4 py-2 border border-gray-300 rounded-md text-sm font-medium text-gray-700 hover:bg-gray-50">
            Cancel
        </a>
        <button type="submit"
                class="px-4 py-2 bg-indigo-600 text-white rounded-md text-sm font-medium hover:bg-indigo-700">
            Create Article
        </button>
    </div>
</form>
""")
public class ArticleNewPage {

    @Autowired private ArticleService articleService;
    @Autowired private RequestContext ctx;
    @Autowired private dev.kakrizky.lontar.service.LocalStorageService storageService;

    private String error;
    private List<String> statusOptions = List.of("DRAFT", "PUBLISHED");

    @Post
    public ActionResult create() {
        Publication pub = TenantContext.get();
        if (pub == null) {
            error = "No publication found.";
            return ActionResult.render();
        }

        String title = ctx.form("title");
        if (title == null || title.isBlank()) {
            error = "Title is required.";
            return ActionResult.render();
        }

        String content = ctx.form("content");
        String summary = ctx.form("summary");
        String status = ctx.form("status");
        String tagsRaw = ctx.form("tags");
        List<String> tagNames = tagsRaw != null && !tagsRaw.isBlank()
                ? Arrays.asList(tagsRaw.split(","))
                : List.of();

        // Handle cover image upload
        String coverImageUrl = null;
        try {
            var multipart = ctx.raw();
            var file = ((org.springframework.web.multipart.MultipartHttpServletRequest) multipart)
                    .getFile("coverImage");
            if (file != null && !file.isEmpty()) {
                coverImageUrl = storageService.store(file, "covers");
            }
        } catch (Exception e) {
            // No file or not multipart — that's fine
        }

        ArticleStatus articleStatus = "PUBLISHED".equals(status)
                ? ArticleStatus.PUBLISHED : ArticleStatus.DRAFT;

        articleService.create(pub.getId(), title, content, summary, coverImageUrl,
                articleStatus, tagNames);

        return ActionResult.redirect("/dashboard/articles");
    }
}
