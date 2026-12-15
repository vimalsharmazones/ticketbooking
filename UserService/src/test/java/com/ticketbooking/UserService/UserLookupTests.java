package com.ticketbooking.UserService;

import com.ticketbooking.UserService.entity.User;
import com.ticketbooking.UserService.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class UserLookupTests {
    @Test
    void retrievesUsersByIdAndAsAList(@Autowired WebApplicationContext context,
                                       @Autowired UserRepository users) throws Exception {
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();
        User user = users.save(new User("Grace Hopper", "grace@example.org", "test-hash"));

        mvc.perform(get("/v1/api/user/{id}", user.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(user.getEmail()))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
        mvc.perform(get("/v1/api/user/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
        mvc.perform(get("/v1/api/user"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value((int) users.count()))
                .andExpect(jsonPath("$[*].id").value(org.hamcrest.Matchers.hasItem(user.getId().toString())))
                .andExpect(jsonPath("$[*].passwordHash").doesNotExist());
    }
}
