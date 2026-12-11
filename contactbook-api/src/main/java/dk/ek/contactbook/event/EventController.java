package dk.ek.contactbook.event;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/events")
class EventController {
    
    private final EventService eventService;
    
    EventController(EventService eventService) {
        this.eventService = eventService;
    }
    
    @GetMapping("/month")
    List<EventResponse> getEventsForMonth(
        @RequestParam("year") int year,
        @RequestParam("month") int month){
            
            return eventService.getEventsForMonth(
                YearMonth.of(year, month));
        }
    @GetMapping("/week")
    List<EventResponse> getEventsForMonth(
        @RequestParam("date") LocalDate date){
            return eventService.getEventsForWeek(date);
        }
        
    @GetMapping("/day")
    List<EventResponse> getEventsForDay(
        @RequestParam("date") LocalDate date){
            return eventService.getEventsForDay(date);
        }
        
    @PostMapping
    EventResponse createEvent(
        @RequestBody EventRequest request){
            return eventService.createEvent(request);
        }
    
}