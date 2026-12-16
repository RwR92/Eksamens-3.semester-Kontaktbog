package dk.ek.contactbook.event;


import java.time.YearMonth;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import dk.ek.contactbook.common.exception.InvalidInputException;
import dk.ek.contactbook.common.exception.NotFoundException;
import dk.ek.contactbook.contactbook.ContactBookApi;
import dk.ek.contactbook.contactbook.ContactInfo;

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

    @Test
    void updateEvent_withoutContactIds_keepsContacts(){
        // arrange
        Event event = new Event(
                "Julefrokost",
                "Hos Peter",
                LocalDateTime.of(2026, 12, 15, 18, 0),
                LocalDateTime.of(2026, 12, 15, 23, 0));
        //Sørger for at begivenheden allerede har Anna som deltager 1 i listen før den opdateres
        event.replaceContacts(List.of(1L));

        // Når servicen henter begivenhed 5, får den vores event, som om den kom fra databasen
        when(eventRepository.findById(5L)).thenReturn(Optional.of(event));
        // Når 'findContacts' bliver brugt så skal kontaktbogen svare at kontakt 1 er Anna
        when(contactBookApi.findContacts(any()))
                .thenReturn(Map.of(1L, new ContactInfo(1L, "Anna", null)));


        // Ny titel, og contactIds er null: frontenden har ikke sendt noget om deltagere
        // (null betyder "rør dem ikke", hvorimod en tom liste ville betyde "fjern alle")
        EventRequest request = new EventRequest(
                "Julefrokost 2026",
                "Hos Peter",
                LocalDateTime.of(2026, 12, 15, 18, 0),
                LocalDateTime.of(2026, 12, 15, 23, 0),
                null);

        // act
        EventResponse result = eventService.updateEvent(5L, request);

        // assert
        // Titlen vil være opdateret, men Anna er stadig deltager til begivenheden
        assertEquals("Julefrokost 2026", result.title());
        assertEquals(1, result.contacts().size());
        assertEquals("Anna", result.contacts().get(0).name());
    }

    @Test
    void createEvent_withContacts_returnsThemSortedByName() {
        // arrange
        when(contactBookApi.findContacts(any())).thenReturn(Map.of(
                1L, new ContactInfo(1L, "Bo", null),
                2L, new ContactInfo(2L, "Anna", null)));
        // Når 'save' bliver kaldt vil den returnere bare det event, den får, ligesom databasen ville
        // Deltagerne som bliver lavet af 'createEvent' kommer med i svaret
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // act
        // Bo (1) sendes før Anna (2), så vi kan se, at rækkefølgen ændres
        EventResponse result = eventService.createEvent(requestWithContacts(List.of(1L, 2L)));

        // assert
        // Tjekker om navnene på begivenheden er sorteret alfabetisk
        // (toResponse i EventService.java har en Comparator som sammenligner navne)
        assertEquals(2, result.contacts().size());
        assertEquals("Anna", result.contacts().get(0).name());
        assertEquals("Bo", result.contacts().get(1).name());
    }

    @Test
    void createEvent_withUnknownContact_throwsNotFound() {
        // arrange: kontaktbogen kender ikke kontakt 999
        // Kontaktbogen kender ingen kontakter, så kontakt 999 findes ikke
        when(contactBookApi.findContacts(any())).thenReturn(Map.of());

        // act & assert
        assertThrows(
                NotFoundException.class,
                () -> eventService.createEvent(requestWithContacts(List.of(999L))));

        verify(eventRepository, never()).save(any(Event.class));
    }

    @Test
    void getEventById_withDeletedContact_skipsIt() {
        // Begivenheden har stadig kontakt 1 og 2 gemt som deltagere
        Event event = new Event(
                "Julefrokost",
                "Hos Peter",
                LocalDateTime.of(2026, 12, 15, 18, 0),
                LocalDateTime.of(2026, 12, 15, 23, 0));
        event.replaceContacts(List.of(1L, 2L));

        when(eventRepository.findById(5L)).thenReturn(Optional.of(event));
        // Kontaktbogen svarer kun med kontakt 1. Det er sådan en slettet kontakt
        // ser ud for EventService: id'et findes på begivenheden, men ikke i kontaktbogen
        when(contactBookApi.findContacts(any()))
                .thenReturn(Map.of(1L, new ContactInfo(1L, "Anna", null)));

        // act
        EventResponse result = eventService.getEventById(5L);

        // assert
        // Kontakt 2 springes over i stedet for at give en fejl, så kun Anna er med
        assertEquals(1, result.contacts().size());
        assertEquals("Anna", result.contacts().get(0).name());
    }

    private EventRequest requestWithContacts(List<Long> contactIds) {
        return new EventRequest(
                "Julefrokost",
                "Hos Peter",
                LocalDateTime.of(2026, 12, 15, 18, 0),
                LocalDateTime.of(2026, 12, 15, 23, 0),
                contactIds);
    }

}