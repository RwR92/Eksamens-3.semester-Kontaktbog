package dk.ek.contactbook.contactbook;

import dk.ek.contactbook.common.exception.InvalidInputException;
import jakarta.persistence.*;

@Entity
@Table(name = "tags")
class Tag {

    static final int NAME_MAX_LENGTH = 25;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = NAME_MAX_LENGTH)
    private String name;

//    @Column(name = "user_id", nullable = false)
//    private Long userId;

    protected Tag() {
    }

    private Tag(String name) {
        this.name = validName(name);
    }

    static Tag create(String name) {
        return new Tag(name);
    }

    void rename(String newName) {
        this.name = validName(newName);
    }

    private static String validName(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidInputException("Tag requires a name");
        }
        String trimmed = name.trim();
        if (trimmed.length() > NAME_MAX_LENGTH) {
            throw new InvalidInputException("Tag name is too long");
        }
        return trimmed;
    }

    public Long getId() {return id;}

    public String getName() {
        return name;
    }

}
