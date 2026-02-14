package dev.kakrizky.lontar.page.layout;

import candi.auth.core.CandiAuthService;
import candi.auth.core.CandiUser;
import candi.runtime.Layout;
import candi.runtime.Template;
import dev.kakrizky.lontar.config.TenantContext;
import dev.kakrizky.lontar.entity.Publication;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;

@Getter @Setter
@Layout
@Template("""
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard | Lontar</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <script src="https://unpkg.com/htmx.org@2.0.4"></script>
    {{ stack "head" }}
</head>
<body class="bg-gray-50 min-h-screen">
    <nav class="bg-white border-b border-gray-200">
        <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
            <div class="flex justify-between h-14">
                <div class="flex items-center space-x-8">
                    <a href="/dashboard" class="text-lg font-bold text-gray-900">Lontar</a>
                    <div class="hidden sm:flex space-x-4">
                        <a href="/dashboard" class="text-sm text-gray-600 hover:text-gray-900 px-3 py-2 rounded-md">Dashboard</a>
                        <a href="/dashboard/articles" class="text-sm text-gray-600 hover:text-gray-900 px-3 py-2 rounded-md">Articles</a>
                        <a href="/dashboard/tags" class="text-sm text-gray-600 hover:text-gray-900 px-3 py-2 rounded-md">Tags</a>
                        <a href="/dashboard/analytics" class="text-sm text-gray-600 hover:text-gray-900 px-3 py-2 rounded-md">Analytics</a>
                        <a href="/dashboard/settings" class="text-sm text-gray-600 hover:text-gray-900 px-3 py-2 rounded-md">Settings</a>
                    </div>
                </div>
                <div class="flex items-center space-x-4">
                    {{ if publication != null }}
                        <a href="/@{{ publication.slug }}" class="text-sm text-indigo-600 hover:text-indigo-800" target="_blank">View Blog</a>
                    {{ end }}
                    <span class="text-sm text-gray-500">{{ currentUser?.displayName }}</span>
                    <a href="/logout" class="text-sm text-gray-400 hover:text-gray-600">Sign out</a>
                </div>
            </div>
        </div>
    </nav>

    <main class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {{ content }}
    </main>

    {{ stack "scripts" }}
</body>
</html>
""")
public class DashboardLayout {

    @Autowired
    private CandiAuthService authService;

    private CandiUser currentUser;
    private Publication publication;

    public void init() {
        currentUser = authService.getCurrentUser();
        publication = TenantContext.get();
    }
}
