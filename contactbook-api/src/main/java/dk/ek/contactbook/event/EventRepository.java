package dk.ek.contactbook.event;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;


interface EventRepository extends JpaRepository<Event, Long>  {

    List<Event> findByStartTimeBeforeAndEndTimeAfter(
        LocalDateTime periodEnd,
        LocalDateTime periodStart
    );
    
}
