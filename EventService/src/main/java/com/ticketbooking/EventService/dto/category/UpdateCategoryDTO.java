package com.ticketbooking.EventService.dto.category;

import jakarta.validation.constraints.NotBlank;

public record CreateCategoryDTO(@NotBlank String name) {
}
