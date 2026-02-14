package dev.kakrizky.lontar.widget;

import candi.runtime.Template;
import candi.runtime.Widget;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Widget
@Template("""
<div class="fixed bottom-4 right-4 z-50">
    <button onclick="document.getElementById('view-source-modal').classList.toggle('hidden')"
            class="bg-gray-900 text-white px-4 py-2 rounded-full text-sm font-medium shadow-lg hover:bg-gray-800">
        View Source
    </button>
</div>

<div id="view-source-modal" class="hidden fixed inset-0 z-50 overflow-auto bg-black/50 flex items-center justify-center p-4">
    <div class="bg-white rounded-lg shadow-xl w-full max-w-4xl max-h-[80vh] overflow-auto">
        <div class="flex items-center justify-between px-6 py-4 border-b border-gray-200">
            <h2 class="text-lg font-bold text-gray-900">{{ pageName }}.java</h2>
            <button onclick="document.getElementById('view-source-modal').classList.add('hidden')"
                    class="text-gray-400 hover:text-gray-600 text-2xl leading-none">&times;</button>
        </div>
        <pre class="p-6 text-sm overflow-x-auto"><code class="language-java">{{ source }}</code></pre>
    </div>
</div>
""")
public class ViewSourceWidget {
    private String pageName;
    private String source;
}
