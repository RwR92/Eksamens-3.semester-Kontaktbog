package dk.ek.contactbook.contactbook;

import java.util.Comparator;
import java.util.List;

record ContactResponse(Long id, String name, String email, String phoneNumber, String address, List<TagResponse> tags) {

    static ContactResponse from(Contact contact){
        List<TagResponse> tags = contact.getTags().stream().
                map(TagResponse::from).sorted(Comparator.comparing(TagResponse::name)).toList();

        String photoUrl = contact.getPhotoFileName() == null
                ? null
                : "/api/contact-book/" + contact.getId() + "/photo?v=" + contact.getPhotoFileName();

        return new ContactResponse(contact.getId(), contact.getName(), contact.getEmail(), contact.getPhoneNumber(), contact.getAddress(), tags);
    }
}
