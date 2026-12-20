package com.ticketbooking.UserService.entity;

import com.ticketbooking.UserService.enums.AddressType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Embeddable
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull
    @Size(min = 13, max = 254)
    @Column(
            nullable = false,
            length = 254
    )
    private String addressLine1;

    private String addressLine2;

    @NotBlank
    private String city;

    @NotBlank
    private String state;

    @Pattern(regexp = "^[1-9][0-9]{5}$")
    private String pinCode;

    @Enumerated(EnumType.STRING)
    @Column(
            nullable = false,
            length = 20
    )
    private AddressType addressType;

    @Column(
            nullable = false
    )
    private boolean isDefault = false;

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
}
