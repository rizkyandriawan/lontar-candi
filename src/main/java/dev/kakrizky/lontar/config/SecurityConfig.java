package dev.kakrizky.lontar.config;

import candi.auth.classic.ClassicCandiAuthService;
import candi.auth.classic.ClassicUserDetailsService;
import candi.auth.core.CandiAuthService;
import candi.auth.core.CandiUserProvider;
import candi.auth.social.CandiOAuth2UserService;
import candi.auth.social.SocialAuthProperties;
import candi.auth.social.SocialUserMapper;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;

/**
 * Unified security config for Lontar.
 * Replaces both candi-auth-classic and candi-auth-social auto-configurations
 * to avoid conflicting SecurityFilterChain beans.
 */
@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(SocialAuthProperties.class)
public class SecurityConfig {

    // --- Classic auth beans ---

    @Bean
    public PasswordEncoder candiPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService candiUserDetailsService(CandiUserProvider userProvider) {
        return new ClassicUserDetailsService(userProvider);
    }

    @Bean
    public DaoAuthenticationProvider candiAuthenticationProvider(
            UserDetailsService userDetailsService, PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public AuthenticationManager candiAuthenticationManager(
            AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public CandiAuthService candiAuthService(AuthenticationManager authenticationManager) {
        return new ClassicCandiAuthService(authenticationManager);
    }

    // --- Social auth beans ---

    @Bean
    public CandiOAuth2UserService candiOAuth2UserService(SocialUserMapper userMapper) {
        return new CandiOAuth2UserService(userMapper);
    }

    // --- Single SecurityFilterChain ---

    @Bean
    public SecurityFilterChain lontarSecurityFilterChain(
            HttpSecurity http,
            SocialAuthProperties socialProps,
            CandiOAuth2UserService oAuth2UserService) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()
                )
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/api/**")
                );

        // Enable OAuth2 if we have real Google credentials
        if (socialProps.getProviders() != null && !socialProps.getProviders().isEmpty()) {
            boolean hasRealCredentials = socialProps.getProviders().values().stream()
                    .anyMatch(p -> p.getClientId() != null
                            && !p.getClientId().isBlank()
                            && !"placeholder".equals(p.getClientId()));

            if (hasRealCredentials) {
                http.oauth2Login(oauth2 -> oauth2
                        .userInfoEndpoint(userInfo -> userInfo
                                .userService(oAuth2UserService)
                        )
                        .defaultSuccessUrl("/dashboard", true)
                        .failureHandler(new SimpleUrlAuthenticationFailureHandler(
                                socialProps.getFailureUrl()))
                );
            }
        }

        return http.build();
    }
}
