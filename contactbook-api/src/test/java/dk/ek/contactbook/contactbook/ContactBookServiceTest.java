package dk.ek.contactbook.contactbook;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContactBookServiceTest {

    @Mock
    ContactRepository repository;

    @Mock
    ContactBookController controller;

    @InjectMocks
    ContactBookService service;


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

}