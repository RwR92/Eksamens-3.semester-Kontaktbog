package dk.ek.contactbook.contactbook;

record TagResponse(Long id, String name) {

    static TagResponse from(Tag tag) {
        return new TagResponse(tag.getId(), tag.getName());
    }
}
