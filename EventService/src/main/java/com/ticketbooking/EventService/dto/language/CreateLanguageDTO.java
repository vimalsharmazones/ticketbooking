package com.ticketbooking.EventService.dto.language;

import jakarta.validation.constraints.NotBlank;

public record CreateLanguageDTO(
        @NotBlank String name
) {
}
