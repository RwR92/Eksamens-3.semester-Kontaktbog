package dk.ek.contactbook.contactbook;

import dk.ek.contactbook.common.exception.ConflictException;
import dk.ek.contactbook.common.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
class TagService {

    private final TagRepository tagRepository;

    TagService(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    @Transactional(readOnly = true)
    List<TagResponse> getAll() {
        List<TagResponse> responses = new ArrayList<>();

        for (Tag tag : tagRepository.findAllByOrderByNameAsc()) {
            responses.add(TagResponse.from(tag));
        }
        return responses;
    }

    TagResponse create(TagRequest request) {
        requireNameIsFree(request.name());

        Tag tag = Tag.create(request.name());

        return TagResponse.from(tagRepository.save(tag));
    }

    // No save() needed: the tag is managed, so JPA writes the new name on commit
    TagResponse rename(Long id, TagRequest request) {
        Tag tag = findTag(id);

        // Only check for duplicates if the name actually changes
        if (!tag.getName().equalsIgnoreCase(request.name().trim())) {
            requireNameIsFree(request.name());
        }

        tag.rename(request.name());
        return TagResponse.from(tag);
    }

    void delete(Long id) {
        Tag tag = findTag(id);
        tagRepository.removeFromAllContacts(id);
        tagRepository.delete(tag);
    }

    private void requireNameIsFree(String name) {
        if (tagRepository.existsByNameIgnoreCase(name.trim())) {
            throw new ConflictException("A tag with this name already exists");
        }
    }

    private Tag findTag(Long id) {
        Optional<Tag> result = tagRepository.findById(id);

        if (result.isEmpty()) {
            throw new NotFoundException("Tag was not found: " + id);
        }

        return result.get();
    }
}