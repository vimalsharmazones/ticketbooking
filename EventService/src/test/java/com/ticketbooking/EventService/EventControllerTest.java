package com.ticketbooking.EventService;

import com.ticketbooking.EventService.controller.EventController;
import com.ticketbooking.EventService.entity.Category;
import com.ticketbooking.EventService.entity.Event;
import com.ticketbooking.EventService.entity.Language;
import com.ticketbooking.EventService.repository.CategoryRepository;
import com.ticketbooking.EventService.repository.EventRepository;
import com.ticketbooking.EventService.repository.LanguageRepository;
import com.ticketbooking.EventService.service.EventService;
import com.ticketbooking.EventService.controller.PosterController;
import com.ticketbooking.EventService.repository.PosterRepository;
import com.ticketbooking.EventService.service.LanguageService;
import com.ticketbooking.EventService.service.PosterService;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class EventControllerTest {
    private final EventRepository events = mock(EventRepository.class);
    private final CategoryRepository categories = mock(CategoryRepository.class);
    private final LanguageRepository languages = mock(LanguageRepository.class);
    private final UUID posterId = UUID.randomUUID();
    private final PosterRepository images = mock(PosterRepository.class);
    @org.junit.jupiter.api.io.TempDir
    static java.nio.file.Path directory;
    private final PosterService posters = new PosterService(images, directory.toString());
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(
            new EventController(new EventService(posters, events, categories, new LanguageService(languages))),
            new PosterController(posters)).build();
    private final UUID id = UUID.randomUUID();
    private final UUID categoryId = UUID.randomUUID();
    private final UUID languageId = UUID.randomUUID();
    private final String body = """
            {"title":"Show","description":"Live show","ageRestriction":"ADULT",
             "categoryId":"%s","languageIds":["%s"],"durationMinutes":90}
            """.formatted(categoryId, languageId);

    private void prepareEvent() {
        Language language = new Language("English");
        language.setId(languageId);
        when(categories.findById(categoryId)).thenReturn(Optional.of(new Category("Music")));
        when(languages.findAllById(Set.of(languageId))).thenReturn(List.of(language));
        when(events.saveAndFlush(any())).thenAnswer(invocation -> {
            Event event = invocation.getArgument(0);
            event.setId(id);

            when(events.findById(id)).thenReturn(Optional.of(event));
            return event;
        });
    }

    @Test
    void uploadsAndPreservesPoster() throws Exception {
        prepareEvent();
        var bytes = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB), "png", bytes);
        when(images.save(any())).thenAnswer(invocation -> {
            var poster = invocation.getArgument(0, com.ticketbooking.EventService.entity.EventPoster.class);
            ReflectionTestUtils.setField(poster, "id", posterId);
            ReflectionTestUtils.invokeMethod(poster, "assignUrl");
            when(images.findById(posterId)).thenReturn(Optional.of(poster));
            return poster;
        });
        var file = new MockMultipartFile("poster", "show.png", "image/png", bytes.toByteArray());
        String path = "/api/v1/event/posters/" + posterId;
        mvc.perform(multipart("/api/v1/event/posters").file(file))
                .andExpect(status().isCreated()).andExpect(header().string("Location", path))
                .andExpect(jsonPath("$.id").value(posterId.toString()))
                .andExpect(jsonPath("$.url").value(path));
        verifyNoInteractions(events);
        org.junit.jupiter.api.Assertions.assertArrayEquals(bytes.toByteArray(),
                java.nio.file.Files.readAllBytes(directory.resolve(posterId + ".png")));
        mvc.perform(get(path)).andExpect(status().isOk()).andExpect(content().contentType("image/png"))
                .andExpect(content().bytes(bytes.toByteArray()));
        mvc.perform(post("/api/v1/event").contentType("application/json").content(withPoster()))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.posterPath").value(path));
        mvc.perform(put("/api/v1/event/{id}", id).contentType("application/json").content(body))
                .andExpect(status().isOk()).andExpect(jsonPath("$.posterPath").value(path));
    }

    private String withPoster() {
        return body.replace("}", ",\"posterId\":\"" + posterId + "\"}");
    }

    @Test
    void rejectsUnknownPoster() throws Exception {
        prepareEvent();
        mvc.perform(post("/api/v1/event").contentType("application/json").content(withPoster()))
                .andExpect(status().isNotFound());
        verify(events, never()).saveAndFlush(any());
    }

    @Test
    void rejectsFakeImage() throws Exception {
        mvc.perform(multipart("/api/v1/event/posters")
                .file(new MockMultipartFile("poster", "fake.png", "image/png", body.getBytes())))
                .andExpect(status().isBadRequest());
        verify(images, never()).save(any());
    }

    @Test
    void eventLifecycle() throws Exception {
        prepareEvent();
        mvc.perform(post("/api/v1/event").contentType("application/json").content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.category.name").value("Music"))
                .andExpect(jsonPath("$.languages[0].id").value(languageId.toString()));
        Event event = events.findById(id).orElseThrow();
        mvc.perform(get("/api/v1/event/{id}", id))
                .andExpect(status().isOk()).andExpect(jsonPath("$.durationMinutes").value(90));
        PageRequest page = PageRequest.of(0, 20, Sort.by("createdAt", "title").descending());
        when(events.findAll(page)).thenReturn(new PageImpl<>(List.of(event), page, 1));
        mvc.perform(get("/api/v1/event")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Show"));
        mvc.perform(put("/api/v1/event/{id}", id).contentType("application/json")
                        .content(body.replace("Show", "Concert")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Concert"));
        mvc.perform(delete("/api/v1/event/{id}", id)).andExpect(status().isNoContent());
        verify(events).delete(event);
    }

    @Test
    void rejectsMissingEventsAndInvalidRequests() throws Exception {
        mvc.perform(get("/api/v1/event/{id}", id)).andExpect(status().isNotFound());
        mvc.perform(post("/api/v1/event").contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest());
        when(categories.findById(categoryId)).thenReturn(Optional.of(new Category("Music")));
        mvc.perform(post("/api/v1/event").contentType("application/json").content(body))
                .andExpect(status().isNotFound());
        verify(events, never()).saveAndFlush(any());
    }
}


