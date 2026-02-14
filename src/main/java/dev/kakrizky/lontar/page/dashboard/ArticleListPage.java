package dev.kakrizky.lontar.page.dashboard;

import candi.auth.core.annotation.Protected;
import candi.data.querybind.QueryBind;
import candi.data.querybind.QueryBindResult;
import candi.data.querybind.QueryResult;
import candi.runtime.Page;
import candi.runtime.Template;
import dev.kakrizky.lontar.entity.Article;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Page(value = "/dashboard/articles", layout = "dashboard")
@Protected(loginUrl = "/login")
@QueryBind(entity = Article.class, searchFields = {"title", "summary"}, defaultPageSize = 20, defaultSort = "createdAt", defaultDirection = "desc")
@Template("""
<div class="flex items-center justify-between mb-6">
    <h1 class="text-2xl font-bold text-gray-900">Articles</h1>
    <a href="/dashboard/articles/new"
       class="inline-flex items-center px-4 py-2 bg-indigo-600 text-white text-sm font-medium rounded-md hover:bg-indigo-700">
        New Article
    </a>
</div>

<div class="bg-white rounded-lg border border-gray-200 p-4 mb-6">
    <form method="GET" class="flex flex-wrap gap-4 items-end">
        <div class="flex-1 min-w-[200px]">
            <label class="block text-sm font-medium text-gray-700 mb-1">Search</label>
            <input type="text" name="search" value="{{ articles.activeFilters["search"] ?? "" }}"
                   placeholder="Search articles..."
                   class="w-full border border-gray-300 rounded-md px-3 py-2 text-sm">
        </div>
        <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">Status</label>
            <select name="status" class="border border-gray-300 rounded-md px-3 py-2 text-sm">
                <option value="">All</option>
                <option value="DRAFT">Draft</option>
                <option value="PUBLISHED">Published</option>
                <option value="ARCHIVED">Archived</option>
            </select>
        </div>
        <button type="submit"
                class="px-4 py-2 bg-gray-100 text-gray-700 text-sm font-medium rounded-md hover:bg-gray-200">
            Filter
        </button>
    </form>
</div>

{{ if articles.isEmpty() }}
    <div class="text-center py-12 bg-white rounded-lg border border-gray-200">
        <p class="text-gray-500 mb-4">No articles found.</p>
        <a href="/dashboard/articles/new" class="text-indigo-600 hover:text-indigo-800 font-medium">Create your first article</a>
    </div>
{{ else }}
    <div class="bg-white rounded-lg border border-gray-200 overflow-hidden">
        <table class="min-w-full divide-y divide-gray-200">
            <thead class="bg-gray-50">
                <tr>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Title</th>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Status</th>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase">Created</th>
                    <th class="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase">Actions</th>
                </tr>
            </thead>
            <tbody class="divide-y divide-gray-200">
                {{ for article in articles.content }}
                <tr class="hover:bg-gray-50">
                    <td class="px-6 py-4">
                        <a href="/dashboard/articles/{{ article.id }}" class="text-sm font-medium text-gray-900 hover:text-indigo-600">
                            {{ article.title }}
                        </a>
                    </td>
                    <td class="px-6 py-4">
                        {{ if article.status.name() == "PUBLISHED" }}
                            {{ widget "cnd-badge" label="Published" variant="success" }}
                        {{ else if article.status.name() == "DRAFT" }}
                            {{ widget "cnd-badge" label="Draft" variant="warning" }}
                        {{ else }}
                            {{ widget "cnd-badge" label="Archived" variant="danger" }}
                        {{ end }}
                    </td>
                    <td class="px-6 py-4 text-sm text-gray-500">{{ article.createdAt | date("MMM d, yyyy") }}</td>
                    <td class="px-6 py-4 text-right">
                        <a href="/dashboard/articles/{{ article.id }}" class="text-sm text-indigo-600 hover:text-indigo-800">Edit</a>
                    </td>
                </tr>
                {{ end }}
            </tbody>
        </table>
    </div>

    {{ if articles.totalPages > 1 }}
        {{ widget "cnd-pagination" currentPage=articles.page totalPages=articles.totalPages baseUrl="/dashboard/articles" paramName="page" }}
    {{ end }}
{{ end }}
""")
public class ArticleListPage {

    @QueryResult
    private QueryBindResult<Article> articles;
}
