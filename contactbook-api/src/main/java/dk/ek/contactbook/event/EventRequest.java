package dk.ek.contactbook.event;

import java.time.LocalDateTime;

record EventRequest(
    String title,
    String description,
    LocalDateTime startTime,
    LocalDateTime endTime
) {}