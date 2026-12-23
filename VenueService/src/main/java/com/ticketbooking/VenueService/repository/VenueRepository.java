package com.ticketbooking.VenueService.repository;

import com.ticketbooking.VenueService.entity.Venue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface VenueRepository extends JpaRepository<Venue, UUID> {

}
