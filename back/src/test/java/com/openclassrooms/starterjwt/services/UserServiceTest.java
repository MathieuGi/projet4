package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.dto.UserDto;
import com.openclassrooms.starterjwt.exception.BadRequestException;
import com.openclassrooms.starterjwt.mapper.UserMapper;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.payload.request.SignupRequest;
import com.openclassrooms.starterjwt.repository.UserRepository;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("UserServiceTests")
@DisplayName("Manage Users")
@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    private static final String USERNAME = "email@test.fr";

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserService userService;

    @AfterEach
    public void cleanUp() {
        SecurityContextHolder.clearContext();
    }

    @Nested
    @Tag("UserDelete")
    @DisplayName("Test user delete")
    class UserDelete {

        @DisplayName("Delete should call userRepository.deleteById() when the user exists and is the current user")
        @Test
        void delete_shouldDeleteUser_whenUserExists() {
            User user = new User().setEmail(USERNAME);
            setContext();

            when(userRepository.findById(1L)).thenReturn(Optional.of(user));

            userService.delete(1L);

            verify(userRepository, times(1)).deleteById(1L);
        }

        @DisplayName("Delete should throw an EntityNotFoundException and not delete anything when the user doesn't " +
                "exist")
        @Test
        void delete_shouldThrowEntityNotFoundException_whenUserDoesNotExist() {
            when(userRepository.findById(1L)).thenReturn(Optional.empty());

            assertThrows(EntityNotFoundException.class, () -> userService.delete(1L));
            verify(userRepository, never()).deleteById(any());
        }

        @DisplayName("Delete should throw a BadRequestException and not delete anything when the user to delete is " +
                "not the current user")
        @Test
        void delete_shouldThrowBadRequestException_whenDeleteOtherUser() {
            User user = new User().setEmail("other-email@test.fr");
            setContext();

            when(userRepository.findById(1L)).thenReturn(Optional.of(user));

            assertThrows(BadRequestException.class, () -> userService.delete(1L));
            verify(userRepository, never()).deleteById(any());
        }
    }

    @Nested
    @Tag("UserFind")
    @DisplayName("Test user find")
    class UserFind {

        @DisplayName("FindById should call userRepository.findById() and return a user Dto when the user exists")
        @Test
        void findById_shouldReturnDto_whenUserExists() {
            User user = new User().setId(1L);
            UserDto dto = new UserDto();

            when(userRepository.findById(1L)).thenReturn(Optional.of(user));
            when(userMapper.toDto(user)).thenReturn(dto);

            UserDto result = userService.findById(1L);

            verify(userRepository, times(1)).findById(1L);
            verify(userMapper, times(1)).toDto(user);
            assertThat(result).isEqualTo(dto);
        }

        @DisplayName("FindById should throw an EntityNotFoundException when the user doesn't exist")
        @Test
        void findById_shouldThrow_whenUserDoesNotExist() {
            when(userRepository.findById(99L)).thenReturn(Optional.empty());

            EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                    () -> userService.findById(99L));

            assertThat(ex.getMessage()).isEqualTo("No user with this id");
            verify(userMapper, never()).toDto(any(User.class));
        }

        @DisplayName("FindEntityById should call userRepository.findById() and return the user entity when the " +
                "user exists")
        @Test
        void findEntityById_shouldReturnUser_whenUserExists() {
            User user = new User().setId(1L);

            when(userRepository.findById(1L)).thenReturn(Optional.of(user));

            User result = userService.findEntityById(1L);

            verify(userRepository, times(1)).findById(1L);
            assertThat(result).isEqualTo(user);
        }

        @DisplayName("FindEntityById should throw an EntityNotFoundException when the user doesn't exist")
        @Test
        void findEntityById_shouldThrow_whenUserDoesNotExist() {
            when(userRepository.findById(99L)).thenReturn(Optional.empty());

            EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                    () -> userService.findEntityById(99L));

            assertThat(ex.getMessage()).isEqualTo("No user with this id");
        }

        @DisplayName("FindAllById should return the users when all the ids match an existing user")
        @Test
        void findAllById_shouldReturnUsers_whenAllUsersExist() {
            List<Long> ids = List.of(1L, 2L);
            List<User> users = List.of(new User().setId(1L), new User().setId(2L));

            when(userRepository.findAllById(ids)).thenReturn(users);

            List<User> result = userService.findAllById(ids);

            assertThat(result).isEqualTo(users);
        }

        @DisplayName("FindAllById should not fail when the list of ids contains duplicates")
        @Test
        void findAllById_shouldReturnUsers_whenIdsContainDuplicates() {
            List<Long> ids = List.of(1L, 1L, 2L);
            List<User> users = List.of(new User().setId(1L), new User().setId(2L));

            when(userRepository.findAllById(ids)).thenReturn(users);

            List<User> result = userService.findAllById(ids);

            assertThat(result).isEqualTo(users);
        }

        @DisplayName("FindAllById should throw an EntityNotFoundException when at least one user is not found")
        @Test
        void findAllById_shouldThrow_whenSomeUsersAreMissing() {
            List<Long> ids = List.of(1L, 2L, 3L);
            List<User> users = List.of(new User().setId(1L), new User().setId(2L));

            when(userRepository.findAllById(ids)).thenReturn(users);

            EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                    () -> userService.findAllById(ids));

            assertThat(ex.getMessage()).isEqualTo("One or more users not found");
        }

        @DisplayName("FindByEmail should call userRepository.findByEmail() and return the user when the user exists")
        @Test
        void findByEmail_shouldReturnUser_whenUserExists() {
            User user = new User().setEmail(USERNAME);

            when(userRepository.findByEmail(USERNAME)).thenReturn(Optional.of(user));

            User result = userService.findByEmail(USERNAME);

            assertThat(result).isEqualTo(user);
        }

        @DisplayName("FindByEmail should throw a UsernameNotFoundException when the user doesn't exist")
        @Test
        void findByEmail_shouldThrow_whenUserDoesNotExist() {
            when(userRepository.findByEmail(USERNAME)).thenReturn(Optional.empty());

            UsernameNotFoundException ex = assertThrows(UsernameNotFoundException.class,
                    () -> userService.findByEmail(USERNAME));

            assertThat(ex.getMessage()).isEqualTo("This user doesn't exist");
        }
    }

    @Nested
    @Tag("UserSave")
    @DisplayName("Test user save")
    class UserSave {

        @DisplayName("Save should create a non admin user with the encoded password and save it when the email " +
                "doesn't exist yet")
        @Test
        void save_shouldSaveUser_whenEmailDoesNotExist() {
            SignupRequest request = new SignupRequest();
            request.setEmail(USERNAME);
            request.setFirstName("John");
            request.setLastName("Doe");
            request.setPassword("plain-password");

            when(userRepository.existsByEmail(USERNAME)).thenReturn(false);

            userService.save(request, "encoded-password");

            ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
            verify(userRepository, times(1)).save(captor.capture());

            User saved = captor.getValue();

            assertThat(saved)
                    .extracting(User::getEmail, User::getFirstName, User::getLastName, User::getPassword, User::isAdmin)
                    .containsExactly(USERNAME, "John", "Doe", "encoded-password", false);
        }

        @DisplayName("Save should throw an EntityExistsException and not save anything when the email already " +
                "exists")
        @Test
        void save_shouldThrow_whenEmailAlreadyExists() {
            SignupRequest request = new SignupRequest();
            request.setEmail(USERNAME);

            when(userRepository.existsByEmail(USERNAME)).thenReturn(true);

            EntityExistsException ex = assertThrows(EntityExistsException.class,
                    () -> userService.save(request, "encoded-password"));

            assertThat(ex.getMessage()).isEqualTo("This email already exists");
            verify(userRepository, never()).save(any());
        }
    }

    @Nested
    @Tag("UserMe")
    @DisplayName("Test current user")
    class UserMe {

        @DisplayName("Me should return the user matching the email of the authenticated user")
        @Test
        void me_shouldReturnCurrentUser_whenAuthenticated() {
            User user = new User().setId(1L).setEmail(USERNAME);
            Authentication authentication = setContext();

            when(userRepository.findByEmail(USERNAME)).thenReturn(Optional.of(user));

            User result = userService.me();

            verify(authentication, times(1)).getPrincipal();
            assertThat(result).isEqualTo(user);
        }

        @DisplayName("Me should throw a UsernameNotFoundException when the authenticated user doesn't exist in " +
                "the database")
        @Test
        void me_shouldThrow_whenAuthenticatedUserDoesNotExist() {
            setContext();

            when(userRepository.findByEmail(USERNAME)).thenReturn(Optional.empty());

            UsernameNotFoundException ex = assertThrows(UsernameNotFoundException.class,
                    () -> userService.me());

            assertThat(ex.getMessage()).isEqualTo("This user doesn't exist");
        }

        @DisplayName("Me should return null and not query the repository when the user is anonymous")
        @Test
        void me_shouldReturnNull_whenAnonymous() {
            SecurityContextHolder.getContext().setAuthentication(
                    new AnonymousAuthenticationToken("key", "anonymousUser",
                            AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS")));

            User result = userService.me();

            assertThat(result).isNull();
            verify(userRepository, never()).findByEmail(any());
        }
    }

    private Authentication setContext() {
        UserDetails userDetails =
                org.springframework.security.core.userdetails.User.withUsername(USERNAME).password(
                        "x").build();
        Authentication authentication = spy(new UsernamePasswordAuthenticationToken(userDetails, null, null));

        SecurityContextHolder.getContext().setAuthentication(authentication);

        return authentication;
    }
}