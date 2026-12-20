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
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@RequiredArgsConstructor
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Setter(AccessLevel.NONE)
    private UUID id;

    @NotNull
    @Column(
            nullable = false,
            length = 50,
            unique = true)
    @Enumerated(EnumType.STRING)
    private RoleType name;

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

    public Role(RoleType name, String description) {
        this.name = name;
        this.description = description;
    }

    public void updateUser(RoleType name, String description) {
        this.name = name;
        this.description = description;
    }
}
