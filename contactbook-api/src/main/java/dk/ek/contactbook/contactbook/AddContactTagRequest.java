package dk.ek.contactbook.contactbook;

import jakarta.validation.constraints.NotNull;

record AddContactTagRequest(
        @NotNull
        Long tagId
) {
}
