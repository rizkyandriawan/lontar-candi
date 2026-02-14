package dev.kakrizky.lontar.page.dashboard;

import candi.auth.core.annotation.Protected;
import candi.runtime.*;
import dev.kakrizky.lontar.service.ArticleService;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;

@Getter @Setter
@Page(value = "/dashboard/articles/{id}/delete", layout = "dashboard")
@Protected(loginUrl = "/login")
@Template("""
<p>Deleting...</p>
""")
public class ArticleDeletePage {

    @Autowired private ArticleService articleService;
    @Autowired private RequestContext ctx;

    @PathVariable @Setter private String id;

    @Post
    public ActionResult delete() {
        try {
            articleService.delete(Long.parseLong(id));
        } catch (Exception e) {
            // ignore
        }
        return ActionResult.redirect("/dashboard/articles");
    }
}
