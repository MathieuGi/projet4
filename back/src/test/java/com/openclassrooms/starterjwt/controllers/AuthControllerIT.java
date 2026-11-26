package com.openclassrooms.starterjwt.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.payload.request.LoginRequest;
import com.openclassrooms.starterjwt.payload.request.SignupRequest;
import com.openclassrooms.starterjwt.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("AuthControllerIT")
@DisplayName("Auth controller (integration)")
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@Transactional
class AuthControllerIT {

    private static final String EMAIL = "email@test.fr";
    private static final String PASSWORD = "password";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;

    @Container
    static MySQLContainer container = new MySQLContainer("mysql:8.4");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", container::getJdbcUrl);
        registry.add("spring.datasource.username", container::getUsername);
        registry.add("spring.datasource.password", container::getPassword);
    }

    private ResultActions postJson(String url, Object body) throws Exception {
        return mockMvc.perform(post(url)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)));
    }

    private SignupRequest signupRequest(String password) {
        SignupRequest request = new SignupRequest();
        request.setEmail(EMAIL);
        request.setFirstName("Firstname");
        request.setLastName("Lastname");
        request.setPassword(password);
        return request;
    }

    private LoginRequest loginRequest(String password) {
        LoginRequest request = new LoginRequest();
        request.setEmail(EMAIL);
        request.setPassword(password);
        return request;
    }

    @DisplayName("Register should save a user whose password is encoded")
    @Test
    void register_shouldSaveUserWithEncodedPassword() throws Exception {

        postJson("/api/auth/register", signupRequest(PASSWORD))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User registered successfully!"));

        User saved = userRepository.findByEmail(EMAIL).orElseThrow();
        assertThat(saved.getPassword()).isNotEqualTo(PASSWORD);
        assertThat(passwordEncoder.matches(PASSWORD, saved.getPassword())).isTrue();
        assertThat(saved.isAdmin()).isFalse();
    }

    @DisplayName("Register should return 400 ENTITY_EXISTS and not save when the email is already used")
    @Test
    void register_shouldReturnBadRequest_whenEmailAlreadyExists() throws Exception {
        userRepository.save(new User()
                .setEmail(EMAIL)
                .setFirstName("Firstname")
                .setLastName("Lastname")
                .setPassword(passwordEncoder.encode(PASSWORD))
                .setAdmin(false));

        postJson("/api/auth/register", signupRequest(PASSWORD))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("ENTITY_EXISTS"));

        assertThat(userRepository.count()).isEqualTo(1);
    }

    @DisplayName("Register should return 400 INVALID_ARGUMENTS when the password is too short")
    @Test
    void register_shouldReturnBadRequest_whenPasswordIsTooShort() throws Exception {
        postJson("/api/auth/register", signupRequest("123"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_ARGUMENTS"));

        assertThat(userRepository.count()).isZero();
    }

    @DisplayName("Login should return a JWT when the credentials are valid")
    @Test
    void login_shouldReturnJwt_whenCredentialsAreValid() throws Exception {
        userRepository.save(new User()
                .setEmail(EMAIL)
                .setFirstName("Firstname")
                .setLastName("Lastname")
                .setPassword(passwordEncoder.encode(PASSWORD))
                .setAdmin(false));

        postJson("/api/auth/login", loginRequest(PASSWORD))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value(not(emptyOrNullString())))
                .andExpect(jsonPath("$.type").value("Bearer"))
                .andExpect(jsonPath("$.username").value(EMAIL))
                .andExpect(jsonPath("$.admin").value(false));
    }

    @DisplayName("Login should return 401 INVALID_CREDENTIALS when the password is wrong")
    @Test
    void login_shouldReturnUnauthorized_whenPasswordIsWrong() throws Exception {

        userRepository.save(new User()
                .setEmail(EMAIL)
                .setFirstName("Firstname")
                .setLastName("Lastname")
                .setPassword(passwordEncoder.encode(PASSWORD))
                .setAdmin(false));

        postJson("/api/auth/login", loginRequest("wrong-password"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
    }

    @DisplayName("Login should return 401 INVALID_CREDENTIALS when the user doesn't exist")
    @Test
    void login_shouldReturnUnauthorized_whenUserDoesNotExist() throws Exception {

        postJson("/api/auth/login", loginRequest(PASSWORD))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
    }
}