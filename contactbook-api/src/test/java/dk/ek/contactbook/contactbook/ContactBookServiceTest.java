package dk.ek.contactbook.contactbook;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContactBookServiceTest {

    @Mock
    private ContactRepository repository;

    @Mock
    TagRepository tagRepository;

    @Mock
    private ContactBookController controller;

    @InjectMocks
    private ContactBookService service;

    // Valid contact request
    private final ContactRequest requestValid = new ContactRequest("Nicklas", "example@mail.com", "12345678", "placeTown");

    // Invalid contact request: Name is required
    private final ContactRequest requestInvalid = new ContactRequest("", "example@mail.com", "12345678", "placeTown");

    @Test
    void getAll_returnsContactsFromRepository(){
        when(repository.findAllByOrderByNameAsc()).thenReturn(List.of(
                Contact.create("Anna Jensen", "anna@eksempel.dk", "20112233", null),
                Contact.create("Bo Nielsen", "bo@eksempel.dk", "31445566", null)
        ));

        List<ContactResponse> result = service.getAll();

        assertEquals(2, result.size());
        assertEquals("Anna Jensen", result.get(0).name());
        assertEquals("31445566", result.get(1).phoneNumber());
    }

    @Test
    void creatingContactObjectWithValidDetailsSucceed(){
        Assertions.assertDoesNotThrow(
                () -> service.create(requestValid)
        );
    }

    @Test
    void creatingContactObjectWithInvalidDetailsThrowException(){
        IllegalArgumentException exception =
                Assertions.assertThrows(
                        IllegalArgumentException.class,() -> service.create(requestInvalid)
                );

        Assertions.assertEquals("Name is required",exception.getMessage());
    }

    @Test
    void delete_removesContactFromRepository(){
        service.delete(1L);

        verify(repository).deleteById(1L);
    }
    @Test
    void addTag_putsTheTagOnTheContact() {
        Contact contact = Contact.create("Anna Jensen", "anna@eksempel.dk", "20112233", null);
        when(repository.findById(1L)).thenReturn(Optional.of(contact));
        when(tagRepository.findById(3L)).thenReturn(Optional.of(Tag.create("Arbejde")));

        ContactResponse result = service.addTag(1L, 3L);

        assertEquals(1, result.tags().size());
        assertEquals("Arbejde", result.tags().get(0).name());
    }

    @Test
    void removeTag_takesTheTagOffTheContact() {
        Contact contact = Contact.create("Anna Jensen", "anna@eksempel.dk", "20112233", null);
        Tag work = Tag.create("Arbejde");
        contact.addTag(work);
        when(repository.findById(1L)).thenReturn(Optional.of(contact));
        when(tagRepository.findById(3L)).thenReturn(Optional.of(work));

        ContactResponse result = service.removeTag(1L, 3L);

        assertTrue(result.tags().isEmpty());
    }

}