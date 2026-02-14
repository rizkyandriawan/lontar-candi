package dev.kakrizky.lontar.service;

import candi.auth.core.CandiUser;
import candi.auth.core.CandiUserProvider;
import dev.kakrizky.lontar.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class LontarUserProvider implements CandiUserProvider {

    private final UserRepository userRepository;

    public LontarUserProvider(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public CandiUser findByUsername(String username) {
        return userRepository.findByEmail(username).orElse(null);
    }

    @Override
    public CandiUser findById(Object id) {
        if (id instanceof Long longId) {
            return userRepository.findById(longId).orElse(null);
        }
        if (id instanceof String strId) {
            return userRepository.findById(Long.parseLong(strId)).orElse(null);
        }
        return null;
    }
}
