package dk.ek.contactbook.event;

import java.time.LocalDateTime;

public record EventInfo(
    Long id,
    String title,
    String description,
    LocalDateTime startTime,
    LocalDateTime endTime
) {}
