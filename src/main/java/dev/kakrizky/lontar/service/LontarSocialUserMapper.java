package dev.kakrizky.lontar.service;

import candi.auth.core.CandiUser;
import candi.auth.social.SocialUserMapper;
import dev.kakrizky.lontar.entity.LontarUser;
import dev.kakrizky.lontar.entity.Publication;
import dev.kakrizky.lontar.repository.PublicationRepository;
import dev.kakrizky.lontar.repository.UserRepository;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
public class LontarSocialUserMapper implements SocialUserMapper {

    private final UserRepository userRepository;
    private final PublicationRepository publicationRepository;

    public LontarSocialUserMapper(UserRepository userRepository,
                                   PublicationRepository publicationRepository) {
        this.userRepository = userRepository;
        this.publicationRepository = publicationRepository;
    }

    @Override
    public CandiUser mapUser(String provider, OAuth2User oAuth2User) {
        String providerId = oAuth2User.getAttribute("sub"); // Google sub ID
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");
        String avatar = oAuth2User.getAttribute("picture");

        // Find existing user by provider+providerId or email
        LontarUser user = userRepository.findByProviderAndProviderId(provider, providerId)
                .orElseGet(() -> userRepository.findByEmail(email).orElse(null));

        if (user == null) {
            // Create new user
            user = new LontarUser();
            user.setEmail(email);
            user.setProvider(provider);
            user.setProviderId(providerId);
            user.setDisplayName(name);
            user.setAvatarUrl(avatar);
            user.setRole("USER");
            user = userRepository.save(user);

            // Auto-create publication for new user
            createPublication(user);
        } else {
            // Update profile from provider
            user.setDisplayName(name);
            user.setAvatarUrl(avatar);
            if (user.getProviderId() == null) {
                user.setProvider(provider);
                user.setProviderId(providerId);
            }
            user = userRepository.save(user);
        }

        return user;
    }

    private void createPublication(LontarUser user) {
        String slug = slugify(user.getDisplayName());
        // Ensure slug uniqueness
        int suffix = 0;
        String candidate = slug;
        while (publicationRepository.findBySlug(candidate).isPresent()) {
            suffix++;
            candidate = slug + "-" + suffix;
        }

        Publication pub = new Publication();
        pub.setOwnerId((Long) user.getId());
        pub.setSlug(candidate);
        pub.setName(user.getDisplayName() + "'s Blog");
        publicationRepository.save(pub);
    }

    private String slugify(String input) {
        if (input == null) return "blog";
        return input.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
    }
}
