package com.ticketbooking.VenueService;

import com.ticketbooking.VenueService.repository.VenueRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:venues;MODE=PostgreSQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class VenueServiceApplicationTests {

    private static final String URL = "/api/v1/venues";
    private static final String BODY = """
            {"name":"Plaza","description":"Main hall","venueType":"CINEMA",
             "venueAddress":{"addressLine1":"1 Main Road","city":"Pune","state":"Maharashtra"},
             "email":"plaza@example.com","active":true}
            """;

    @Test
    void batchCreatesVenuesInOrder(@Autowired WebApplicationContext context,
                                   @Autowired VenueRepository venues) throws Exception {
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();
        String second = BODY.replace("plaza@", "grand@").replace("Plaza", "Grand");
        String result = mvc.perform(post(URL + "/batch").contentType(APPLICATION_JSON)
                        .content("[" + BODY + "," + second + "]"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.length()").value(2))
                .andReturn().getResponse().getContentAsString();
        try {
            var ids = new tools.jackson.databind.ObjectMapper().readValue(result, UUID[].class);
            assertEquals("Plaza", venues.findById(ids[0]).orElseThrow().getName());
            assertEquals("Grand", venues.findById(ids[1]).orElseThrow().getName());
        } finally {
            venues.deleteAll();
        }
    }

    @Test
    void batchRejectsInvalidInputAndRollsBackConflicts(@Autowired WebApplicationContext context,
                                                       @Autowired VenueRepository venues) throws Exception {
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();
        for (String input : new String[]{"[]", "[null]", "[" + BODY + "," + BODY.replace("Pune", "") + "]"}) {
            mvc.perform(post(URL + "/batch").contentType(APPLICATION_JSON).content(input))
                    .andExpect(status().isBadRequest());
        }
        String duplicate = IntStream.rangeClosed(0, 100)
                .mapToObj(i -> BODY.replace("plaza@", "venue" + (i % 100) + "@"))
                .collect(Collectors.joining(",", "[", "]"));
        mvc.perform(post(URL + "/batch").contentType(APPLICATION_JSON).content(duplicate))
                .andExpect(status().isConflict());
        assertEquals(0, venues.count());
    }

    @Test
    void venueLifecycle(@Autowired WebApplicationContext context,
                        @Autowired VenueRepository venues, @Autowired JdbcTemplate jdbc) throws Exception {
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();
        mvc.perform(post(URL).contentType(APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated());
        UUID id = venues.findAll().getFirst().getId();
        mvc.perform(get(URL)).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(id.toString()));
        mvc.perform(get(URL).param("page", "2")).andExpect(jsonPath("$.content").isEmpty());
        mvc.perform(put(URL + "/{id}", id).contentType(APPLICATION_JSON)
                        .content(BODY.replace("Plaza", "Grand")))
                .andExpect(status().isOk());
        mvc.perform(get(URL + "/{id}", id)).andExpect(jsonPath("$.name").value("Grand"));

        UUID hall = UUID.randomUUID();
        jdbc.update("""
                insert into auditorium (id, venue_id, name, active, created_at, updated_at)
                values (?, ?, 'Hall A', true, current_timestamp, current_timestamp)
                """, hall, id);
        mvc.perform(delete(URL + "/{id}", id)).andExpect(status().isConflict());
        jdbc.update("delete from auditorium where id = ?", hall);
        mvc.perform(delete(URL + "/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get(URL + "/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void requiresAddress(@Autowired WebApplicationContext context) throws Exception {
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();
        String missing = BODY.replaceFirst("\"venueAddress\":\\{[^}]*}", "\"venueAddress\":null");
        mvc.perform(post(URL).contentType(APPLICATION_JSON).content(missing))
                .andExpect(status().isBadRequest());
        mvc.perform(put(URL + "/{id}", UUID.randomUUID()).contentType(APPLICATION_JSON).content(missing))
                .andExpect(status().isBadRequest());
    }

}
