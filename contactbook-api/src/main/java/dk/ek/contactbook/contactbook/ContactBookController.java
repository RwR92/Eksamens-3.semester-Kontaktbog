package dk.ek.contactbook.contactbook;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/contact-book")
class ContactBookController {

    private final ContactBookService contactBookService;

    ContactBookController(ContactBookService contactBookService){
        this.contactBookService = contactBookService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    void createContact(ContactRequest request){

    }
}
