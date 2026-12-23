package com.ticketbooking.VenueService.enums;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
    @Size(min = 13, max = 254)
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
    private String city;

    @NotBlank
    @Size(max = 255)
    private String state;

    @Pattern(regexp = "^[1-9][0-9]{5}$")
    private String pinCode;
}
