package dk.ek.contactbook.event;

import org.springframework.data.jpa.repository.JpaRepository;



interface EventRepository extends JpaRepository<Event, Long>  {

    
}
