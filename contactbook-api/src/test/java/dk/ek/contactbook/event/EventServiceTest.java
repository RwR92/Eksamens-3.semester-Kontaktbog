package dk.ek.contactbook.event;

import org.w3c.dom.events.Event;

@ExtendsWith("MockitoExtension.class")
class EventServiceTest {
    @Mock
    private EventRepository eventRepository;
    
    @InjectMocks
    private EventService eventService;
    
    @Test
    void shouldCreateEvent() {
        // arrange
    EventRequest eventRequest = new eventRequest(
        "Fødselsdag", 
        "Peter's fødselsdag",
        LocalDateTime.of(2024, 6, 15, 18, 0),
        LocalDateTime.of(2026, 12, 15, 18, 0)
    );
    
    Event savedEvent = new Event(
        request.title(),
        request.description(),
        request.startTime(),
        request.endTime()
     ); 
        when(eventRepository.save(any(Event.class)))
        .thenReturn(savedEvent);
     
        
        // Act 
    EventResponse result = eventService.createEvent(eventRequest);   
        // Assert
    assertNotNull(result);
    assertEquals(savedEvent.title(), result.title());
    assertEquals(savedEvent.description(), result.description());
    assertEquals(savedEvent.startTime(), result.startTime());
    assertEquals(savedEvent.endTime(), result.endTime());
    
    verify(eventRepository).save(any(Event.class));
    }
}