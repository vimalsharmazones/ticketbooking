package com.ticketbooking.UserService.entity;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Embeddable
public class Address {

    @NotBlank
    private String city;

    @NotBlank
    private String state;

    @Pattern(regexp = "^[1-9][0-9]{5}$")
    private String pinCode;
}
