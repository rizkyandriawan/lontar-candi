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
<body class="bg-gray-50 min-h-screen flex items-center justify-center">
    <div class="w-full max-w-md mx-auto px-4">
        {{ content }}
    </div>
</body>
</html>
""")
public class AuthLayout {
}
