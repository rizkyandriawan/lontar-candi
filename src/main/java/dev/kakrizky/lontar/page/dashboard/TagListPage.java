package dev.kakrizky.lontar.page.dashboard;

import candi.auth.core.annotation.Protected;
import candi.runtime.*;
import dev.kakrizky.lontar.config.TenantContext;
import dev.kakrizky.lontar.entity.Publication;
import dev.kakrizky.lontar.entity.Tag;
import dev.kakrizky.lontar.service.TagService;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Getter @Setter
@Page(value = "/dashboard/tags", layout = "dashboard")
@Protected(loginUrl = "/login")
@Template("""
<div class="flex items-center justify-between mb-6">
    <h1 class="text-2xl font-bold text-gray-900">Tags</h1>
</div>

{{ if error != null }}
    {{ widget "cnd-alert" type="danger" message=error }}
{{ end }}
{{ if success != null }}
    {{ widget "cnd-alert" type="success" message=success }}
{{ end }}

<div class="bg-white rounded-lg border border-gray-200 p-4 mb-6">
    <form method="POST" class="flex gap-4 items-end">
        <input type="hidden" name="{{ _csrfParam }}" value="{{ _csrfToken }}">
        <div class="flex-1">
            {{ widget "cnd-input" name="name" type="text" label="New Tag" placeholder="Tag name" }}
        </div>
        <button type="submit"
                class="px-4 py-2 bg-indigo-600 text-white text-sm font-medium rounded-md hover:bg-indigo-700">
            Add Tag
        </button>
    </form>
</div>

{{ if tags | length == 0 }}
    <div class="text-center py-8 text-gray-500">No tags yet.</div>
{{ else }}
    <div class="bg-white rounded-lg border border-gray-200 overflow-hidden">
        <table class="min-w-full divide-y divide-gray-200">
            <thead class="bg-gray-50">
                <tr>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Name</th>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Slug</th>
                    <th class="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase">Actions</th>
                </tr>
            </thead>
            <tbody class="divide-y divide-gray-200">
                {{ for tag in tags }}
                <tr class="hover:bg-gray-50">
                    <td class="px-6 py-4 text-sm font-medium text-gray-900">{{ tag.name }}</td>
                    <td class="px-6 py-4 text-sm text-gray-500">{{ tag.slug }}</td>
                    <td class="px-6 py-4 text-right">
                        <form method="POST" class="inline"
                              onsubmit="return confirm('Delete this tag?')">
                            <input type="hidden" name="{{ _csrfParam }}" value="{{ _csrfToken }}">
                            <input type="hidden" name="_action" value="delete">
                            <input type="hidden" name="tagId" value="{{ tag.id }}">
                            <button type="submit" class="text-sm text-red-600 hover:text-red-800">Delete</button>
                        </form>
                    </td>
                </tr>
                {{ end }}
            </tbody>
        </table>
    </div>
{{ end }}
""")
public class TagListPage {

    @Autowired private TagService tagService;
    @Autowired private RequestContext ctx;

    private List<Tag> tags;
    private String error;
    private String success;

    public void onGet() {
        loadTags();
    }

    @Post
    public ActionResult handlePost() {
        Publication pub = TenantContext.get();
        if (pub == null) {
            error = "No publication found.";
            return ActionResult.render();
        }

        String action = ctx.form("_action");
        if ("delete".equals(action)) {
            String tagId = ctx.form("tagId");
            if (tagId != null) {
                tagService.delete(Long.parseLong(tagId));
                success = "Tag deleted.";
            }
        } else {
            String name = ctx.form("name");
            if (name == null || name.isBlank()) {
                error = "Tag name is required.";
            } else {
                tagService.create(pub.getId(), name.trim());
                success = "Tag created.";
            }
        }

        loadTags();
        return ActionResult.render();
    }

    private void loadTags() {
        Publication pub = TenantContext.get();
        if (pub != null) {
            tags = tagService.findByPublication(pub.getId());
        } else {
            tags = List.of();
        }
    }
}
