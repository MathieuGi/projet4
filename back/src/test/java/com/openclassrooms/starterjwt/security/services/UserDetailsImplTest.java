package com.openclassrooms.starterjwt.security.services;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserDetailsImplTest {

    @DisplayName("Authorities should be empty")
    @Test
    void getAuthorities_shouldReturnEmptyCollection() {
        UserDetailsImpl userDetails = UserDetailsImpl.builder().build();

        assertThat(userDetails.getAuthorities()).isEmpty();
    }

    @DisplayName("Account status methods should return true")
    @Test
    void accountStatusMethods_shouldReturnTrue() {
        UserDetailsImpl userDetails = UserDetailsImpl.builder().build();

        assertThat(userDetails.isAccountNonExpired()).isTrue();
        assertThat(userDetails.isAccountNonLocked()).isTrue();
        assertThat(userDetails.isCredentialsNonExpired()).isTrue();
        assertThat(userDetails.isEnabled()).isTrue();
    }

    @DisplayName("Equals should compare users by id")
    @Test
    void equals_shouldCompareUsersById() {
        UserDetailsImpl userDetails = UserDetailsImpl.builder().id(1L).build();
        UserDetailsImpl sameId = UserDetailsImpl.builder().id(1L).build();
        UserDetailsImpl differentId = UserDetailsImpl.builder().id(2L).build();

        assertThat(userDetails)
                .isEqualTo(sameId)
                .isNotEqualTo(differentId)
                .isNotEqualTo(null)
                .isNotEqualTo("not a user");
    }
}