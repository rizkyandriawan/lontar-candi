package dev.kakrizky.lontar.page.auth;

import candi.auth.core.CandiAuthService;
import candi.auth.core.annotation.Public;
import candi.runtime.Page;
import candi.runtime.Template;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;

@Getter @Setter
@Page(value = "/logout")
@Public
@Template("""
<meta http-equiv="refresh" content="0;url=/login">
<p>Logging out...</p>
""")
public class LogoutPage {

    @Autowired private CandiAuthService authService;

    public void init() {
        authService.logout();
    }
}
