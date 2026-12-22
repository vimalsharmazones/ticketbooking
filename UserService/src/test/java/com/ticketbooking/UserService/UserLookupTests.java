package com.ticketbooking.UserService;

import com.ticketbooking.UserService.entity.Address;
import com.ticketbooking.UserService.enums.AddressType;
import com.ticketbooking.UserService.entity.User;
import com.ticketbooking.UserService.enums.Gender;
import com.ticketbooking.UserService.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class UserLookupTests {
    private Address address() {
        Address address = new Address();
        address.setAddressLine1("123 Main Street");
        address.setCity("Mumbai");
        address.setState("Maharashtra");
        address.setAddressType(AddressType.HOME);
        return address;
    }

    @Test
    void createsAndPagesAddress(@Autowired WebApplicationContext context,
                                @Autowired jakarta.persistence.EntityManager em) throws Exception {
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();
        String body = """
                {"fullName":"Lin","email":"lin@example.org","gender":"OTHER","password":"example",
                 "address":{"addressLine1":"123 Main Street","addressLine2":"Flat 3","addressLine1":"123 Main Street","addressType":"WORK","city":"Pune",
                 "state":"Maharashtra","pinCode":"411001","addressType":"HOME"}}
                """;
        String path = "/v1/api/user";
        mvc.perform(post(path).contentType("application/json").content(body.replace("411001","000000")))
                .andExpect(status().isBadRequest());
        mvc.perform(post(path).contentType("application/json").content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
        em.clear();
        mvc.perform(get(path + "/all"))
                .andExpect(jsonPath("$.content[0].address.addressLine1").value("123 Main Street"))
                .andExpect(jsonPath("$.content[0].address.addressLine2").value("Flat 3"))
                .andExpect(jsonPath("$.content[0].address.city").value("Pune"))
                .andExpect(jsonPath("$.content[0].address.state").value("Maharashtra"))
                .andExpect(jsonPath("$.content[0].address.pinCode").value("411001"))
                .andExpect(jsonPath("$.content[0].address.addressType").value("HOME"));
    }
    @Test
    void pagesUsersByEmail(@Autowired WebApplicationContext context,
                           @Autowired UserRepository users) throws Exception {
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();
        users.save(new User("Lin", "lin@example.org", "test-hash", Gender.OTHER, null, null, null, address()));
        users.save(new User("Grace", "grace@example.org", "test-hash", Gender.OTHER, null, null, null, address()));
        String path = "/v1/api/user/all";
        mvc.perform(get(path + "?size=1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].email").value("grace@example.org"))
                .andExpect(jsonPath("$.content[0].passwordHash").doesNotExist())
                .andExpect(jsonPath("$.page.number").value(0))
                .andExpect(jsonPath("$.page.totalElements").value(2))
                .andExpect(jsonPath("$.page.totalPages").value(2));
        mvc.perform(get(path + "?page=1&size=1"))
                .andExpect(jsonPath("$.content[0].email").value("lin@example.org"));
        mvc.perform(get(path + "?page=2"))
                .andExpect(jsonPath("$.page.size").value(20))
                .andExpect(jsonPath("$.content").isEmpty());
        for (String query : new String[]{"page=-1", "size=0", "size=101"}) {
            mvc.perform(get(path + "?" + query)).andExpect(status().isBadRequest());
        }
    }

    @Test
    void updatesAndDeletesUser(@Autowired WebApplicationContext context,
                              @Autowired UserRepository users,
                              @Autowired jakarta.persistence.EntityManager em) throws Exception {
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();
        UUID id = users.saveAndFlush(new User("Grace", "old@example.org", "test-hash", Gender.OTHER, null, null, null, address())).getId();
        String path = "/v1/api/user/{id}";
        String body = """
                {"fullName":" Grace Hopper ","phoneNumber":"9876543210","age":34,
                 "dateOfBirth":"1992-01-01","address":{"addressLine1":"123 Main Street","addressType":"WORK","city":"Pune","state":"Maharashtra","pinCode":"411001"},
                 "email":"Grace@example.org","gender":"FEMALE"}
                """;
        mvc.perform(put(path, id).contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(put(path, id).contentType("application/json").content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.fullName").value("Grace Hopper"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
        em.clear();
        mvc.perform(get(path, id))
                .andExpect(jsonPath("$.gender").value("FEMALE"))
                .andExpect(jsonPath("$.phoneNumber").value("9876543210"))
                .andExpect(jsonPath("$.age").value(34))
                .andExpect(jsonPath("$.dateOfBirth").value("1992-01-01"))
                .andExpect(jsonPath("$.address.pinCode").value("411001"))
                .andExpect(jsonPath("$.email").value("grace@example.org"));
        mvc.perform(delete(path, id)).andExpect(status().isNoContent());
        users.flush();
        em.clear();
        mvc.perform(get(path, id)).andExpect(status().isNotFound());
        mvc.perform(delete(path, id)).andExpect(status().isNotFound());
        mvc.perform(put(path, id).contentType("application/json").content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsAnotherUsersEmail(@Autowired WebApplicationContext context,
                                  @Autowired UserRepository users) throws Exception {
        users.save(new User("Grace", "grace@example.org", "test-hash", Gender.OTHER, null, null, null, address()));
        UUID id = users.saveAndFlush(new User("Lin", "lin@example.org", "test-hash", Gender.OTHER, null, null, null, address())).getId();
        MockMvcBuilders.webAppContextSetup(context).build()
                .perform(put("/v1/api/user/{id}", id).contentType("application/json").content("""
                        {"fullName":"Lin","email":"Grace@example.org","gender":"FEMALE"}
                        """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value("Email already registered"));
    }

    @Test
    void retrievesUsersByIdAndAsAList(@Autowired WebApplicationContext context,
                                       @Autowired UserRepository users) throws Exception {
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();
        User user = users.save(new User("Grace Hopper", "grace@example.org", "test-hash", Gender.OTHER, null, null, null, address()));

        mvc.perform(get("/v1/api/user/{id}", user.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(user.getEmail()))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
        mvc.perform(get("/v1/api/user/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("User not found"));
        mvc.perform(get("/v1/api/user"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value((int) users.count()))
                .andExpect(jsonPath("$[*].id").value(org.hamcrest.Matchers.hasItem(user.getId().toString())))
                .andExpect(jsonPath("$[*].passwordHash").doesNotExist());
    }
}
