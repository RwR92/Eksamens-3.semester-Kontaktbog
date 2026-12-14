package dk.ek.contactbook.contactbook;

import dk.ek.contactbook.common.exception.InvalidInputException;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "contact_dates")
class ContactDate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String label;

    @Column(nullable = false)
    private LocalDate date;

    protected ContactDate() {
    }

    ContactDate(String label, LocalDate date) {
        if (label == null || label.isBlank()) {
            throw new InvalidInputException("Datoen skal have et navn");
        }
        if (date == null) {
            throw new InvalidInputException("Vælg en dato");
        }

        this.label = label.trim();
        this.date = date;
    }

    Long getId() {
        return id;
    }

    String getLabel() {
        return label;
    }

    LocalDate getDate() {
        return date;
    }

}
