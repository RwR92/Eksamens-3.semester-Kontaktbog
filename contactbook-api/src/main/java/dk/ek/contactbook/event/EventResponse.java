package dk.ek.contactbook.event;

import java.time.LocalDateTime;

record EventResponse(
    Long id,
    String title,
    String description,
    LocalDateTime startTime,
    LocalDateTime endTime
){}