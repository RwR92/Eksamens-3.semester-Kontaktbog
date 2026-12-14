package dk.ek.contactbook.contactbook;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

record AddContactDateRequest(
        @NotBlank String label,
        @NotNull LocalDate date
) {
}
