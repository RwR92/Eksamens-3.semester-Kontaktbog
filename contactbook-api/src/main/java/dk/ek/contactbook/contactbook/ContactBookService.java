package dk.ek.contactbook.contactbook;

import dk.ek.contactbook.common.exception.NotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
class ContactBookService {

    final ContactRepository contactRepository;
    private final TagRepository tagRepository;

    ContactBookService(ContactRepository contactRepository, TagRepository tagRepository) {
        this.contactRepository = contactRepository;
        this.tagRepository = tagRepository;
    }

    void create(ContactRequest request){

    }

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
