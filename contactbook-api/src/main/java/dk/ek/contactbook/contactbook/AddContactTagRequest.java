package dk.ek.contactbook.contactbook;

import jakarta.validation.constraints.NotNull;

public record AddContactTagRequest(
        @NotNull
        Long tagId
) {
}
