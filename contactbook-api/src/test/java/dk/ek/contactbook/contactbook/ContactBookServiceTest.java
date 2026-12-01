package dk.ek.contactbook.contactbook;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;

@ExtendWith(MockitoExtension.class)
class ContactBookServiceTest {

    @Mock
    private ContactRepository repository;

    @Mock
    private ContactBookController controller;

    @InjectMocks
    private ContactBookService service;

    private final Contact contact = Contact.create("Nicklas", "example@mail.com", "12345678", "placeTown");

    @Test
    void creatingContactWithValidDetailsSucceed(){

    }
}