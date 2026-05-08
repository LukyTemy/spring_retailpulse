package cz.mendelu.ea.domain.user;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
@Sql("/test-data/cleanup.sql")
class UserIntegrationTest {

  @Autowired private MockMvc mockMvc;

  @Test
  void testGetUsers_Unauthorized() throws Exception {
    mockMvc.perform(get("/users")).andExpect(status().isUnauthorized());
  }

  @Test
  @WithMockUser(roles = "SUPERADMIN")
  void testCreateGetUpdateDeleteUser_AsSuperAdmin() throws Exception {
    mockMvc
        .perform(
            post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "keycloakId": "kc-1",
                      "username": "api-user",
                      "email": "api-user@example.com",
                      "passwordHash": "hash123",
                      "role": "OFFICER"
                    }
                    """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.content.id").exists())
        .andExpect(jsonPath("$.content.username", is("api-user")));

    mockMvc
        .perform(get("/users/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content.id", is(1)))
        .andExpect(jsonPath("$.content.email", is("api-user@example.com")));

    mockMvc
        .perform(
            put("/users/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "keycloakId": "kc-1-updated",
                      "username": "api-user-updated",
                      "email": "api-user-updated@example.com",
                      "passwordHash": "hash999",
                      "role": "SUPERADMIN"
                    }
                    """))
        .andExpect(status().isAccepted())
        .andExpect(jsonPath("$.content.id", is(1)))
        .andExpect(jsonPath("$.content.username", is("api-user-updated")))
        .andExpect(jsonPath("$.content.role", is("SUPERADMIN")));

    mockMvc.perform(delete("/users/1")).andExpect(status().isNoContent());

    mockMvc.perform(get("/users/1")).andExpect(status().isNotFound());
  }

  @Test
  @WithMockUser(roles = "OFFICER")
  void testCreateUser_ForbiddenForOfficer() throws Exception {
    mockMvc
        .perform(
            post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "keycloakId": "kc-2",
                      "username": "officer-user",
                      "email": "officer-user@example.com",
                      "passwordHash": "hash123",
                      "role": "OFFICER"
                    }
                    """))
        .andExpect(status().isForbidden());
  }
}
