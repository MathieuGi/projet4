package com.openclassrooms.starterjwt.controllers;

import com.jayway.jsonpath.JsonPath;
import com.openclassrooms.starterjwt.AbstractIntegrationTest;
import com.openclassrooms.starterjwt.dto.SessionDto;
import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.SessionRepository;
import com.openclassrooms.starterjwt.repository.TeacherRepository;
import com.openclassrooms.starterjwt.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MvcResult;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Tag("SessionControllerIT")
@DisplayName("Session controller (integration)")
@WithMockUser(username = "test@example.com", roles = "USER")
class SessionControllerIT extends AbstractIntegrationTest {

    @Autowired
    private SessionRepository sessionRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private UserRepository userRepository;

    private SessionDto generateSessionDto(Long teacherId) {
        SessionDto sessionDto = new SessionDto();
        sessionDto.setUsers(new ArrayList<>());
        sessionDto.setTeacher_id(teacherId);
        sessionDto.setDate(new Date());
        sessionDto.setDescription("Session description");
        sessionDto.setName("Yoga");

        return sessionDto;
    }

    private Session generateSession(Teacher teacher, List<User> users) {
        Session session = new Session();
        session.setUsers(users == null ? new ArrayList<>() : users);
        session.setTeacher(teacher);
        session.setDate(new Date());
        session.setDescription("Session description");
        session.setName("Yoga");

        return session;
    }

    private User saveUser(String email) {
        return userRepository.save(
                new User()
                        .setEmail(email)
                        .setFirstName("firstname")
                        .setLastName("lastname")
                        .setPassword("password")
                        .setAdmin(false));
    }


    private Session saveSession(String name) {
        return sessionRepository.save(Session.builder()
                .name(name)
                .date(new Date())
                .description("Session description")
                .build());
    }

