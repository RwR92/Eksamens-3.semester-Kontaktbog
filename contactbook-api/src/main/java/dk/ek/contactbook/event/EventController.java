package dk.ek.contactbook.event;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/events")
class EventController {
    
    private final EventService eventService;
    
    EventController(EventService eventService) {
        this.eventService = eventService;
    }
    
    @GetMapping("/{id}")
    EventResponse getEventById(@PathVariable("id") Long id) {
        return eventService.getEventById(id);
    }
    
    @PutMapping("/{id}")
    EventResponse updateEvent(
        @PathVariable("id") Long id,
        @RequestBody EventRequest request){
            return eventService.updateEvent(id, request);
    }
    
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteEvent(@PathVariable("id") Long id){
        eventService.deleteEvent(id);
    }
    
    @GetMapping("/month")
    List<EventInfo> getEventsForMonth(
        @RequestParam("year") int year,
        @RequestParam("month") int month){
            
            return eventService.getEventsForMonth(
                YearMonth.of(year, month));
        }
    @GetMapping("/week")
    List<EventInfo> getEventsForWeek(
        @RequestParam("date") LocalDate date){
            return eventService.getEventsForWeek(date);
        }
        
    @GetMapping("/day")
    List<EventInfo> getEventsForDay(
        @RequestParam("date") LocalDate date){
            return eventService.getEventsForDay(date);
        }
        
    @PostMapping
    EventResponse createEvent(
        @RequestBody EventRequest request){
            return eventService.createEvent(request);
        }
    
}