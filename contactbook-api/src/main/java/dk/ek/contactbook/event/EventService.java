package dk.ek.contactbook.event;

import org.springframework.stereotype.Service;


@Service
public class EventService {

    
    private final EventRepository eventRepository;
    
    EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }
    
    EventResponse createEvent(EventRequest request) {
        
        if(request.title() == null || request.title().isBlank()) {
            throw new IllegalArgumentException("Titlen må ikke være tom");
        }
        Event event = new Event(
                request.title(),
                request.description(),
                request.startTime(),
                request.endTime());
        Event savedEvent = eventRepository.save(event);
        
        return toResponse(savedEvent);
        
    }
    
    private EventResponse toResponse(Event Event){
    return new EventResponse(
                Event.getId(),
                Event.getTitle(),
                Event.getDescription(),
                Event.getStartTime(),
                Event.getEndTime());    
    }
    
}
