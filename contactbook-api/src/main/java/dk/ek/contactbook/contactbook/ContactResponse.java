package dk.ek.contactbook.contactbook;

import java.util.Comparator;
import java.util.List;

public record ContactResponse(Long id, String name, String email, String phoneNumber, String address, List<TagResponse> tags) {

    static ContactResponse from(Contact contact){
        List<TagResponse> tags = contact.getTags().stream().
                map(TagResponse::from).sorted(Comparator.comparing(TagResponse::name)).toList();

        return new ContactResponse(contact.getId(), contact.getName(), contact.getEmail(), contact.getPhoneNumber(), contact.getAddress(), tags);
    }
}
