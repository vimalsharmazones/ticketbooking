package com.ticketbooking.EventService.repository;

import com.ticketbooking.EventService.entity.EventPoster;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PosterRepository extends JpaRepository<EventPoster, UUID> {}
