package dev.kakrizky.lontar.page.setup;

import candi.auth.core.annotation.Public;
import candi.runtime.*;
import dev.kakrizky.lontar.entity.LontarUser;
import dev.kakrizky.lontar.entity.Publication;
import dev.kakrizky.lontar.repository.PublicationRepository;
import dev.kakrizky.lontar.repository.UserRepository;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

@Getter @Setter
@Page(value = "/setup", layout = "auth")
@Public
@Template("""
<div class="bg-white rounded-lg shadow-sm border border-gray-200 p-8">
    <div class="text-center mb-6">
        <h1 class="text-2xl font-bold text-gray-900">Welcome to Lontar</h1>
        <p class="text-sm text-gray-500 mt-1">Create your admin account to get started</p>
    </div>

    {{ if error != null }}
        {{ widget "cnd-alert" type="danger" message=error }}
    {{ end }}

    {{ if done }}
        {{ widget "cnd-alert" type="success" message="Admin account created! You can now sign in." }}
        <div class="mt-4 text-center">
            <a href="/login" class="text-indigo-600 hover:text-indigo-800 font-medium">Go to Login</a>
        </div>
    {{ else }}
        <form method="POST" class="space-y-4">
            <input type="hidden" name="{{ _csrfParam }}" value="{{ _csrfToken }}">

            {{ widget "cnd-input" name="email" type="email" label="Email" required=true placeholder="admin@example.com" }}
            {{ widget "cnd-input" name="displayName" type="text" label="Display Name" required=true placeholder="Admin" }}
            {{ widget "cnd-input" name="password" type="password" label="Password" required=true }}
            {{ widget "cnd-input" name="confirmPassword" type="password" label="Confirm Password" required=true }}

            <button type="submit"
                    class="w-full bg-indigo-600 text-white py-2 px-4 rounded-md hover:bg-indigo-700 font-medium">
                Create Admin Account
            </button>
        </form>
    {{ end }}
</div>
""")
public class SetupPage {

    @Autowired private UserRepository userRepository;
    @Autowired private PublicationRepository publicationRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private RequestContext ctx;

    private String error;
    private Boolean done;

    public void init() {
        // If admin already exists, redirect to login
        if (userRepository.count() > 0) {
            // We can't redirect from init, so we'll show a message
        }
    }

    public void onGet() {
        if (userRepository.count() > 0) {
            done = true;
            error = null;
        }
    }

    @Post
    public ActionResult create() {
        if (userRepository.count() > 0) {
            error = "Admin account already exists.";
            return ActionResult.render();
        }

        String email = ctx.form("email");
        String displayName = ctx.form("displayName");
        String password = ctx.form("password");
        String confirmPassword = ctx.form("confirmPassword");

        if (email == null || email.isBlank()) {
            error = "Email is required.";
            return ActionResult.render();
        }
        if (password == null || password.length() < 6) {
            error = "Password must be at least 6 characters.";
            return ActionResult.render();
        }
        if (!password.equals(confirmPassword)) {
            error = "Passwords do not match.";
            return ActionResult.render();
        }

        LontarUser admin = new LontarUser();
        admin.setEmail(email);
        admin.setDisplayName(displayName);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setProvider("local");
        admin.setRole("ADMIN");
        admin = userRepository.save(admin);

        // Create admin's publication
        Publication pub = new Publication();
        pub.setOwnerId((Long) admin.getId());
        pub.setSlug("admin");
        pub.setName(displayName + "'s Blog");
        publicationRepository.save(pub);

        done = true;
        return ActionResult.render();
    }
}
