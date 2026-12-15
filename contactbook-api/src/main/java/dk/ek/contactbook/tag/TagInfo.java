package dk.ek.contactbook.tag;

// What other features may know about tags
public record TagInfo(
        Long id,
        String name,
        String colorCode) {
}
