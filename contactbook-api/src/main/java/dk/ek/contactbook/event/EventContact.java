package dk.ek.contactbook.event;

import jakarta.persistence.*;

@Entity
@Table(name = "event_contacts", uniqueConstraints = @UniqueConstraint(columnNames = {"event_id", "contact_id"}))
class EventContact {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "contact_id", nullable = false)
    private Long contactId;

    protected EventContact() {}

    EventContact(Long contactId){
        this.contactId = contactId;
    }

    Long getContactId() {
        return contactId;
    }
}
