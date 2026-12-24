package com.ticketbooking.VenueService.controller;

import com.ticketbooking.VenueService.dto.venue.CreateVenueRequestDTO;
import com.ticketbooking.VenueService.dto.venue.UpdateVenueRequestDTO;
import com.ticketbooking.VenueService.entity.Venue;
import com.ticketbooking.VenueService.service.VenueService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/venues")
public class VenueController {

    private final VenueService venueService;

    public VenueController(
            VenueService venueService
    ) {
        this.venueService = venueService;
    }

    @PostMapping
    public ResponseEntity<Venue> createVenue(@Valid @RequestBody CreateVenueRequestDTO dto) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(venueService.createVenue(dto));
    }

    @PostMapping("/batch")
    @ResponseStatus(HttpStatus.CREATED)
    public List<UUID> createVenues(@RequestBody @NotEmpty List<@NotNull @Valid CreateVenueRequestDTO> venues) {
        return venueService.createVenues(venues);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Venue> getVenueById(@PathVariable UUID id) {
        return ResponseEntity.of(
                venueService.getVenueById(id)
        );
    }

    @GetMapping
    public ResponseEntity<PagedModel<Venue>> getVenuePage(
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "20") @Min(10) @Max(100) int size
    ) {
        Page<Venue> venuePage = venueService.getVenuePage(page, size);
        PagedModel<Venue> venuePagedModel = new PagedModel<>(venuePage);
        return ResponseEntity.ok(venuePagedModel);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Venue> updateVenue(@PathVariable UUID id, @Valid @RequestBody UpdateVenueRequestDTO dto) {
        return ResponseEntity.ok(venueService.updateVenue(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVenue(@PathVariable UUID id) {
        venueService.deleteVenue(id);
        return ResponseEntity.noContent().build();
    }

}
