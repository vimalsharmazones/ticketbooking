package com.ticketbooking.VenueService.service;

import com.ticketbooking.VenueService.dto.venue.CreateVenueRequestDTO;
import com.ticketbooking.VenueService.dto.venue.UpdateVenueRequestDTO;
import com.ticketbooking.VenueService.entity.Venue;
import com.ticketbooking.VenueService.mapper.VenueMapper;
import com.ticketbooking.VenueService.repository.VenueRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

@Service
public class VenueService {

    private final VenueRepository venueRepository;

    public VenueService(
            VenueRepository venueRepository
    ) {
        this.venueRepository = venueRepository;
    }

    public Venue createVenue(CreateVenueRequestDTO dto) {
        Venue venue = VenueMapper.toEntity(dto);
        try {
            venueRepository.saveAndFlush(venue);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Conflict in Create Venue Data");
        }
        return venue;
    }

    public Optional<Venue> getVenueById(UUID id) {
        return this.venueRepository.findById(id);
    }

    private Venue getVenueByIdOrThrow(UUID id) {
        return venueRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Venue not found"
                ));
    }

    public Page<Venue> getVenuePage(int page, int size) {
        PageRequest pageRequest = PageRequest.of(page - 1, size, Sort.by("createdAt", "id"));
        return venueRepository.findAll(pageRequest);
    }

    @Transactional
    public Venue updateVenue(UUID id, UpdateVenueRequestDTO dto) {
        Venue venue = getVenueByIdOrThrow(id);
        VenueMapper.updateVenue(venue, dto);
        try {
            venueRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "conflict in data"
            );
        }
        return  venue;
    }

    @Transactional
    public void deleteVenue(UUID id) {
        Venue venue = getVenueByIdOrThrow(id);
        try {
            venueRepository.delete(venue);
            venueRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot delete a venue with associated records", ex);
        }
    }
}
