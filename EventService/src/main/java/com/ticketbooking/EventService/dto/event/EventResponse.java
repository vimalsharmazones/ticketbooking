package com.ticketbooking.EventService.dto.event;

import com.ticketbooking.EventService.dto.category.CategorySummary;
import com.ticketbooking.EventService.dto.language.LanguageSummary;
import com.ticketbooking.EventService.enums.AgeRestriction;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record EventResponse(
        UUID id,
        String title,
        String description,
        CategorySummary category,
        Set<LanguageSummary> languages,
        Integer durationMinutes,
        AgeRestriction ageRestriction,
        String posterPath,
        Instant createdAt,
        Instant updatedAt
) {}
