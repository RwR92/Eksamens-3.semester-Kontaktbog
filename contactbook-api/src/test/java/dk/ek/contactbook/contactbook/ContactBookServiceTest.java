package dk.ek.contactbook.contactbook;

import dk.ek.contactbook.tag.TagApi;
import dk.ek.contactbook.tag.TagInfo;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContactBookServiceTest {

    @Mock
    private ContactRepository contactRepository;

    @Mock
    TagApi tagApi;
    //TagRepository tagRepository;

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
        // Forhindrer mocken returnerer 'null' fra save så toResponse ikke crasher
        when(contactRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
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
        Contact anna = Contact.create("Anna Jensen", "anna@eksempel.dk", "20112233", null);
        when(contactRepository.findById(1L)).thenReturn(Optional.of(anna));

        service.delete(1L);

        verify(contactRepository).delete(anna);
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
        Long contactId = 1L;
        Contact contact = Contact.create("Anna Jensen", "anna@eksempel.dk", "20112233", null);
        ReflectionTestUtils.setField(contact, "id", contactId);
        AddContactTagRequest request = new AddContactTagRequest(10L);
        Long tagId = request.tagId();

        TagInfo tagInfo = new TagInfo(tagId, "Arbejde", "#32cd32");

        when(contactRepository.findById(contactId)).thenReturn(Optional.of(contact));
        when(tagApi.getTag(tagId)).thenReturn(tagInfo);
        when(tagApi.findTags(List.of(tagId))).thenReturn(Map.of(tagId, tagInfo));

        ContactResponse response = service.addTag(contactId, request);

        assertThat(contact.getTags())
                .extracting(ContactTag::getTagId)
                .containsExactly(tagId);

        assertThat(response.id()).isEqualTo(contactId);
        assertThat(response.name()).isEqualTo("Anna Jensen");
        assertThat(response.email()).isEqualTo("anna@eksempel.dk");
        assertThat(response.tags()).containsExactly(new ContactTagResponse(tagId, "Arbejde", "#32cd32"));

        verify(tagApi).getTag(tagId);
        verify(tagApi).findTags(List.of(tagId));
    }

    /*@Test nick-refactor: fix denne test
    void removeTag_takesTheTagOffTheContact() {
        Contact contact = Contact.create("Anna Jensen", "anna@eksempel.dk", "20112233", null);
        Tag work = Tag.create("Arbejde");
        contact.addTag(work);
        when(contactRepository.findById(1L)).thenReturn(Optional.of(contact));
        when(tagRepository.findById(3L)).thenReturn(Optional.of(work));

        ContactResponse result = service.removeTag(1L, 3L);

        assertTrue(result.tags().isEmpty());
    } */

    void addDate_putsTheDateOnTheContact(){
        Long contactId = 1L;
        Contact contact = Contact.create("Anna Jensen", "anna@eksempel.dk","20112233", null);
        ReflectionTestUtils.setField(contact,"id", contactId);
        LocalDate date = LocalDate.of(1990,12,15);
        AddContactDateRequest request = new AddContactDateRequest("Fødselsdag", date);

        when(contactRepository.findById(contactId)).thenReturn(Optional.of(contact));

        ContactResponse response = service.addDate(contactId, request);

        assertThat(contact.getDates())
                .extracting(ContactDate::getLabel)
                .containsExactly("Fødselsdag");

        assertThat(response.id()).isEqualTo(contactId);
        assertThat(response.dates()).hasSize(1);
        assertThat(response.dates().get(0).label()).isEqualTo("Fødselsdag");
        assertThat(response.dates().get(0).date()).isEqualTo(date);

        verify(contactRepository).flush();

    }
}