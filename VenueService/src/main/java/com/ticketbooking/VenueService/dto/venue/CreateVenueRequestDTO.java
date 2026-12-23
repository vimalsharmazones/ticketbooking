package com.ticketbooking.VenueService.dto.venue;

import com.ticketbooking.VenueService.entity.VenueAddress;
import com.ticketbooking.VenueService.enums.VenueType;
import jakarta.persistence.Column;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record CreateVenueRequestDTO(
        @NotBlank @Size(max = 200) String name,
        @NotBlank @Size(max = 5000) String description,
        @NotNull VenueType venueType,
        @NotNull @Valid VenueAddress venueAddress,
        @Pattern(regexp = "^([+][1-9][0-9]{7,14}|[0-9]{8,15})$",
                message = "Use 8 to 15 digits with an optional leading + for international numbers")
        @Column(length = 20) String contactNumber,
        @NotBlank @Email @Size(max = 255) String email,
        @NotNull Boolean active
        ) {
}
