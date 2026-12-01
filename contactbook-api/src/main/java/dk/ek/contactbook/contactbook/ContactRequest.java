package dk.ek.contactbook.contactbook;

record ContactRequest(
        String name,
        String email,
        String phoneNumber,
        String address
) {
}
