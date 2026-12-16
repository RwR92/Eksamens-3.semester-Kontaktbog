package dk.ek.contactbook.event;

import java.time.LocalDateTime;
import java.util.List;

public record EventInfo(
    Long id,
    String title,
    String description,
    List<Long> contactIds,
    LocalDateTime startTime,
    LocalDateTime endTime
) {}
