package dev.kakrizky.lontar.service;

import dev.kakrizky.lontar.entity.Tag;
import dev.kakrizky.lontar.repository.TagRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TagService {

    private final TagRepository tagRepository;

    public TagService(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    public List<Tag> findByPublication(Long publicationId) {
        return tagRepository.findByPublicationId(publicationId);
    }

    public Optional<Tag> findBySlug(Long publicationId, String slug) {
        return tagRepository.findByPublicationIdAndSlug(publicationId, slug);
    }

    public Tag create(Long publicationId, String name) {
        Tag tag = new Tag();
        tag.setPublicationId(publicationId);
        tag.setName(name);
        tag.setSlug(slugify(name));
        return tagRepository.save(tag);
    }

    public void delete(Long id) {
        tagRepository.deleteById(id);
    }

    private String slugify(String input) {
        if (input == null) return "";
        return input.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
    }
}
