package com.ticketbooking.EventService.dto.event;

import com.ticketbooking.EventService.enums.AgeRestriction;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Set;
import java.util.UUID;

public record CreateEventDTO(
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 5000) String description,
        @NotNull UUID categoryId,
        @NotEmpty Set<@NotNull UUID> languageIds,
        @Positive Integer durationMinutes,
        @NotNull AgeRestriction ageRestriction,
        UUID posterId
) {
}
