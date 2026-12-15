package dk.ek.contactbook.contactbook;

import dk.ek.contactbook.common.exception.NotFoundException;
import dk.ek.contactbook.tag.TagApi;
import dk.ek.contactbook.tag.TagInfo;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Service
@Transactional
class ContactBookService implements ContactBookApi {

    private final ContactRepository contactRepository;
    private final TagApi tagApi;
    private final PhotoStorage photoStorage;

    ContactBookService(ContactRepository contactRepository, TagApi tagApi, PhotoStorage photoStorage) {
        this.contactRepository = contactRepository;
        this.photoStorage = photoStorage;
        this.tagApi = tagApi;
    }

    ContactResponse create(ContactRequest request){
        // Mangler refactoring; burde måske kalde dto-metode
        Contact contact = Contact.create(
                request.name(),
                request.email(),
                request.phoneNumber(),
                request.address());
        return toResponse(contactRepository.save(contact));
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
        Contact contact = findContact(id);
        if (contact.getPhotoFileName() != null) {
            photoStorage.delete(contact.getPhotoFileName());
        }

        contactRepository.delete(contact);
    }

    @Transactional(readOnly = true)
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

    ContactResponse addDate(Long contactId, AddContactDateRequest request){
        Contact contact = findContact(contactId);
        contact.addDate(request.label(), request.date());

        contact = contactRepository.save(contact);
        contactRepository.flush();

        return toResponse(contact);
    }

    ContactResponse removeDate(Long contactId, Long dateId){
        Contact contact = findContact(contactId);
        contact.removeDate(dateId);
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

    // Gemmer det nye billede og sletter det gamle, så kontakten kun har ét
    ContactResponse uploadPhoto(Long contactId, MultipartFile file) {
        Contact contact = findContact(contactId);
        String oldFile = contact.getPhotoFileName();

        contact.changePhoto(photoStorage.store(contactId, file));

        if (oldFile != null) {
            photoStorage.delete(oldFile);
        }
        return toResponse(contact);
    }

    @Transactional(readOnly = true)
    Resource getPhoto(Long contactId) {
        Contact contact = findContact(contactId);
        if (contact.getPhotoFileName() == null) {
            throw new NotFoundException("Kontakten har intet billede");
        }
        return photoStorage.load(contact.getPhotoFileName());
    }

    ContactResponse removePhoto(Long contactId) {
        Contact contact = findContact(contactId);
        if (contact.getPhotoFileName() != null) {
            photoStorage.delete(contact.getPhotoFileName());
            contact.changePhoto(null);
        }
        return toResponse(contact);
    }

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
                    contactTag.getTagId(), tagInfo.name(), tagInfo.colorCode()));
        }

        String photoUrl = photoUrl(contact);

        List<ContactDateResponse> dates = new ArrayList<>();
        for(ContactDate date : contact.getDates()){
            dates.add(new ContactDateResponse(date.getId(), date.getLabel(), date.getDate()));
        }
        return new ContactResponse(
                contact.getId(), contact.getName(), contact.getEmail(), contact.getPhoneNumber(),
                contact.getAddress(), contactTagResponseList, photoUrl, dates);
    }

    @Override
    @Transactional(readOnly = true)
    public ContactInfo getContact(Long contactId) {
        return toInfo(findContact(contactId));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, ContactInfo> findContacts(Collection<Long> contactIds) {
        Map<Long, ContactInfo> result = new HashMap<>();
        for (Contact contact : contactRepository.findAllById(contactIds)) {
            result.put(contact.getId(), toInfo(contact));
        }
        return result;
    }

    private ContactInfo toInfo(Contact contact) {
        return new ContactInfo(contact.getId(), contact.getName(), photoUrl(contact));
    }

    // URL'en til billedet, eller null hvis kontakten intet har.
    // ?v=... gør URL'en ny ved hvert nyt billede, så browseren ikke viser det gamle fra cache.
    private String photoUrl(Contact contact) {
        return contact.getPhotoFileName() == null
                ? null
                : "/api/contact-book/" + contact.getId() + "/photo?v=" + contact.getPhotoFileName();
    }

}
