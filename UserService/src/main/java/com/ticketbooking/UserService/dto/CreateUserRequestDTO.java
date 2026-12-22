package com.ticketbooking.UserService.dto;

import com.ticketbooking.UserService.enums.Gender;
import com.ticketbooking.UserService.entity.Address;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserRequestDTO {

    @NotBlank
    @Size(max = 120)
    private String fullName;

    @NotBlank
    @Email
    @Size(max = 254)
    private String email;

    @NotBlank
    @Size(max = 1024)
    private String password;

    @NotNull
    private Gender gender;

    @Pattern(regexp = "^[6-9][0-9]{9}$", message = "Invalid mobile number")
    private String phoneNumber;

    @Past
    private LocalDate dateOfBirth;

    @Min(18)
    @Max(100)
    private Integer age;

    @Valid
    @NotNull
    private Address address;
}
