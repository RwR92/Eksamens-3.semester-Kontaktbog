package dk.ek.contactbook.event;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {
    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private EventService eventService;

    @Test
    void shouldCreateEvent() {
        // arrange
        EventRequest eventRequest = new EventRequest(
                "Fødselsdag",
                "Peter's fødselsdag",
                LocalDateTime.of(2026, 12, 15, 14, 0),
                LocalDateTime.of(2026, 12, 15, 18, 0));

        Event savedEvent = new Event(
                eventRequest.title(),
                eventRequest.description(),
                eventRequest.startTime(),
                eventRequest.endTime());
        when(eventRepository.save(any(Event.class)))
                .thenReturn(savedEvent);

        // Act
        EventResponse result = eventService.createEvent(eventRequest);
        // Assert
        assertNotNull(result);
        assertEquals(eventRequest.title(), result.title());
        assertEquals(eventRequest.description(), result.description());
        assertEquals(eventRequest.startTime(), result.startTime());
        assertEquals(eventRequest.endTime(), result.endTime());

        verify(eventRepository).save(any(Event.class));
    }
    
       @Test
    void shouldRejectBlankTitle() {
        // arrange
        EventRequest eventRequest = new EventRequest(
                "",
                "Peter's fødselsdag",
                LocalDateTime.of(2026, 12, 15, 14, 0),
                LocalDateTime.of(2026, 12, 15, 18, 0));

        Event savedEvent = new Event(
                eventRequest.title(),
                eventRequest.description(),
                eventRequest.startTime(),
                eventRequest.endTime());
        when(eventRepository.save(any(Event.class)))
                .thenReturn(savedEvent);

        // Act
        EventResponse result = eventService.createEvent(eventRequest);
        // Assert
        assertNotNull(result);
        assertEquals(eventRequest.title(), result.title());
        assertEquals(eventRequest.description(), result.description());
        assertEquals(eventRequest.startTime(), result.startTime());
        assertEquals(eventRequest.endTime(), result.endTime());

        verify(eventRepository).save(any(Event.class));
    }
}