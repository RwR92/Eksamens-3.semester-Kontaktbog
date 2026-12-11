package dk.ek.contactbook.contactbook;

import dk.ek.contactbook.common.exception.NotFoundException;
import dk.ek.contactbook.tag.TagApi;
import dk.ek.contactbook.tag.TagInfo;
import jakarta.transaction.Transactional;
<<<<<<< HEAD

=======
>>>>>>> 14890dc18a742e5ba19e4ee8c9a1cf256add3551
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Transactional
class ContactBookService {

    private final ContactRepository contactRepository;
    private final TagApi tagApi;

    ContactBookService(ContactRepository contactRepository, TagApi tagApi) {
        this.contactRepository = contactRepository;
        this.tagApi = tagApi;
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
            responses.add(toResponse(contact));
        }

        return responses;
    }

    ContactResponse addTag(Long contactId, AddContactTagRequest request) {
        Contact contact = findContact(contactId);

        // nick-refactor: Should throw exception if not found
        TagInfo tag = tagApi.getTag(request.tagId());

        contact.addTag(tag.id());
        //return ContactResponse.from(contact);
        return toResponse(contact);
    }

    ContactResponse removeTag(Long contactId, Long tagId){
        Contact contact = findContact(contactId);
        contact.removeTag(tagId);
        return toResponse(contact);
    }

    /*ContactResponse removeTag(Long contactId, Long tagId) {
        Contact contact = findContact(contactId);
        Tag tag = tagApi.getTag(tagId);

        contact.removeTag(tag);
        return ContactResponse.from(contact); refactor

    } */

    Contact findContact(Long id) {
        Optional<Contact> result = contactRepository.findById(id);

        if (result.isEmpty()) {
            throw new NotFoundException("Contact was not found: " + id);
        }
        return result.get();
    }

    /*Tag findTag(Long id) {
        Optional<Tag> result = tagRepository.findById(id);

        if (result.isEmpty()) {
            throw new NotFoundException("Tag was not found: " + id);
        }
        return result.get();
    } */

    // refactor: Burde måske laves en mapperklasse, evt. også handling af andre dele, se Osmans "toResponse"
    private ContactResponse toResponse(Contact contact){
        //return new ContactResponse(contact.getId(), contact.getName(), contact.getEmail(), contact.getPhoneNumber(), contact.getAddress(), contact.getTags())
        List<Long> tagIds = new ArrayList<>();

        for(ContactTag tag : contact.getTags()){
            tagIds.add(tag.getTagId());
        }

        Map<Long, TagInfo> tags = tagApi.findTags(tagIds);

        List<ContactTagResponse> contactTagResponseList = new ArrayList<>();

        for(ContactTag contactTag : contact.getTags()){
            TagInfo tagInfo = tags.get(contactTag.getTagId());

            contactTagResponseList.add(new ContactTagResponse(
                    contactTag.getTagId(), tagInfo.name()));
        }
        return new ContactResponse(
                contact.getId(), contact.getName(), contact.getEmail(), contact.getPhoneNumber(), contact.getAddress(), contactTagResponseList);
    }
}
