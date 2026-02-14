package dev.kakrizky.lontar.service;

import dev.kakrizky.lontar.entity.Publication;
import dev.kakrizky.lontar.repository.PublicationRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PublicationService {

    private final PublicationRepository publicationRepository;

    public PublicationService(PublicationRepository publicationRepository) {
        this.publicationRepository = publicationRepository;
    }

    public Optional<Publication> findBySlug(String slug) {
        return publicationRepository.findBySlug(slug);
    }

    public Optional<Publication> findByOwnerId(Long ownerId) {
        return publicationRepository.findByOwnerId(ownerId);
    }

    public Publication save(Publication publication) {
        return publicationRepository.save(publication);
    }

    public List<Publication> findAll() {
        return publicationRepository.findAllByOrderByCreatedAtDesc();
    }
}
