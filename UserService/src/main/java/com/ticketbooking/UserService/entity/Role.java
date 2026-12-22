package com.ticketbooking.UserService.entity;

import com.ticketbooking.UserService.enums.RoleType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "role")
@Getter
@RequiredArgsConstructor
@NoArgsConstructor
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Setter(AccessLevel.NONE)
    private UUID id;

    @NonNull
    @NotNull
    @Column(
            nullable = false,
            length = 50,
            unique = true)
    @Enumerated(EnumType.STRING)
    private RoleType name;

    @NonNull
    @NotNull
    @Column(
            length = 255
    )
    private String description;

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


    public void updateUser(RoleType name, String description) {
        this.name = name;
        this.description = description;
    }
}
