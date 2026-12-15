package dk.ek.contactbook.event;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class EventTest {

    @Test
    void replaceContacts_addsTheContacts() {
        Event event = newEvent();

        event.replaceContacts(List.of(1L, 2L));

        assertEquals(List.of(1L, 2L), contactIds(event));
    }

    @Test
    void replaceContacts_removesContactsThatAreNoLongerSelected() {
        Event event = newEvent();
        event.replaceContacts(List.of(1L, 2L));

        event.replaceContacts(List.of(2L));

        assertEquals(List.of(2L), contactIds(event));
    }

    @Test
    void replaceContacts_addsSameContactOnlyOnce() {
        Event event = newEvent();

        event.replaceContacts(List.of(1L, 1L));

        assertEquals(List.of(1L), contactIds(event));
    }

    @Test
    void replaceContacts_withEmptyList() {
        Event event = newEvent();
        event.replaceContacts(List.of(1L, 2L));

        event.replaceContacts(List.of());

        assertTrue(event.getContacts().isEmpty());
    }

    private Event newEvent() {
        return new Event(
                "Julefrokost",
                "Hjemme hos Peter",
                LocalDateTime.of(2026, 12, 15, 18, 0),
                LocalDateTime.of(2026, 12, 15, 23, 0));
    }

    // Set har ingen fast rækkefølge, så id'erne sorteres før de sammenlignes
    private List<Long> contactIds(Event event) {
        return event.getContacts().stream()
                .map(EventContact::getContactId)
                .sorted()
                .toList();
    }
}
