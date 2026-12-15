package dk.ek.contactbook.tag;

record TagResponse(Long id, String name, String colorCode) {

    static TagResponse from(Tag tag) {
        return new TagResponse(tag.getId(), tag.getName(), tag.getColorCode());
    }
}
