package com.openclassrooms.starterjwt.controllers;

import com.openclassrooms.starterjwt.AbstractIntegrationTest;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.repository.TeacherRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("TeacherControllerIT")
@DisplayName("Teacher controller (integration)")
@WithMockUser(username = "test@example.com", roles = "USER")
class TeacherControllerIT extends AbstractIntegrationTest {
    @Autowired
    private TeacherRepository teacherRepository;

    @DisplayName("FindById should return the corresponding teacher when called with id=1")
    @Test
    void findById_shouldReturnTeacher1_whenCalledWithId1() throws Exception {
        Teacher teacher = teacherRepository.save(Teacher.builder().firstName("John").lastName("Doe").build());

        getJson("/api/teacher/" + teacher.getId())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"));
    }

    @DisplayName("FindById should throw BadRequestException when called with id=a")
    @Test
    void findById_shouldThrowBadRequestException_whenCalledWithId2() throws Exception {
        getJson("/api/teacher/a")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Teacher id should be a number"));
    }

    @DisplayName("FindAll should return the teachers when authenticated")
    @Test
    void findAll_shouldReturnTeachers_whenAuthenticated() throws Exception {
        teacherRepository.save(Teacher.builder().firstName("John").lastName("Doe").build());
        teacherRepository.save(Teacher.builder().firstName("Jane").lastName("Doe").build());

        getJson("/api/teacher")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].firstName").value("John"))
                .andExpect(jsonPath("$[1].firstName").value("Jane"));
    }

    @DisplayName("FindAll should return unauthorized when unauthenticated")
    @Test
    @WithAnonymousUser
    void findAll_shouldReturnUnauthorized_whenUnauthenticated() throws Exception {
        getJson("/api/teacher").andExpect(status().isUnauthorized());
    }
}