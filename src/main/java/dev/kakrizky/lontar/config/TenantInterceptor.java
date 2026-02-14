package dev.kakrizky.lontar.config;

import candi.auth.core.CandiAuthService;
import candi.auth.core.CandiUser;
import dev.kakrizky.lontar.entity.LontarUser;
import dev.kakrizky.lontar.entity.Publication;
import dev.kakrizky.lontar.repository.PublicationRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class TenantInterceptor implements HandlerInterceptor {

    private final CandiAuthService authService;
    private final PublicationRepository publicationRepository;

    public TenantInterceptor(CandiAuthService authService,
                              PublicationRepository publicationRepository) {
        this.authService = authService;
        this.publicationRepository = publicationRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) {
        if (authService.isAuthenticated()) {
            CandiUser user = authService.getCurrentUser();
            if (user instanceof LontarUser lontarUser) {
                publicationRepository.findByOwnerId((Long) lontarUser.getId())
                        .ifPresent(TenantContext::set);
            }
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        TenantContext.clear();
    }
}
