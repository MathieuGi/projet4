package com.openclassrooms.starterjwt.controllers;

import com.openclassrooms.starterjwt.AbstractIntegrationTest;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Tag("UserControllerIT")
@DisplayName("User Controller (integration)")
@WithMockUser(username = "email@test.fr", roles = "USER")
class UserControllerIT extends AbstractIntegrationTest {
    @Autowired
    private UserRepository userRepository;

    private User saveUser(String email) {
        return userRepository.save(new User()
                .setEmail(email)
                .setFirstName("John")
                .setLastName("Doe")
                .setPassword("password")
                .setAdmin(false));
    }

    @DisplayName("FindById should return the corresponding user when called with an existing id")
    @Test
    void findById_shouldReturnUser_whenUserExists() throws Exception {
        User user = saveUser("test@email.fr");

        getJson("/api/user/" + user.getId())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(user.getId()))
                .andExpect(jsonPath("$.email").value("test@email.fr"))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"))
                .andExpect(jsonPath("$.admin").value(false));
    }

    @DisplayName("FindById should return 400 when called with an id that is not a number")
    @Test
    void findById_shouldReturnBadRequest_whenIdIsNotANumber() throws Exception {
        getJson("/api/user/a")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("User id should be a number"));
    }

    @DisplayName("Delete should works when user delete his own account")
    @Test
    @WithMockUser(username = "email@test.fr", roles = "USER")
    void delete_shouldWorks_whenUserDeleteHisOwnAccount() throws Exception {
        // @WithMockUser and saveUser() must have the same email
        User user = saveUser("email@test.fr");

        deleteJson("/api/user/" + user.getId())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User successfully deleted"));

        assertThat(userRepository.findById(user.getId())).isEmpty();
    }

    @DisplayName("Delete should throw BadRequestException when connected user delete another one")
    @Test
    @WithMockUser(username = "email@test.fr", roles = "USER")
    void delete_shouldThrowBadRequestException_whenUserDeleteAnotherOne() throws Exception {
        User user = saveUser("other-email@test.fr");

        deleteJson("/api/user/" + user.getId())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("You can't delete this user"));


        assertThat(userRepository.findById(user.getId())).isNotEmpty();
    }
}