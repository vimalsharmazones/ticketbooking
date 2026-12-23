package com.ticketbooking.VenueService.entity;

import com.ticketbooking.VenueService.enums.VenueType;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "venue")
@NoArgsConstructor
@Getter
@Setter
public class Venue {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank
    @Size(max = 200)
    @Column(
            nullable = false,
            length = 200
    )
    private String name;

    @NotBlank
    @Size(max = 5000)
    @Column(
            nullable = false,
            length = 5000
    )
    private String description;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VenueType venueType;

    @NotNull
    @Valid
    @Embedded
    private VenueAddress venueAddress;

    @Pattern(regexp = "^([+][1-9][0-9]{7,14}|[0-9]{8,15})$",
            message = "Use 8 to 15 digits with an optional leading + for international numbers")
    @Column(length = 20)
    private String contactNumber;

    @NotBlank
    @Email
    @Size(max = 255)
    @Column(
            nullable = false,
            unique = true,
            length = 255
    )
    private String email;

    @NotNull
    @Column(nullable = false)
    private Boolean active = true;

    @CreationTimestamp
    @Column(
            nullable = false,
            updatable = false
    )
    private Instant createdAt;

    @UpdateTimestamp
    @Column(
            nullable = false
    )
    private Instant updatedAt;

    public Venue(
            String name, String description, VenueType venueType,
            VenueAddress venueAddress, String contactNumber,
            String email, Boolean active) {
        this.name = name;
        this.description = description;
        this.venueType = venueType;
        this.venueAddress = venueAddress;
        this.contactNumber = contactNumber;
        this.email  = email;
        this.active = active;
    }

    public void  updateVenue(
            String name, String description, VenueType venueType,
            VenueAddress venueAddress, String contactNumber,
            String email, Boolean active) {
        this.name = name;
        this.description = description;
        this.venueType = venueType;
        this.venueAddress = venueAddress;
        this.contactNumber = contactNumber;
        this.email  = email;
        this.active = active;
    }

}
