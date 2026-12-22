package com.ticketbooking.EventService.service;

import com.ticketbooking.EventService.dto.event.CreateEventDTO;
import com.ticketbooking.EventService.dto.event.EventResponse;
import com.ticketbooking.EventService.entity.Category;
import com.ticketbooking.EventService.entity.Event;
import com.ticketbooking.EventService.entity.Language;
import com.ticketbooking.EventService.mapper.EventMapper;
import com.ticketbooking.EventService.repository.CategoryRepository;
import com.ticketbooking.EventService.repository.EventRepository;
import com.ticketbooking.EventService.repository.LanguageRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class EventService {
    private final PosterService posterService;
    private final EventRepository eventRepository;
    private final CategoryRepository categoryRepository;
    private final LanguageRepository languageRepository;

    public EventService(
            PosterService posterService,
            EventRepository eventRepository,
            CategoryRepository categoryRepository,
            LanguageRepository languageRepository) {
        this.posterService = posterService;
        this.eventRepository = eventRepository;
        this.categoryRepository = categoryRepository;
        this.languageRepository = languageRepository;
    }

    @Transactional
    public EventResponse createEvent(CreateEventDTO dto) {
        Category category = requireCategory(dto.categoryId());
        List<Language> languageList = requireLanguages(dto.languageIds());

        Event event = EventMapper.toEntity(dto, category, languageList);

        if (dto.posterId() != null)
            event.setEventPoster(posterService.get(dto.posterId()));
        return saveEvent(event);
    }

    public Optional<EventResponse> getEventById(UUID id) {
        return eventRepository.findById(id).map(EventMapper::toResponse);
    }

    public Page<EventResponse> getEventPage(int page, int size) {
        PageRequest request = PageRequest.of(page - 1, size, Sort.by("createdAt", "title").descending());
        return eventRepository.findAll(request).map(EventMapper::toResponse);
    }

    @Transactional
    public EventResponse updateEvent(UUID id, CreateEventDTO dto) {
        Event event = requireEvent(id);
        EventMapper.updateEvent(event, dto, requireCategory(dto.categoryId()), requireLanguages(dto.languageIds()));
        if (dto.posterId() != null) {
            event.setEventPoster(posterService.get(dto.posterId()));
        }
        return saveEvent(event);
    }

    @Transactional
    public void deleteEvent(UUID id) {
        Event event = requireEvent(id);
        try {
            eventRepository.delete(event);
            eventRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot delete event", ex);
        }
    }

    private EventResponse saveEvent(Event event) {
        try {
            return EventMapper.toResponse(eventRepository.saveAndFlush(event));
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot save event", ex);
        }
    }

    private Event requireEvent(UUID id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
    }

    private Category requireCategory(UUID id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
    }

    private List<Language> requireLanguages(Set<UUID> ids) {
        List<Language> languages = languageRepository.findAllById(ids);
        if (languages.size() != ids.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "One or more languages not found");
        }
        return languages;
    }
}
