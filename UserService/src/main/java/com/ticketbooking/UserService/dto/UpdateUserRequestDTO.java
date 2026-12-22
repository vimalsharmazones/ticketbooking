package com.ticketbooking.UserService.dto;

import com.ticketbooking.UserService.enums.Gender;
import com.ticketbooking.UserService.entity.Address;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record UpdateUserRequestDTO(
        @NotBlank @Size(max = 120) String fullName,
        @NotBlank @Email @Size(max = 254) String email,
        @NotNull Gender gender,
        @Pattern(regexp = "^[6-9][0-9]{9}$", message = "Invalid mobile number") String phoneNumber,
        @Past LocalDate dateOfBirth,
        @Min(18) @Max(100) Integer age,
        @Valid Address address
) {
}

