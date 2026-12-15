package dk.ek.contactbook.contactbook;

import dk.ek.contactbook.tag.TagInfo;
// import dk.ek.contactbook.tag.TagResponse;

import java.util.*;
                                                                                            //refactor: "tags" burde måske være Set i stedet for list
record ContactResponse(Long id, String name, String email, String phoneNumber, String address, List<ContactTagResponse> tags, String photoUrl, List<ContactDateResponse> dates) {

    /*static ContactResponse from(Contact contact){
        List<TagResponse> tags = contact.getTags().stream().
                map(TagResponse::from).sorted(Comparator.comparing(TagResponse::name)).toList();

        String photoUrl = contact.getPhotoFileName() == null
                ? null
                : "/api/contact-book/" + contact.getId() + "/photo?v=" + contact.getPhotoFileName();

        return new ContactResponse(contact.getId(), contact.getName(), contact.getEmail(), contact.getPhoneNumber(), contact.getAddress(), tags);
    } */
}
