package dk.ek.contactbook.contactbook;

import jakarta.validation.constraints.NotNull;

record RemoveContactTagRequest(
        @NotNull
        Long id) {
}
