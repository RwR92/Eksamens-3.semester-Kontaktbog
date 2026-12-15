package dk.ek.contactbook.event;


import java.time.YearMonth;
import java.time.LocalDateTime;
import java.util.List;

import dk.ek.contactbook.common.exception.InvalidInputException;
import dk.ek.contactbook.contactbook.ContactBookApi;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import dk.ek.contactbook.common.exception.InvalidInputException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {
    @Mock
    private EventRepository eventRepository;

    @Mock
    private ContactBookApi contactBookApi;

    @InjectMocks
    private EventService eventService;

    @Test
    void shouldCreateEvent() {
        // arrange
        EventRequest eventRequest = new EventRequest(
                "Fødselsdag",
                "Peter's fødselsdag",
                LocalDateTime.of(2026, 12, 15, 14, 0),
                LocalDateTime.of(2026, 12, 15, 18, 0),
                List.of());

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
                LocalDateTime.of(2026, 12, 15, 18, 0),
                List.of());


           // Act & Assert
        assertThrows(
                InvalidInputException.class,
                () -> eventService.createEvent(eventRequest));

        verify(eventRepository, never()).save(any(Event.class));
    }
    
    
        @Test
        void shouldRejectNullTitle() {
        // arrange
        EventRequest eventRequest = new EventRequest(
                null,
                "peter's føsdag",
                LocalDateTime.of(2026, 12, 15, 14, 0),
                LocalDateTime.of(2026, 12, 15, 18, 0),
                List.of());


            // Act & Assert
        assertThrows(
                InvalidInputException.class,
                () -> eventService.createEvent(eventRequest));
                
        verify(eventRepository, never()).save(any(Event.class));
        }
        
        @Test
        void shouldRejectMissingStartTime(){
                //arrange
                EventRequest eventRequest = new EventRequest(
                        "føsdag",
                        "peters føsdag",
                        null,
                        LocalDateTime.of(2026, 12, 15, 18, 0),
                        List.of());

            // Act & Assert
                assertThrows(
                        InvalidInputException.class,
                        () -> eventService.createEvent(eventRequest));


                verify(eventRepository, never()).save(any(Event.class));
        }
        
        
        
        @Test
        void shouldRejectMissingEndTime(){
                //arrange
                EventRequest eventRequest = new EventRequest(
                        "føsdag",
                        "peters føsdag",
                        LocalDateTime.of(2026, 12, 15, 18, 0),
                        null,
                        List.of());

                // Act & Assert
                assertThrows(
                        InvalidInputException.class,
                        () -> eventService.createEvent(eventRequest));


                verify(eventRepository, never()).save(any(Event.class));
        }
        
        
        @Test
        void shouldRejectEndBeforeStartTime(){
                // arrange
                EventRequest eventRequest = new EventRequest(
                        "føsdag",
                        "peters føsdag",
                        LocalDateTime.of(2026, 12, 15, 18, 0),
                        LocalDateTime.of(2025, 11, 14, 14, 0),
                        List.of());

            // Act & Assert
                assertThrows(
                        InvalidInputException.class,
                        () -> eventService.createEvent(eventRequest));
                
                        
                verify(eventRepository, never()).save(any(Event.class));
        }       
        
        
        @Test
        void shouldReturnEventsForMonth(){
                // arrange
                Event event1 = new Event(
                        "føsdag",
                        "peters føsdag",
                        LocalDateTime.of(2026, 12, 15, 18, 0),
                        LocalDateTime.of(2026, 12, 15, 19, 0));
                        
                Event event2 = new Event(
                        "føsdagd",
                        "oles føsdag",
                        LocalDateTime.of(2026, 12, 17, 18, 0),
                        LocalDateTime.of(2026, 12, 17, 19, 0));
                        
                        
                        
                LocalDateTime periodStart =
                        LocalDateTime.of(2026, 12,1,0,0);
                        
                        
                LocalDateTime periodEnd =
                        LocalDateTime.of(2027, 1,1,0,0);
                        
                        
                when(eventRepository.findByStartTimeBeforeAndEndTimeAfter(
                        periodEnd, periodStart))
                        .thenReturn(List.of(event1, event2));
                //act
                List<EventInfo> result =
                         eventService.getEventsForMonth(YearMonth.of(2026, 12));
                
                
                
                //assert
                assertNotNull(result);
                assertEquals(2, result.size());    
                
                assertEquals(event1.getTitle(), result.get(0).title());
                assertEquals(event2.getTitle(), result.get(1).title());
                
                verify(eventRepository)
                .findByStartTimeBeforeAndEndTimeAfter(
                        periodEnd,  periodStart);
                
        }
        
        //Update
        @Test
        void shouldUpdateEvent(){
        }
        
}