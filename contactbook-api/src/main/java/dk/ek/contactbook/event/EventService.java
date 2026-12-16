package dk.ek.contactbook.event;
import java.time.LocalDateTime;

import dk.ek.contactbook.common.exception.InvalidInputException;
import dk.ek.contactbook.contactbook.ContactBookApi;
import dk.ek.contactbook.contactbook.ContactInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dk.ek.contactbook.common.exception.NotFoundException;

import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Map;


@Service
@Transactional
class EventService implements EventApi {

    
    private final EventRepository eventRepository;
    private final ContactBookApi contactBookApi;
    
    EventService(EventRepository eventRepository, ContactBookApi contactBookApi) {
        this.eventRepository = eventRepository;
        this.contactBookApi = contactBookApi;
    }
    
    EventResponse createEvent(EventRequest request) {
        validateRequest(request);
     
        Event event = new Event(
                request.title(),
                request.description(),
                request.startTime(),
                request.endTime());
        event.replaceContacts(validContactIds(request.contactIds()));
        Event savedEvent = eventRepository.save(event);
        
        return toResponse(savedEvent);
        
    }
    
    private Event findEvent(Long id) {
        return eventRepository.findById(id)
            .orElseThrow(() ->
                new NotFoundException("Begivenhed med ID: " + id + " blev ikke fundet"));
    }

    EventResponse updateEvent(Long id, EventRequest request){
        validateRequest(request);
        
        Event event = findEvent(id);
        
        event.updateDetails(
            request.title(),
            request.description(),
            request.startTime(),
            request.endTime());

        // null = frontenden har ikke sendt deltagere, så de bevares uændret
        if (request.contactIds() != null) {
            event.replaceContacts(validContactIds(request.contactIds()));
        }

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

    private List<Long> validContactIds(List<Long> contactIds) {
        if (contactIds == null) {
            return List.of();
        }
        Map<Long, ContactInfo> found = contactBookApi.findContacts(contactIds);
        for (Long contactId : contactIds) {
            if (!found.containsKey(contactId)) {
                throw new NotFoundException("Kontakt med ID: " + contactId + " blev ikke fundet");
            }
        }
        return contactIds;
    }
    
    private EventResponse toResponse(Event event){

        List<Long> contactIds = event.getContacts().stream()
                .map(EventContact::getContactId)
                .toList();         //Samler id'erne for kontakter
        Map<Long, ContactInfo> found = contactBookApi.findContacts(contactIds);

        List<EventContactResponse> contacts = new ArrayList<>();
        for (Long contactId : contactIds) {
            ContactInfo contact = found.get(contactId);
            // En slettet kontakt springes over
            if (contact != null) {
                contacts.add(new EventContactResponse(contact.id(), contact.name(), contact.photoUrl()));
            }
        }
        contacts.sort(Comparator.comparing(EventContactResponse::name));

        return new EventResponse(
            event.getId(),
            event.getTitle(),
            event.getDescription(),
            event.getStartTime(),
            event.getEndTime(),
            contacts);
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
                event.getContacts().stream()
                        .map(EventContact::getContactId)
                        .toList(),
                event.getStartTime(),
                event.getEndTime()
            );
        }
        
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
