package dk.ek.contactbook.contactbook;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContactBookServiceTest {

    @Mock
    ContactRepository repository;

    @Mock
    ContactBookController controller;

    @InjectMocks
    ContactBookService service;


}