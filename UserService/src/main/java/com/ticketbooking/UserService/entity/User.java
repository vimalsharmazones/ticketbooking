package com.ticketbooking.UserService.entity;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ticketbooking.UserService.enums.Gender;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Locale;
import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank
    @Size(max = 120)
    @Column(
            nullable = false,
            length = 120
    )
    private String fullName;

    @NotBlank
    @Email
    @Size(max = 254)
    @Column(
            nullable = false,
            unique = true,
            length = 254
    )
    private String email;

    @JsonIgnore
    @Getter(AccessLevel.NONE)
    @Column(
            nullable = false
    )
    private String passwordHash;

    @CreationTimestamp
    @Column(
            nullable = false,
            updatable = false
    )
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;

    @Pattern(
            regexp = "^[6-9][0-9]{9}$",
            message = "Invalid mobile number"
    )
    private String phoneNumber;


    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    @Min(value = 18, message = "Minimum age is 18")
    @Max(value = 100, message = "Maximum age is 100")
    private Integer age;

    @NotNull
    @Enumerated(EnumType.STRING)
    private Gender gender;

    @Valid
    @Embedded
    private Address address;

    public User(String fullName, String email, String passwordHash, Gender gender,
                String phoneNumber, LocalDate dateOfBirth, Integer age, Address address) {
        updateProfile(fullName, email, gender, phoneNumber, dateOfBirth, age, address);
        this.passwordHash = passwordHash;
    }

    public void updateProfile(String fullName, String email, Gender gender, String phoneNumber,
                              LocalDate dateOfBirth, Integer age, Address address) {
        this.fullName = fullName.strip();
        this.email = email.strip().toLowerCase(Locale.ROOT);
        this.gender = gender;
        this.phoneNumber = phoneNumber;
        this.dateOfBirth = dateOfBirth;
        this.age = age;
        if (address != null) this.address = address;
    }
}
