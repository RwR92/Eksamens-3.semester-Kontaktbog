package dk.ek.contactbook.contactbook;

import jakarta.persistence.*;

@Entity
@Table(name = "contact_tags")
class ContactTag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long tagId;

    protected ContactTag(){
        // Required by JPA
    }

    ContactTag(Long tagId){
        this.tagId = tagId;
    }

    Long getTagId(){
        return tagId;
    }
}
