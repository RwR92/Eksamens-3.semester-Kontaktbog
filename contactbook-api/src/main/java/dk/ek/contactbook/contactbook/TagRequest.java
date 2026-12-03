package dk.ek.contactbook.contactbook;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record TagRequest(@NotBlank @Size(max = Tag.NAME_MAX_LENGTH) String name) {}
