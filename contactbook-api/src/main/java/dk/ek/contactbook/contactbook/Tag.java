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

    @Column(nullable = false, length = NAME_MAX_LENGTH)
    private String name;

    protected Tag() {
    }

    private Tag(String name) {

        if (name == null || name.isBlank())
        {throw new InvalidInputException("Tag requires a name");}

        this.name = name;
    }

    static Tag create(String name) {
        return new Tag(name);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
