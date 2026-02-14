package dev.kakrizky.lontar.page.dashboard;

import candi.auth.core.annotation.Protected;
import candi.runtime.*;
import dev.kakrizky.lontar.config.TenantContext;
import dev.kakrizky.lontar.entity.Publication;
import dev.kakrizky.lontar.service.LocalStorageService;
import dev.kakrizky.lontar.service.PublicationService;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;

@Getter @Setter
@Page(value = "/dashboard/settings", layout = "dashboard")
@Protected(loginUrl = "/login")
@Template("""
<div class="mb-6">
    <h1 class="text-2xl font-bold text-gray-900">Publication Settings</h1>
</div>

{{ if publication == null }}
    {{ widget "cnd-alert" type="warning" message="No publication found." }}
{{ else }}
    {{ if error != null }}
        {{ widget "cnd-alert" type="danger" message=error }}
    {{ end }}
    {{ if success != null }}
        {{ widget "cnd-alert" type="success" message=success }}
    {{ end }}

    <form method="POST" enctype="multipart/form-data" class="bg-white rounded-lg border border-gray-200 p-6 space-y-6">
        <input type="hidden" name="{{ _csrfParam }}" value="{{ _csrfToken }}">

        {{ widget "cnd-input" name="name" type="text" label="Publication Name" required=true value=publication.name }}
        {{ widget "cnd-input" name="slug" type="text" label="URL Slug" required=true value=publication.slug }}

        <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">Description</label>
            <textarea name="description" rows="3"
                      class="w-full border border-gray-300 rounded-md px-3 py-2 text-sm">{{ publication.description }}</textarea>
        </div>

        <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">Logo</label>
            {{ if publication.logoUrl != null }}
                <div class="mb-2">
                    <img src="{{ publication.logoUrl }}" alt="Logo" class="h-16 rounded-md">
                </div>
            {{ end }}
            <input type="file" name="logo" accept="image/png,image/jpeg,image/svg+xml"
                   class="block w-full text-sm text-gray-500 file:mr-4 file:py-2 file:px-4 file:rounded-md file:border-0 file:text-sm file:font-medium file:bg-indigo-50 file:text-indigo-700 hover:file:bg-indigo-100">
        </div>

        <div class="bg-gray-50 rounded-md p-4 text-sm text-gray-600">
            <p class="font-medium mb-1">Your publication URL:</p>
            <code class="text-indigo-600">/@{{ publication.slug }}</code>
        </div>

        <div class="flex justify-end">
            <button type="submit"
                    class="px-4 py-2 bg-indigo-600 text-white rounded-md text-sm font-medium hover:bg-indigo-700">
                Save Settings
            </button>
        </div>
    </form>
{{ end }}
""")
public class SettingsPage {

    @Autowired private PublicationService publicationService;
    @Autowired private LocalStorageService storageService;
    @Autowired private RequestContext ctx;

    private Publication publication;
    private String error;
    private String success;

    public void onGet() {
        publication = TenantContext.get();
    }

    @Post
    public ActionResult save() {
        publication = TenantContext.get();
        if (publication == null) {
            error = "No publication found.";
            return ActionResult.render();
        }

        publication.setName(ctx.form("name"));
        publication.setSlug(ctx.form("slug"));
        publication.setDescription(ctx.form("description"));

        try {
            var file = ((org.springframework.web.multipart.MultipartHttpServletRequest) ctx.raw())
                    .getFile("logo");
            if (file != null && !file.isEmpty()) {
                publication.setLogoUrl(storageService.store(file, "logos"));
            }
        } catch (Exception e) {
            // ignore
        }

        publicationService.save(publication);
        success = "Settings saved.";
        return ActionResult.render();
    }
}
