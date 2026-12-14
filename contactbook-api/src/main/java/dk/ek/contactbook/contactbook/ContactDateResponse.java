package dk.ek.contactbook.contactbook;

import java.time.LocalDate;

record ContactDateResponse(Long id, String label, LocalDate date) {
}
