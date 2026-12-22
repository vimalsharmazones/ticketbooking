package com.ticketbooking.EventService.mapper;

import com.ticketbooking.EventService.dto.category.CategorySummary;
import com.ticketbooking.EventService.dto.event.CreateEventDTO;
import com.ticketbooking.EventService.dto.event.EventResponse;
import com.ticketbooking.EventService.dto.language.LanguageSummary;
import com.ticketbooking.EventService.entity.Category;
import com.ticketbooking.EventService.entity.Event;
import com.ticketbooking.EventService.entity.Language;

import java.util.Collection;
import java.util.stream.Collectors;

public class EventMapper {
    public static Event toEntity(CreateEventDTO dto, Category category, Collection<Language> languages) {
        Event event = new Event();
        updateEvent(event, dto, category, languages);
        return event;
    }

    public static void updateEvent(Event event, CreateEventDTO dto, Category category, Collection<Language> languages) {
        event.setTitle(dto.title());
        event.setDescription(dto.description());
        event.setCategory(category);
        event.getLanguages().clear();
        event.getLanguages().addAll(languages);
        event.setDurationMinutes(dto.durationMinutes());
        event.setAgeRestriction(dto.ageRestriction());
    }

    public static EventResponse toResponse(Event event) {
        Category category = event.getCategory();
        return new EventResponse(
                event.getId(), event.getTitle(), event.getDescription(),
                new CategorySummary(category.getId(), category.getName()),
                event.getLanguages().stream()
                        .map(language -> new LanguageSummary(language.getId(), language.getName()))
                        .collect(Collectors.toSet()),
                event.getDurationMinutes(), event.getAgeRestriction(),
                event.getPostUrl(),
                event.getCreatedAt(), event.getUpdatedAt()
        );
    }
}
