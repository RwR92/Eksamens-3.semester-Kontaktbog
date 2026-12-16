package dk.ek.contactbook.tag;

import jakarta.persistence.*;

@Entity
@Table(name = "color_codes")
class ColorCode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String hexCode;

    protected ColorCode(){

    }

    private ColorCode(Long id, String hexCode){
        this.id = id;
        this.hexCode = hexCode;
    }

    static ColorCode create(Long id, String hexCode){
        return new ColorCode(id, hexCode);
    }

    String getHexCode(){
        return hexCode;
    }
}
