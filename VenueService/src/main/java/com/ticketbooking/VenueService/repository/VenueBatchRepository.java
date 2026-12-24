package com.ticketbooking.VenueService.repository;

import com.ticketbooking.VenueService.dto.venue.CreateVenueRequestDTO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Repository
public class VenueBatchRepository {
    private static final int BATCH_SIZE = 100;
    private static final String INSERT = """
            INSERT INTO venue (id, name, description, venue_type, address_line1, address_line2,
                               city, state, pin_code, contact_number, email, active, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
            """;

    private final JdbcTemplate jdbc;

    public VenueBatchRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<UUID> insertAll(List<CreateVenueRequestDTO> venues) {
        List<UUID> ids = new ArrayList<>(venues.size());
        jdbc.batchUpdate(INSERT, venues, BATCH_SIZE, (ps, venue) -> {
            UUID id = UUID.randomUUID();
            ids.add(id);
            var address = venue.venueAddress();
            ps.setObject(1, id);
            ps.setString(2, venue.name());
            ps.setString(3, venue.description());
            ps.setString(4, venue.venueType().name());
            ps.setString(5, address.getAddressLine1());
            ps.setString(6, address.getAddressLine2());
            ps.setString(7, address.getCity());
            ps.setString(8, address.getState());
            ps.setString(9, address.getPinCode());
            ps.setString(10, venue.contactNumber());
            ps.setString(11, venue.email());
            ps.setBoolean(12, venue.active());
        });
        return ids;
    }
}
