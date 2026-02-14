package dev.kakrizky.lontar.page.layout;

import candi.runtime.Layout;
import candi.runtime.Template;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Layout
@Template("""
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Lontar</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <script src="https://unpkg.com/htmx.org@2.0.4"></script>
    {{ stack "head" }}
</head>
<body class="bg-white min-h-screen">
    <nav class="border-b border-gray-100">
        <div class="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8">
            <div class="flex justify-between h-14">
                <div class="flex items-center">
                    <a href="/" class="text-lg font-bold text-gray-900">Lontar</a>
                </div>
                <div class="flex items-center space-x-4">
                    <a href="/login" class="text-sm text-gray-600 hover:text-gray-900">Sign in</a>
                </div>
            </div>
        </div>
    </nav>

    <main>
        {{ content }}
    </main>

    <footer class="border-t border-gray-100 mt-16">
        <div class="max-w-4xl mx-auto px-4 py-8 text-center text-sm text-gray-400">
            Powered by <a href="https://github.com/nicholasgasior/candi" class="text-indigo-500 hover:text-indigo-700">Candi</a>
        </div>
    </footer>

    {{ stack "scripts" }}
</body>
</html>
""")
public class PublicLayout {
}
