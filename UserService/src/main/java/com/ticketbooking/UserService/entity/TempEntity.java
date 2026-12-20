package com.ticketbooking.UserService.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ticketbooking.UserService.enums.Gender;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user")
@Getter
@NoArgsConstructor
public class TempEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull
    @Size(max = 120)
    @Column(
            nullable = false
    )
    private String fullName;

    @NotNull
    @Size(max = 254)
    @Pattern(regexp = "")
    @Column(
            nullable = false,
            length = 254
    )
    private String email;

    @NotNull
    @JsonIgnore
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
    @Column(
            nullable = false
    )
    private Instant updatedAt;

    @NotNull
    @Pattern(regexp = "phonenumber's regex")
    private String phoneNumber;

    @Past
    private String dateOfBirth;

    @Min(value = 10, message = "Min age is 18")
    @Max(value = 100, message = "Max age is 100")
    private String age;

    @NotNull
    @Enumerated(EnumType.STRING)
    private Gender gender;

    @Valid
    @Embedded
    private Address address;


}
