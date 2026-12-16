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

    @OneToOne
    private ColorCode colorCode;

//    @Column(name = "user_id", nullable = false)
//    private Long userId;

    protected Tag() {
    }

    private Tag(String name, ColorCode colorCode) {
        this.name = validName(name);
        this.colorCode = validColorCode(colorCode);
    }

    static Tag create(String name, ColorCode colorCode) {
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

    private static ColorCode validColorCode(ColorCode colorCode){
        if(colorCode == null || colorCode.getHexCode().isBlank()){
            throw new InvalidInputException("Tag requires a color");
        }   // hexkode har 7 tegn
        if (colorCode.getHexCode().length() > 7 || !colorCode.getHexCode().startsWith("#")){
            throw new InvalidInputException("Tag must include valid color code");
        }
        return colorCode;
    }

    Long getId() {return id;}

    String getName() {
        return name;
    }

    ColorCode getColorCode(){
        return colorCode;
    }
}
