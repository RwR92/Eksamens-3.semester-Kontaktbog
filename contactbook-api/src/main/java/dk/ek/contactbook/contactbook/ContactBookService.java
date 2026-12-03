package dk.ek.contactbook.contactbook;

import dk.ek.contactbook.common.exception.NotFoundException;
import jakarta.transaction.Transactional;
import org.hibernate.loader.ast.internal.CollectionLoaderNamedQuery;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
class ContactBookService {

    private final ContactRepository contactRepository;
    private final TagRepository tagRepository;

    ContactBookService(ContactRepository contactRepository, TagRepository tagRepository) {
        this.contactRepository = contactRepository;
        this.tagRepository = tagRepository;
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

    void edit(ContactRequest request, Long id){
        Contact contact = contactRepository.getReferenceById(id);

        contact.updateDetails(
                request.name(),
                request.email(),
                request.phoneNumber(),
                request.address()
        );
    }

    void delete(Long id){
        contactRepository.deleteById(id);
    }

    @Transactional
    List<ContactResponse> getAll(){
        List<ContactResponse> responses = new ArrayList<>();

        for(Contact contact : contactRepository.findAllByOrderByNameAsc()){
            responses.add(ContactResponse.from(contact));
        }
        return responses;
    }

    ContactResponse addTag(Long contactId, Long tagId) {
        Contact contact = findContact(contactId);
        Tag tag = findTag(tagId);

        contact.addTag(tag);
        return ContactResponse.from(contact);
    }

    ContactResponse removeTag(Long contactId, Long tagId) {
        Contact contact = findContact(contactId);
        Tag tag = findTag(tagId);

        contact.removeTag(tag);
        return ContactResponse.from(contact);
    }

    Contact findContact(Long id) {
        Optional<Contact> result = contactRepository.findById(id);

        if (result.isEmpty()) {
            throw new NotFoundException("Contact was not found: " + id);
        }
        return result.get();
    }

    Tag findTag(Long id) {
        Optional<Tag> result = tagRepository.findById(id);

        if (result.isEmpty()) {
            throw new NotFoundException("Tag was not found: " + id);
        }
        return result.get();
    }
}
