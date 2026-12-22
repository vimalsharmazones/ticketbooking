package com.ticketbooking.EventService.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateLanguageDTO(@NotBlank String name) {
}
