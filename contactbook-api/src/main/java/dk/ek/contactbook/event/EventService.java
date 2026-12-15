package dk.ek.contactbook.event;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dk.ek.contactbook.common.exception.InvalidInputException;
import dk.ek.contactbook.common.exception.NotFoundException;

import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.time.DayOfWeek;
import java.time.LocalDate;


@Service
class EventService implements EventApi {

    
    private final EventRepository eventRepository;
    
    EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }
    
    EventResponse createEvent(EventRequest request) {
        validateRequest(request);
     
        Event event = new Event(
                request.title(),
                request.description(),
                request.startTime(),
                request.endTime());
        Event savedEvent = eventRepository.save(event);
        
        return toResponse(savedEvent);
        
    }
    
    private Event findEvent(Long id) {
        return eventRepository.findById(id)
            .orElseThrow(() ->
                new NotFoundException("Begivenhed med ID: " + id + " blev ikke fundet"));
    }
    @Transactional
    EventResponse updateEvent(Long id, EventRequest request){
        validateRequest(request);
        
        Event event = findEvent(id);
        
        event.updateDetails(
            request.title(),
            request.description(),
            request.startTime(),
            request.endTime());
            
        return toResponse(event);
    }
    
    
    private void validateRequest(EventRequest request){
       if(request.title() == null || request.title().isBlank()) {
            throw new InvalidInputException("Titlen må ikke være tom");
        }
        if(request.startTime() == null || request.endTime() == null) {
            throw new InvalidInputException("Start- og sluttidspunkt må ikke være tom");
        }
        
        if(request.startTime().isAfter(request.endTime())){
            throw new InvalidInputException("sluttidspunkt må ikke forekomme før starttidspunk");
        }
}
    
    private EventResponse toResponse(Event Event){
    return new EventResponse(
                Event.getId(),
                Event.getTitle(),
                Event.getDescription(),
                Event.getStartTime(),
                Event.getEndTime());    
    }
    
    EventResponse getEventById(Long id) {
        return toResponse(findEvent(id));
    }
    
    List<EventInfo> getEventsForPeriod(
        LocalDateTime periodStart,
        LocalDateTime periodEnd){
            return eventRepository
            .findByStartTimeBeforeAndEndTimeAfter(
                periodEnd, periodStart)
                .stream()
                .map(this::toInfo)
                .toList();
        }
        
        private EventInfo toInfo(Event event) {
            return new EventInfo(
                event.getId(),
                event.getTitle(),
                event.getDescription(),
                event.getStartTime(),
                event.getEndTime()
            );
        }
        
        @Transactional
        void deleteEvent(Long id){
            Event event = findEvent(id);
            eventRepository.delete(event);
        }
        
        // Eksponerede metoder
    @Override
    @Transactional(readOnly=true)
    public List<EventInfo> getEventsForMonth(YearMonth month){
        
        LocalDateTime periodStart = month.atDay(1).atStartOfDay();
        LocalDateTime periodEnd = month.plusMonths(1).atDay(1).atStartOfDay();
        
        return getEventsForPeriod(periodStart, periodEnd);
        
    }
    
    @Override
    @Transactional(readOnly=true)
    public List<EventInfo> getEventsForWeek(LocalDate date){
        LocalDateTime periodStart = date
        .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        .atStartOfDay();
        
        LocalDateTime periodEnd = periodStart.plusWeeks(1);
        
        return getEventsForPeriod(periodStart, periodEnd);
    }
    
    @Override
    @Transactional(readOnly=true)
    public List<EventInfo> getEventsForDay(LocalDate date){
        LocalDateTime periodStart = date.atStartOfDay();
        LocalDateTime periodEnd = periodStart.plusDays(1);
        
        return getEventsForPeriod(periodStart, periodEnd);
    }
    
    
}