    @DisplayName("FindById should return the corresponding session when it exists")
    @Test
    void findById_shouldReturnSession_whenSessionExists() throws Exception {
        Session session = saveSession("Yoga");

        getJson("/api/session/" + session.getId())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(session.getId()))
                .andExpect(jsonPath("$.name").value("Yoga"))
                .andExpect(jsonPath("$.description").value("Session description"));
    }

    @DisplayName("FindById should return 400 when called with an id that is not a number")
    @Test
    void findById_shouldReturnBadRequest_whenIdIsNotANumber() throws Exception {
        getJson("/api/session/a")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Session id should be a number"));
    }

    @DisplayName("FindAll should return all sessions")
    @Test
    void findAll_shouldReturnSessions() throws Exception {
        saveSession("Yoga");
        saveSession("Pilates");

        getJson("/api/session")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @DisplayName("FindAll should return unauthorized when unauthenticated")
    @Test
    @WithAnonymousUser
    void findAll_shouldReturnUnauthorized_whenUnauthenticated() throws Exception {
        getJson("/api/session")
                .andExpect(status().isUnauthorized());
    }

    @DisplayName("Delete should remove the session")
    @Test
    void delete_shouldRemoveSession() throws Exception {
        Session session = saveSession("Yoga");

        deleteJson("/api/session/" + session.getId())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Session successfully deleted"));

        assertThat(sessionRepository.findById(session.getId())).isEmpty();
    }

    @DisplayName("Delete should return not found when the session does not exist")
    @Test
    void delete_shouldReturnNotFound_whenSessionDoesNotExist() throws Exception {
        deleteJson("/api/session/" + Long.MAX_VALUE)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("ENTITY_NOT_FOUND"));
    }

    @DisplayName("Create should save a session")
    @Test
    void create_shouldSaveSession() throws Exception {
        Teacher teacher = teacherRepository.save(new Teacher().setFirstName("firstname").setLastName("lastname"));
        SessionDto sessionDto = generateSessionDto(teacher.getId());

        MvcResult result = postJson("/api/session", sessionDto)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Yoga"))
                .andExpect(jsonPath("$.description").value("Session description"))
                .andExpect(jsonPath("$.teacher_id").value(teacher.getId())).andReturn();

        Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        Session session = sessionRepository.findById(id.longValue()).orElseThrow();

        assertThat(session.getName()).isEqualTo("Yoga");
        assertThat(session.getDescription()).isEqualTo("Session description");
    }

    @DisplayName("Create should return bad request when the session name is blank")
    @Test
    void create_shouldReturnBadRequest_whenNameIsBlank() throws Exception {
        SessionDto sessionDto = generateSessionDto(1L);
        sessionDto.setName("");

        postJson("/api/session", sessionDto)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_ARGUMENTS"));
    }

    @DisplayName("Update should modify an existing session")
    @Test
    void update_shouldModifySession() throws Exception {
        Teacher teacher = teacherRepository.save(new Teacher().setFirstName("firstname").setLastName("lastname"));
        Session createdSession = sessionRepository.save(generateSession(teacher, null));

        SessionDto updatedSession = generateSessionDto(teacher.getId());
        updatedSession.setId(createdSession.getId());

        updatedSession.setName("Updated name");
        updatedSession.setDescription("Updated description");

        putJson("/api/session/" + updatedSession.getId(), updatedSession)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated name"))
                .andExpect(jsonPath("$.description").value("Updated description"))
                .andExpect(jsonPath("$.teacher_id").value(teacher.getId()));

        Session session = sessionRepository.findById(createdSession.getId()).orElseThrow();

        assertThat(session.getName()).isEqualTo("Updated name");
        assertThat(session.getDescription()).isEqualTo("Updated description");
    }

    @DisplayName("Update should return not found when the session does not exist")
    @Test
    void update_shouldReturnNotFound_whenSessionDoesNotExist() throws Exception {
        putJson("/api/session/" + Long.MAX_VALUE, generateSessionDto(1L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("ENTITY_NOT_FOUND"));
    }

    @DisplayName("Participate should register the connected user for a session")
    @Test
    @WithMockUser(username = "test@example.com", roles = "USER")
    void participate_shouldRegisterConnectedUser() throws Exception {
        Teacher teacher = teacherRepository.save(new Teacher().setFirstName("firstname").setLastName("lastname"));
        Session session = sessionRepository.save(generateSession(teacher, null));
        saveUser("test@example.com");

        postJson("/api/session/" + session.getId() + "/participate/me", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("You have been registered for this session"));

        session = sessionRepository.findById(session.getId()).orElseThrow();

        assertThat(session.getUsers().size()).isEqualTo(1);
    }

    @DisplayName("Participate should return bad request when the user is already registered")
    @Test
    @WithMockUser(username = "test@example.com", roles = "USER")
    void participate_shouldReturnBadRequest_whenUserAlreadyParticipates() throws Exception {
        Teacher teacher = teacherRepository.save(new Teacher().setFirstName("firstname").setLastName("lastname"));
        User user = saveUser("test@example.com");
        Session session = sessionRepository.save(generateSession(teacher, List.of(user)));

        postJson("/api/session/" + session.getId() + "/participate/me", null)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("This user is already register for this session"));
    }

    @DisplayName("NoLongerParticipate should unregister the connected user from a session")
    @Test
    @WithMockUser(username = "test@example.com", roles = "USER")
    void noLongerParticipate_shouldUnregisterConnectedUser() throws Exception {
        Teacher teacher = teacherRepository.save(new Teacher().setFirstName("firstname").setLastName("lastname"));
        User user = saveUser("test@example.com");
        List<User> users = new ArrayList<>();
        users.add(user);
        Session session = sessionRepository.save(generateSession(teacher, users));

        deleteJson("/api/session/" + session.getId() + "/participate/me")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("You have been unregistered for this session"));

        session = sessionRepository.findById(session.getId()).orElseThrow();

        assertThat(session.getUsers().size()).isEqualTo(0);
    }

    @DisplayName("NoLongerParticipate should return bad request when the user is not registered")
    @Test
    @WithMockUser(username = "test@example.com", roles = "USER")
    void noLongerParticipate_shouldReturnBadRequest_whenUserDoesNotParticipate() throws Exception {
        Teacher teacher = teacherRepository.save(new Teacher().setFirstName("firstname").setLastName("lastname"));
        saveUser("test@example.com");
        Session session = sessionRepository.save(generateSession(teacher, null));

        deleteJson("/api/session/" + session.getId() + "/participate/me")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"));
    }
}