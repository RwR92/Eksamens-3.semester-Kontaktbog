package dk.ek.contactbook.event;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

public interface EventApi {
    
    List<EventInfo> getEventsForMonth(YearMonth month);
    
    List<EventInfo> getEventsForWeek(LocalDate date);
    
    List<EventInfo> getEventsForDay(LocalDate date);
}
