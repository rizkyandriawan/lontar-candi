package dev.kakrizky.lontar.repository;

import dev.kakrizky.lontar.entity.LontarUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<LontarUser, Long> {
    Optional<LontarUser> findByEmail(String email);
    Optional<LontarUser> findByProviderAndProviderId(String provider, String providerId);
    long count();
}
