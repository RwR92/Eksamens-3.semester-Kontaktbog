package dk.ek.contactbook.tag;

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

    @Column(unique = true, nullable = false)
    private String colorCode;

//    @Column(name = "user_id", nullable = false)
//    private Long userId;

    protected Tag() {
    }

    private Tag(String name, String colorCode) {
        this.name = validName(name);
        this.colorCode = colorCode;
    }

    static Tag create(String name, String colorCode) {
        return new Tag(name, colorCode);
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

    Long getId() {return id;}

    String getName() {
        return name;
    }

    String getColorCode(){
        return colorCode;
    }
}
