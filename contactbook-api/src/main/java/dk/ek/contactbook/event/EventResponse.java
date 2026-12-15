package dk.ek.contactbook.event;

import java.time.LocalDateTime;
import java.util.List;

record EventResponse(
    Long id,
    String title,
    String description,
    LocalDateTime startTime,
    LocalDateTime endTime,
    List<EventContactResponse> contacts
){}