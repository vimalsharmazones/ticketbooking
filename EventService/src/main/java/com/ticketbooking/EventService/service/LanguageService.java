package com.ticketbooking.EventService.service;

import com.ticketbooking.EventService.dto.language.CreateLanguageDTO;
import com.ticketbooking.EventService.dto.language.UpdateLanguageDTO;
import com.ticketbooking.EventService.entity.Language;
import com.ticketbooking.EventService.mapper.LanguageMapper;
import com.ticketbooking.EventService.repository.LanguageRepository;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
public class LanguageService {

    private final LanguageRepository languageRepository;

    public LanguageService(LanguageRepository languageRepository) {
        this.languageRepository = languageRepository;
    }

    public Language createLanguage(CreateLanguageDTO languageDTO) {
        Language language = LanguageMapper.toEntity(languageDTO);
        try {
            languageRepository.saveAndFlush(language);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Conflict in Data"
            );
        }
        return language;
    }

    public Page<Language> getLanguagePage(int page, int size) {
        return languageRepository.findAll(
                PageRequest.of(page - 1, size)
        );
    }

    public List<Language> findLanguagesByIds(Set<UUID> ids) {
        return languageRepository.findAllById(ids);
    }

    public List<Language> findLanguagesByIdsOrThrow(Set<UUID> ids) {
        List<Language> languageList = languageRepository.findAllById(ids);
        if (ids.size() != languageList.size()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "one or more ids of Languages not found"
            );
        }
        return languageList;
    }

    public Optional<Language> getLanguageById(UUID id) {
        return languageRepository.findById(id);
    }

    private Language getLanguageByIdOrThrow(UUID id) {
        return languageRepository.findById(id)
                .orElseThrow(
                        () -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Language not found"
                        )
                );
    }

    @Transactional
    public Language updateLanguage(UUID id, UpdateLanguageDTO languageDTO) {
        Language language = getLanguageByIdOrThrow(id);
        LanguageMapper.updateLanguage(language, languageDTO);
        try {
            languageRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "conflict in Language data"
            );
        }
        return language;
    }

    @Transactional
    public void deleteLanguage(UUID id) {
        Language language = getLanguageByIdOrThrow(id);
        languageRepository.delete(language);
        try {
            languageRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Conflict"
            );
        }
    }

}
