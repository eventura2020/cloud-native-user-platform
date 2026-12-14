package com.eventura.userservice;


import com.eventura.userservice.model.User;
import com.eventura.userservice.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void shouldRegisterUserSuccessfully() throws Exception {
    String email = "integration.test."
        + java.util.UUID.randomUUID() + "@example.com";

        String request = """
                {
                    "name": "Integration Test",
                    "email": "%s",
                    "password": "TestPassword2026"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Integration Test"))
                .andExpect(jsonPath("$.email")
                        .value(email))
                .andExpect(jsonPath("$.password").doesNotExist());
    }
    @Test
void shouldLoginAndReturnJwtToken() throws Exception {

    String email = "login.integration."
            + java.util.UUID.randomUUID() + "@example.com";

    String password = "TestPassword2026";

    String registerRequest = """
            {
                "name": "Login Integration Test",
                "email": "%s",
                "password": "%s"
            }
            """.formatted(email, password);

    mockMvc.perform(post("/api/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(registerRequest))
            .andExpect(status().isCreated());

    String loginRequest = """
            {
                "email": "%s",
                "password": "%s"
            }
            """.formatted(email, password);

    mockMvc.perform(post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(loginRequest))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.email").value(email))
            .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void shouldRejectLoginWithIncorrectPassword() throws Exception {

        String email = "wrong.password."
                + java.util.UUID.randomUUID() + "@example.com";

        String registerRequest = """
                {
                    "name": "Wrong Password Test",
                    "email": "%s",
                    "password": "CorrectPassword2026"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerRequest))
                .andExpect(status().isCreated());

        String loginRequest = """
                {
                    "email": "%s",
                    "password": "IncorrectPassword2026"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginRequest))
                .andExpect(status().isUnauthorized());
    }
    @Test
    void shouldRejectAccessToUsersWithoutJwtToken() throws Exception {

    mockMvc.perform(get("/api/users"))
            .andExpect(status().isUnauthorized());
   }
   @Test
void shouldAccessUsersWithValidJwtToken() throws Exception {

    String email = "jwt.access."
            + java.util.UUID.randomUUID() + "@example.com";

    String password = "TestPassword2026";

    // 1. Registar utilizador
    String registerRequest = """
            {
                "name": "JWT Access Test",
                "email": "%s",
                "password": "%s"
            }
            """.formatted(email, password);

    mockMvc.perform(post("/api/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(registerRequest))
            .andExpect(status().isCreated());

    // 2. Fazer login e obter JWT
    String loginRequest = """
            {
                "email": "%s",
                "password": "%s"
            }
            """.formatted(email, password);

    MvcResult loginResult = mockMvc.perform(
                    post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginRequest))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").isNotEmpty())
            .andReturn();

    String responseBody = loginResult.getResponse().getContentAsString();

    String token = objectMapper.readTree(responseBody)
            .get("token")
            .asText();

    // 3. Aceder ao endpoint protegido com JWT
    mockMvc.perform(get("/api/users")
                    .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk());
   }
   @Test
void shouldRejectAccessToUsersWithInvalidJwtToken() throws Exception {

    String invalidToken = "this.is.an.invalid.jwt.token";

    mockMvc.perform(get("/api/users")
                    .header("Authorization", "Bearer " + invalidToken))
            .andExpect(status().isUnauthorized());
  }
  @Test
void shouldRejectAdminAccessForRegularUser() throws Exception {

    String email = "regular.user."
            + java.util.UUID.randomUUID() + "@example.com";

    User user = new User("Regular User", email);
    user.setPassword(passwordEncoder.encode("TestPassword2026"));
    user.setRole("ROLE_USER");

    user = userRepository.save(user);

    String token = obtainJwtToken(email, "TestPassword2026");

    mockMvc.perform(get("/api/admin/test")
                    .header("Authorization", "Bearer " + token))
            .andExpect(status().isForbidden());
  }
  private String obtainJwtToken(String email, String password)
        throws Exception {

    String loginRequest = """
            {
                "email": "%s",
                "password": "%s"
            }
            """.formatted(email, password);

    MvcResult result = mockMvc.perform(
                    post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginRequest))
            .andExpect(status().isOk())
            .andReturn();

    String responseBody = result.getResponse().getContentAsString();

    return objectMapper.readTree(responseBody)
            .get("token")
            .asText();
  }
  @Test
void shouldAllowAdminAccessForAdminUser() throws Exception {

    String email = "admin.user."
            + java.util.UUID.randomUUID() + "@example.com";

    User admin = new User("Admin User", email);
    admin.setPassword(passwordEncoder.encode("AdminPassword2026"));
    admin.setRole("ROLE_ADMIN");

    userRepository.save(admin);

    String token = obtainJwtToken(email, "AdminPassword2026");

    mockMvc.perform(get("/api/admin/test")
                    .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk());
  }

}
