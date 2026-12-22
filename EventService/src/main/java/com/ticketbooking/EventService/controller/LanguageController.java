package com.ticketbooking.EventService.controller;

import com.ticketbooking.EventService.dto.language.CreateLanguageDTO;
import com.ticketbooking.EventService.dto.language.UpdateLanguageDTO;
import com.ticketbooking.EventService.entity.Language;
import com.ticketbooking.EventService.service.LanguageService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/language")
public class LanguageController {

    private final LanguageService languageService;

    public LanguageController(
            LanguageService languageService
    ) {
        this.languageService = languageService;
    }

    @PostMapping
    public ResponseEntity<Language> createLanguage(@Valid @RequestBody CreateLanguageDTO languageDTO) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(languageService.createLanguage(languageDTO));
    }

    @GetMapping
    public ResponseEntity<PagedModel<Language>> getLanguagePage(
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "20") @Min(10) @Max(100) int size
    ) {
        return ResponseEntity.ok(new PagedModel<>(languageService.getLanguagePage(page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Language> getLanguageById(@PathVariable UUID id) {
        return ResponseEntity.of(languageService.getLanguageById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Language> updateLanguage(@PathVariable UUID id,
                                                   @Valid @RequestBody UpdateLanguageDTO languageDTO) {
        return ResponseEntity.ok(languageService.updateLanguage(id, languageDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLanguage(@PathVariable UUID id) {
        languageService.deleteLanguage(id);
        return ResponseEntity.noContent().build();
    }


}
