package com.ticketbooking.EventService.dto.event;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record DeleteEventDTO(@NotNull UUID id) {
}
