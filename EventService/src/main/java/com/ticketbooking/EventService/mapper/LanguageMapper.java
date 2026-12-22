package com.ticketbooking.EventService.mapper;

import com.ticketbooking.EventService.dto.language.CreateLanguageDTO;
import com.ticketbooking.EventService.dto.language.UpdateLanguageDTO;
import com.ticketbooking.EventService.entity.Language;

public class LanguageMapper {

    public static Language toEntity(CreateLanguageDTO createLanguageDTO) {
        return new Language(createLanguageDTO.name());
    }

    public static void updateLanguage(Language language, UpdateLanguageDTO languageDTO) {
        language.updateLanguage(languageDTO.name());
    }
}
