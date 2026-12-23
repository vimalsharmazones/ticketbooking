package com.ticketbooking.VenueService.mapper;

import com.ticketbooking.VenueService.dto.venue.CreateVenueRequestDTO;
import com.ticketbooking.VenueService.dto.venue.UpdateVenueRequestDTO;
import com.ticketbooking.VenueService.entity.Venue;

public class VenueMapper {

    public static Venue toEntity(CreateVenueRequestDTO dto) {
        return  new Venue(
                dto.name(),
                dto.description(),
                dto.venueType(),
                dto.venueAddress(),
                dto.contactNumber(),
                dto.email(),
                dto.active()
        );
    }


    public static void updateVenue(Venue venue, UpdateVenueRequestDTO dto) {
        venue.updateVenue(
                dto.name(),
                dto.description(),
                dto.venueType(),
                dto.venueAddress(),
                dto.contactNumber(),
                dto.email(),
                dto.active()
        );
    }
}
