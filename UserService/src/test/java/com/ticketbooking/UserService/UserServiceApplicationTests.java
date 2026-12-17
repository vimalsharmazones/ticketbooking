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
				{"fullName":"  Ada Lovelace  ","email":"Ada@example.org","password":"sample password",
				 "gender":"FEMALE","phoneNumber":"9876543210","dateOfBirth":"1996-01-01","age":30,
				 "address":{"city":"Pune","state":"Maharashtra","pinCode":"411001"}}
				""";
		for (String invalid : new String[]{"\"gender\":null", "\"age\":17", "\"age\":101",
				"\"phoneNumber\":\"1234567890\"", "\"dateOfBirth\":\"2999-01-01\"",
				"\"address\":{\"city\":\"Pune\",\"state\":\"MH\",\"pinCode\":\"000000\"}"}) {
			String request = "{\"fullName\":\"Ada\",\"email\":\"ada@example.org\",\"password\":\"test\","
					+ (invalid.startsWith("\"gender\"") ? "" : "\"gender\":\"OTHER\",") + invalid + "}";
			mvc.perform(post("/v1/api/user").contentType("application/json").content(request))
					.andExpect(status().isBadRequest());
		}
		mvc.perform(post("/v1/api/user").contentType("application/json").content(body))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.gender").value("FEMALE"))
				.andExpect(jsonPath("$.address.city").value("Pune"))
				.andExpect(jsonPath("$.phoneNumber").value("9876543210"))
				.andExpect(jsonPath("$.age").value(30))
				.andExpect(jsonPath("$.dateOfBirth").value("1996-01-01"))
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
