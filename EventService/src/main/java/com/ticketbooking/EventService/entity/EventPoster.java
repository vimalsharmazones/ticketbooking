package com.ticketbooking.EventService.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EventPoster {
    public static final String PATH = "/api/v1/event/posters";

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String contentType;

    @Column(nullable = false)
    private String url;

    public EventPoster(String contentType) {
        this.contentType = contentType;
    }

    @PrePersist
    private void assignUrl() {
        url = PATH + "/" + id;
    }
}
