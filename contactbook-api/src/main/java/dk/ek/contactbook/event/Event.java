package dk.ek.contactbook.event;


import jakarta.persistence.*;
import java.time.LocalDateTime;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;


    @Entity
    @Table(name = "events")
    class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)    
    private Long id;
    @Column(nullable = false)
    private String title;
    
    private String description;
    
    @Column(nullable = false)
    private LocalDateTime startTime;
    @Column(nullable = false)
    private LocalDateTime endTime;

    // Kontakter der deltager i begivenhed. Kun id gemmes
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "event_id", nullable = false)
    @OrderBy("id")
    private Set<EventContact> contacts = new HashSet<>();

    Event(String title, String description, LocalDateTime startTime, LocalDateTime endTime) {
        this.title = title;
        this.description = description;
        this.startTime = startTime;
        this.endTime = endTime;
    }
    
    
    void updateDetails(
        String title,
        String description,
        LocalDateTime startTime,
        LocalDateTime endTime
    ){
        this.title=title;
        this.description=description;
        this.startTime=startTime;
        this.endTime=endTime;
    }

    void replaceContacts(Collection<Long> contactIds) {
        contacts.removeIf(contact -> !contactIds.contains(contact.getContactId()));
        for (Long contactId : contactIds) {
            boolean alreadyAdded = contacts.stream()
                    .anyMatch(contact -> contact.getContactId().equals(contactId));
            if (!alreadyAdded) {
                contacts.add(new EventContact(contactId));
            }
        }
    }

    Set<EventContact> getContacts() {
        return Set.copyOf(contacts);
    }

    protected Event() {
    }
    
        
    Long getId() {
        return id;
    }

     String getTitle() {
        return title;
    }

     void setTitle(String title) {
        this.title = title;
    }

     String getDescription() {
        return description;
    }

     void setDescription(String description) {
        this.description = description;
    }

     LocalDateTime getStartTime() {
        return startTime;
    }

     void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

     LocalDateTime getEndTime() {
        return endTime;
    }

     void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
}
