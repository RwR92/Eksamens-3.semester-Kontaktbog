package dk.ek.contactbook.event;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import java.time.YearMonth;
import java.util.List;
@Service
class EventService {

    
    private final EventRepository eventRepository;
    
    EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }
    
    EventResponse createEvent(EventRequest request) {
        
        if(request.title() == null || request.title().isBlank()) {
            throw new IllegalArgumentException("Titlen må ikke være tom");
        }
        if(request.startTime() == null || request.endTime() == null) {
            throw new IllegalArgumentException("Start- og sluttidspunkt må ikke være tom");
        }
        
        if(request.startTime().isAfter(request.endTime())){
            throw new IllegalArgumentException("sluttidspunkt må ikke forekomme før starttidspunk");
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
    
    List<EventResponse> getEventsForMonth(YearMonth month){
        LocalDateTime periodStart;
        LocalDateTime periodEnd;
        
        periodStart = month.atDay(1).atStartOfDay();
        periodEnd = month.plusMonths(1).atDay(1).atStartOfDay();
        
        List<Event> events = eventRepository
        .findByStartTimeBeforeAndEndTimeAfter(
            periodEnd, periodStart);
            
            return events.stream()
            .map(this::toResponse)
            .toList();
        
    }
    
}
