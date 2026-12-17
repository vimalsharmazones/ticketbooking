package com.ticketbooking.UserService;

import com.ticketbooking.UserService.controller.UserController;
import com.ticketbooking.UserService.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UserControllerExceptionTests {
    @Test
    void returnsProblemDetails() throws Exception {
        UserService service = mock(UserService.class);
        var mvc = MockMvcBuilders.standaloneSetup(new UserController(service)).build();
        UUID id = UUID.randomUUID();
        mvc.perform(get("/v1/api/user/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("User not found"));

        when(service.updateUser(eq(id), any())).thenThrow(
                new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered"));
        mvc.perform(put("/v1/api/user/{id}", id).contentType("application/json")
                        .content("""
                                {"fullName":"Lin","email":"grace@example.org","gender":"OTHER"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Email already registered"));
    }
}
