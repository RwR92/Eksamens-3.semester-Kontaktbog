package dk.ek.contactbook.contactbook;

import java.util.Collection;
import java.util.Map;

public interface ContactBookApi {
    ContactInfo getContact(Long contactId);

    Map<Long, ContactInfo> findContacts(Collection<Long> contactIds);
}
