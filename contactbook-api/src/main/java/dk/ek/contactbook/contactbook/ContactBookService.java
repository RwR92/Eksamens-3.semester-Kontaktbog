package dk.ek.contactbook.contactbook;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
@Transactional
class ContactBookService {

    private final ContactRepository contactRepository;

    ContactBookService(ContactRepository contactRepository){
        this.contactRepository = contactRepository;
    }

    void create(ContactRequest request){

    }
}
