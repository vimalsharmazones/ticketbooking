package com.ticketbooking.UserService;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class UserServiceApplicationTests {

	@Test
	void servesSwaggerUiAndUserApiDocs(@Autowired WebApplicationContext context) throws Exception {
		MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();
		mvc.perform(get("/swagger-ui/index.html"))
				.andExpect(status().isOk());
		mvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.paths['/v1/api/user'].post").exists());
	}

	@Test
	void createsUserAndRejectsDuplicateAndInvalidRequests(
			@Autowired WebApplicationContext context, @Autowired JdbcTemplate db) throws Exception {
		MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();
		String body = """
				{"fullName":"  Ada Lovelace  ","email":"Ada@example.org","password":"sample password"}
				""";
		mvc.perform(post("/v1/api/user").contentType("application/json").content(body))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").exists())
				.andExpect(jsonPath("$.fullName").value("Ada Lovelace"))
				.andExpect(jsonPath("$.email").value("ada@example.org"))
				.andExpect(jsonPath("$.passwordHash").doesNotExist())
				.andExpect(jsonPath("$.password").doesNotExist());

		mvc.perform(post("/v1/api/user").contentType("application/json").content(body.replace("Ada@", "ada@")))
				.andExpect(status().isConflict());
		mvc.perform(post("/v1/api/user").contentType("application/json").content("{}"))
				.andExpect(status().isBadRequest());

		String hash = db.queryForObject("select password_hash from users", String.class);
		assertThat(Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8().matches("sample password", hash)).isTrue();
	}

}
