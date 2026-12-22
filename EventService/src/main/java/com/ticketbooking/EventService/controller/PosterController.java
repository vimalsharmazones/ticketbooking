package com.ticketbooking.EventService.controller;

import com.ticketbooking.EventService.entity.EventPoster;
import com.ticketbooking.EventService.service.PosterService;
import org.springframework.web.multipart.MultipartFile;
import java.net.URI;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping(EventPoster.PATH)
public class PosterController {
    private final PosterService posters;

    public PosterController(PosterService posters) {
        this.posters = posters;
    }

    public record PosterResponse(UUID id, String url) {}

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PosterResponse> uploadPoster(@RequestPart("poster") MultipartFile file) {
        EventPoster poster = posters.upload(file);
        return ResponseEntity.created(URI.create(poster.getUrl()))
                .body(new PosterResponse(poster.getId(), poster.getUrl()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resource> getPoster(@PathVariable UUID id) {
        var poster = posters.get(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(poster.getContentType()))
                .header("X-Content-Type-Options", "nosniff")
                .body(posters.resource(poster));
    }
}

