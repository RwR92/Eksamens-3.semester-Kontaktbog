package dk.ek.contactbook.event;

import org.springframework.stereotype.Service;


@Service
public class EventService {

    
    private final EventRepository eventRepository;
    
    EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }
    
    EventResponse createEvent(EventRequest request) {
        Event event = new Event(
                request.title(),
                request.description(),
                request.startTime(),
                request.endTime());
        Event savedEvent = eventRepository.save(event);
        return new EventResponse(
                savedEvent.getId(),
                savedEvent.getTitle(),
                savedEvent.getDescription(),
                savedEvent.getStartTime(),
                savedEvent.getEndTime());
    }
}
