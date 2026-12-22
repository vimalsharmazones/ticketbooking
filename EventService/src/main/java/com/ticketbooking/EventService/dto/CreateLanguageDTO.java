package com.ticketbooking.EventService.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;

public record CreateLanguageDTO(
        @NotBlank String name
) {
}
