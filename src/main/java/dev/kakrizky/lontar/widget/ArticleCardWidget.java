package dev.kakrizky.lontar.widget;

import candi.runtime.Template;
import candi.runtime.Widget;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Widget
@Template("""
<article class="bg-white rounded-lg border border-gray-200 overflow-hidden hover:shadow-md transition-shadow">
    {{ if coverImageUrl != null }}
        <img src="{{ coverImageUrl }}" alt="{{ title }}" class="w-full h-48 object-cover">
    {{ end }}
    <div class="p-5">
        <h3 class="text-lg font-bold text-gray-900 mb-2">
            <a href="{{ url }}" class="hover:text-indigo-600">{{ title }}</a>
        </h3>
        {{ if summary != null }}
            <p class="text-sm text-gray-500 mb-3">{{ summary }}</p>
        {{ end }}
        {{ if date != null }}
            <time class="text-xs text-gray-400">{{ date }}</time>
        {{ end }}
    </div>
</article>
""")
public class ArticleCardWidget {
    private String title;
    private String summary;
    private String coverImageUrl;
    private String url;
    private String date;
}
