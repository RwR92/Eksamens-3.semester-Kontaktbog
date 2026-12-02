package dk.ek.contactbook.contactbook;

public record ContactResponse(Long id, String name, String email, String phoneNumber, String address) {

    static ContactResponse from(Contact contact){
        return new ContactResponse(contact.getId(), contact.getName(), contact.getEmail(), contact.getPhoneNumber(), contact.getAddress());
    }
}
