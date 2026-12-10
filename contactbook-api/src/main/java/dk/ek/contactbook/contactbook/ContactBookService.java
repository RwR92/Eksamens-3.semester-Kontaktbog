package dk.ek.contactbook.contactbook;

import dk.ek.contactbook.common.exception.NotFoundException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.core.io.Resource;
import org.hibernate.loader.ast.internal.CollectionLoaderNamedQuery;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
class ContactBookService {

    private final ContactRepository contactRepository;
    private final TagRepository tagRepository;
    private final PhotoStorage photoStorage;

    ContactBookService(ContactRepository contactRepository, TagRepository tagRepository, PhotoStorage photoStorage) {
        this.contactRepository = contactRepository;
        this.tagRepository = tagRepository;
        this.photoStorage = photoStorage;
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

    // Gemmer det nye billede og sletter det gamle, så kontakten kun har ét
    ContactResponse uploadPhoto(Long contactId, MultipartFile file) {
        Contact contact = findContact(contactId);
        String oldFile = contact.getPhotoFileName();

        contact.changePhoto(photoStorage.store(contactId, file));

        if (oldFile != null) {
            photoStorage.delete(oldFile);
        }
        return ContactResponse.from(contact);
    }

    @Transactional(readOnly = true)
    Resource getPhoto(Long contactId) {
        Contact contact = findContact(contactId);
        if (contact.getPhotoFileName() == null) {
            throw new NotFoundException("Kontakten har intet billede");
        }
        return photoStorage.load(contact.getPhotoFileName());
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
