package dk.ek.contactbook.contactbook;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
class ContactBookService {

    private final ContactRepository contactRepository;

    ContactBookService(ContactRepository contactRepository){
        this.contactRepository = contactRepository;
    }

    void create(ContactRequest request){

    }

    public List<ContactResponse> getAll(){
        List<ContactResponse> responses = new ArrayList<>();

        for(Contact contact : contactRepository.findAllByOrderByNameAsc()){
            responses.add(ContactResponse.from(contact));
        }
        return responses;
    }
}
