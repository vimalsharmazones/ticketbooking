package com.ticketbooking.EventService.entity;

import com.ticketbooking.EventService.enums.AgeRestriction;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "event")
@Setter
@Getter
@NoArgsConstructor
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank
    @Size(max = 200)
    @Column(
            nullable = false,
            length = 200
    )
    private String title;

    @NotBlank
    @Size(max = 5000)
    @Column(
            nullable = false,
            length = 5000
    )
    private String description;

    @NotNull
    @ManyToOne(
            fetch = FetchType.LAZY
    )
    @JoinColumn(
            name = "category_id",
            nullable = false
    )
    private Category category;

    @NotEmpty
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "event_languages",
            joinColumns = @JoinColumn(name = "event_id"),
            inverseJoinColumns = @JoinColumn(name = "language_id")
    )
    private Set<Language> languages = new HashSet<>();

    @Positive
    private Integer durationMinutes;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(
            nullable = false
    )
    private AgeRestriction ageRestriction;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "poster_id", unique = true)
    private EventPoster eventPoster;

    public String getPostUrl() {
        return eventPoster == null ? null : eventPoster.getUrl();
    }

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
