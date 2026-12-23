package com.ticketbooking.VenueService.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class VenueAddress {

    @NotBlank
    @Size(max = 254)
    @Column(
            nullable = false,
            length = 254
    )
    private String addressLine1;

    @Size(max = 254)
    @Column(
            length = 254
    )
    private String addressLine2;

    @NotBlank
    @Size(max = 255)
    @Column(nullable = false)
    private String city;

    @NotBlank
    @Size(max = 255)
    @Column(nullable = false)
    private String state;

    @Pattern(regexp = "^[1-9][0-9]{5}$", message = "Enter a valid six-digit Indian PIN code")
    @Column(length = 6)
    private String pinCode;
}
