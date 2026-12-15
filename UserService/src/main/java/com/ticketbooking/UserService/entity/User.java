package com.ticketbooking.UserService.entity;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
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
    @Column(
            nullable = false,
            updatable = false
    )
    private Instant updatedAt;

    public User(String fullName, String email, String passwordHash) {
        this.fullName = fullName.strip();
        this.email = email.strip().toLowerCase(Locale.ROOT);
        this.passwordHash = passwordHash;
    }
}
