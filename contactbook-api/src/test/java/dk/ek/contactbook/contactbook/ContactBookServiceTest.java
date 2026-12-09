package dk.ek.contactbook.contactbook;

import dk.ek.contactbook.tag.Tag;
import dk.ek.contactbook.tag.TagRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContactBookServiceTest {

    @Mock
    private ContactRepository contactRepository;

    @Mock
    TagRepository tagRepository;

    @Mock
    private Contact contact;

    @InjectMocks
    private ContactBookService service;





    @Test
    void getAll_returnsContactsFromRepository(){
        when(contactRepository.findAllByOrderByNameAsc()).thenReturn(List.of(
                Contact.create("Anna Jensen", "anna@eksempel.dk", "20112233", null),
                Contact.create("Bo Nielsen", "bo@eksempel.dk", "31445566", null)
        ));

        List<ContactResponse> result = service.getAll();

        assertEquals(2, result.size());
        assertEquals("Anna Jensen", result.get(0).name());
        assertEquals("31445566", result.get(1).phoneNumber());
    }

    @Test
    void create_withValidDetailsDoesNotThrowException(){
        // Valid contact request
        ContactRequest requestValid = new ContactRequest("Nicklas", "example@mail.com", "12345678", "placeTown");
        Assertions.assertDoesNotThrow(
                () -> service.create(requestValid)
        );
    }

    @Test
    void create_withInvalidDetailsThrowsException(){
        // Invalid contact request: Name is required
        ContactRequest requestInvalid = new ContactRequest("", "example@mail.com", "12345678", "placeTown");

        IllegalArgumentException exception =
                Assertions.assertThrows(
                        IllegalArgumentException.class,() -> service.create(requestInvalid)
                );

        Assertions.assertEquals("Name is required",exception.getMessage());
    }

    @Test
    void delete_removesContactFromRepository(){
        service.delete(1L);

        verify(contactRepository).deleteById(1L);
    }

    @Test
    void edit_shouldUpdateContactWithValuesFromRequest(){
        Long id = 1L;
        ContactRequest request = new ContactRequest("John Doe", "john@example.com", "2912931", "HomeVej"
        );
        when(contactRepository.getReferenceById(id)).thenReturn(contact);

        service.edit(request, id);

        verify(contactRepository).getReferenceById(id);
        verify(contact).updateDetails(
                "John Doe",
                "john@example.com",
                "2912931",
                "HomeVej"
        );
    }

    @Test
    void addTag_putsTheTagOnTheContact() {
        Contact contact = Contact.create("Anna Jensen", "anna@eksempel.dk", "20112233", null);
        when(contactRepository.findById(1L)).thenReturn(Optional.of(contact));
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
        when(contactRepository.findById(1L)).thenReturn(Optional.of(contact));
        when(tagRepository.findById(3L)).thenReturn(Optional.of(work));

        ContactResponse result = service.removeTag(1L, 3L);

        assertTrue(result.tags().isEmpty());
    }

}