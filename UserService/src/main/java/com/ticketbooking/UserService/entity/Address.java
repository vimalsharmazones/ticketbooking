package com.ticketbooking.UserService.entity;

import com.ticketbooking.UserService.enums.AddressType;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Embeddable
public class Address {

//    @Id
//    @GeneratedValue(strategy = GenerationType.UUID)
//    private UUID id;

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

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(
            nullable = false,
            length = 20
    )
    private AddressType addressType;

//    @Column(
//            nullable = false
//    )
//    private boolean isDefault = false;

//    @CreationTimestamp
//    @Column(
//            nullable = false,
//            updatable = false
//    )
//    private Instant createdAt;
//
//    @UpdateTimestamp
//    @Column(
//            nullable = false
//    )
//    private Instant updatedAt;
}
