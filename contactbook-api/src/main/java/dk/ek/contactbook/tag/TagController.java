package dk.ek.contactbook.tag;

import dk.ek.contactbook.tag.TagRequest;
import dk.ek.contactbook.tag.TagResponse;
import dk.ek.contactbook.tag.TagService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
class TagController {

    private final TagService tagService;

    TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping
    List<TagResponse> getAll() {
        return tagService.getAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    TagResponse create(@Valid @RequestBody TagRequest request) {
        return tagService.create(request);
    }

    @PutMapping("/{id}")
    TagResponse rename(@PathVariable Long id, @Valid @RequestBody TagRequest request) {
        return tagService.rename(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) {
        tagService.delete(id);
    }

    @GetMapping("/{id}")
    TagResponse findById(@PathVariable Long id){
        return tagService.findById(id);
    }

}
