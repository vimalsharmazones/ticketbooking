package com.ticketbooking.EventService.dto.event;

import com.ticketbooking.EventService.enums.AgeRestriction;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record EventResponse(
        UUID id,
        String title,
        String description,
        Reference category,
        Set<Reference> languages,
        Integer durationMinutes,
        AgeRestriction ageRestriction,
        String posterPath,
        Instant createdAt,
        Instant updatedAt
) {
    public record Reference(UUID id, String name) {}
}
