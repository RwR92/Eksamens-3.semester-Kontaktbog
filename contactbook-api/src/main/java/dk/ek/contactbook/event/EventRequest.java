package dk.ek.contactbook.event;

import java.time.LocalDateTime;
import java.util.List;

record EventRequest(
    String title,
    String description,
    LocalDateTime startTime,
    LocalDateTime endTime,
    List<Long> contactIds
) {}