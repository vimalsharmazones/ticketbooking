package com.ticketbooking.EventService.service;


import com.ticketbooking.EventService.dto.event.CreateEventDTO;
import com.ticketbooking.EventService.dto.event.EventResponse;
import com.ticketbooking.EventService.entity.Category;
import com.ticketbooking.EventService.entity.Event;
import com.ticketbooking.EventService.entity.EventPoster;
import com.ticketbooking.EventService.entity.Language;
import com.ticketbooking.EventService.mapper.EventMapper;
import com.ticketbooking.EventService.repository.EventRepository;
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
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class TempService {

    private final EventRepository eventRepository;
    private final CategoryService categoryService;
    private final LanguageService languageService;
    private final PosterService posterService;

    public TempService(
            EventRepository eventRepository,
            CategoryService categoryService,
            LanguageService languageService,
            PosterService posterService
    ) {
        this.eventRepository = eventRepository;
        this.categoryService = categoryService;
        this.languageService = languageService;
        this.posterService = posterService;
    }

    @Transactional
    public EventResponse createEvent(CreateEventDTO dto) {
        Category category = categoryService.getCategoryByIdOrElseThrow(dto.categoryId());
        List<Language> languageList = languageService.findLanguagesByIdsOrThrow(dto.languageIds());

        Event event = EventMapper.toEntity(
                dto,
                category,
                languageList
        );
        if (dto.posterId() != null) {
            EventPoster eventPoster = posterService.get(dto.posterId());
            event.setEventPoster(eventPoster);
        }
        return saveEvent(event);
    }

    private EventResponse saveEvent(Event event) {
        try {
            ;
            return EventMapper.toResponse(eventRepository.saveAndFlush(event));
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot save event",
                    ex
            );
        }
    }

    public Optional<EventResponse> getEventById(UUID id) {
        return eventRepository.findById(id).map(EventMapper::toResponse);
    }

    public Page<EventResponse> getEventPage(int page, int size) {
        PageRequest pageRequest = PageRequest.of(page - 1, size, Sort.by("createdAt", "title").ascending());
        return eventRepository.findAll(pageRequest)
                .map(EventMapper::toResponse);
    }

    @Transactional
    public EventResponse updateEvent(UUID id, CreateEventDTO dto) {

    }

}
