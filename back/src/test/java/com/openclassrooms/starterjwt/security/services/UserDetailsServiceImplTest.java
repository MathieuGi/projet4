package com.openclassrooms.starterjwt.security.services;

import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@Tag("UserDetailsServiceImplTests")
@DisplayName("Manage UserDetailsService")
@ExtendWith(MockitoExtension.class)
class UserDetailsServiceImplTest {

    private static final String EMAIL = "email@test.fr";

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserDetailsServiceImpl userDetailsService;

    @DisplayName("LoadUserByUsername should return a UserDetailsImpl built from the user found by email")
    @Test
    void loadUserByUsername_shouldReturnUserDetails_whenUserExists() {
        User user = new User()
                .setId(1L)
                .setEmail(EMAIL)
                .setFirstName("Firstname")
                .setLastName("Lastname")
                .setPassword("encodedPassword");

        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

        UserDetails result = userDetailsService.loadUserByUsername(EMAIL);

        assertThat(result).isInstanceOf(UserDetailsImpl.class);
        UserDetailsImpl userDetails = (UserDetailsImpl) result;
        assertThat(userDetails)
                .extracting(UserDetailsImpl::getId, UserDetailsImpl::getUsername, UserDetailsImpl::getFirstName,
                        UserDetailsImpl::getLastName, UserDetailsImpl::getPassword)
                .containsExactly(1L, EMAIL, "Firstname", "Lastname", "encodedPassword");
    }

    @DisplayName("LoadUserByUsername should throw a UsernameNotFoundException when no user has this email")
    @Test
    void loadUserByUsername_shouldThrow_whenUserDoesNotExist() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        UsernameNotFoundException ex = assertThrows(UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername(EMAIL));

        assertThat(ex.getMessage()).isEqualTo("User Not Found with email: " + EMAIL);
    }
}