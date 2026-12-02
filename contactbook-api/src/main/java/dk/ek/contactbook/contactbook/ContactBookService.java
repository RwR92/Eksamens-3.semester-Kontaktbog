package dk.ek.contactbook.contactbook;

import jakarta.transaction.Transactional;
import org.hibernate.loader.ast.internal.CollectionLoaderNamedQuery;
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
        // Mangler refactoring; burde måske kalde dto-metode
        Contact contact = Contact.create(
                request.name(),
                request.email(),
                request.phoneNumber(),
                request.address());
        contactRepository.save(contact);
    }

    void delete(Long id){
        contactRepository.deleteById(id);
    }

    public List<ContactResponse> getAll(){
        List<ContactResponse> responses = new ArrayList<>();

        for(Contact contact : contactRepository.findAllByOrderByNameAsc()){
            responses.add(ContactResponse.from(contact));
        }
        return responses;
    }
}
