package dev.kakrizky.lontar.page.dashboard;

import candi.auth.core.CandiAuthService;
import candi.auth.core.CandiUser;
import candi.auth.core.annotation.Protected;
import candi.runtime.*;
import dev.kakrizky.lontar.entity.LontarUser;
import dev.kakrizky.lontar.repository.UserRepository;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;

@Getter @Setter
@Page(value = "/dashboard/account", layout = "dashboard")
@Protected(loginUrl = "/login")
@Template("""
<div class="mb-6">
    <h1 class="text-2xl font-bold text-gray-900">Account</h1>
</div>

{{ if success != null }}
    {{ widget "cnd-alert" type="success" message=success }}
{{ end }}
{{ if error != null }}
    {{ widget "cnd-alert" type="danger" message=error }}
{{ end }}

<div class="bg-white rounded-lg border border-gray-200 p-6 space-y-6">
    <div class="flex items-center space-x-4">
        {{ if user.avatar != null }}
            <img src="{{ user.avatar }}" alt="Avatar" class="w-16 h-16 rounded-full">
        {{ else }}
            <div class="w-16 h-16 rounded-full bg-indigo-100 flex items-center justify-center">
                <span class="text-xl font-bold text-indigo-600">{{ user.displayName | truncate(1) }}</span>
            </div>
        {{ end }}
        <div>
            <p class="text-lg font-medium text-gray-900">{{ user.displayName }}</p>
            <p class="text-sm text-gray-500">{{ user.email }}</p>
            <p class="text-xs text-gray-400 mt-1">Provider: {{ provider }}</p>
        </div>
    </div>

    {{ if isLocal }}
        <hr class="border-gray-200">
        <form method="POST" class="space-y-4">
            <input type="hidden" name="{{ _csrfParam }}" value="{{ _csrfToken }}">
            <h2 class="text-lg font-semibold text-gray-900">Update Profile</h2>
            {{ widget "cnd-input" name="displayName" type="text" label="Display Name" value=user.displayName }}
            <div class="flex justify-end">
                <button type="submit"
                        class="px-4 py-2 bg-indigo-600 text-white rounded-md text-sm font-medium hover:bg-indigo-700">
                    Save
                </button>
            </div>
        </form>
    {{ end }}
</div>
""")
public class AccountPage {

    @Autowired private CandiAuthService authService;
    @Autowired private UserRepository userRepository;
    @Autowired private RequestContext ctx;

    private CandiUser user;
    private String provider;
    private Boolean isLocal;
    private String success;
    private String error;

    public void onGet() {
        loadUser();
    }

    @Post
    public ActionResult save() {
        loadUser();
        if (user instanceof LontarUser lu) {
            lu.setDisplayName(ctx.form("displayName"));
            userRepository.save(lu);
            success = "Profile updated.";
            user = lu;
        }
        return ActionResult.render();
    }

    private void loadUser() {
        user = authService.getCurrentUser();
        if (user instanceof LontarUser lu) {
            provider = lu.getProvider();
            isLocal = "local".equals(provider);
        }
    }
}
