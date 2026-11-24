package com.openclassrooms.starterjwt.security.services;

import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.payload.request.LoginRequest;
import com.openclassrooms.starterjwt.payload.request.SignupRequest;
import com.openclassrooms.starterjwt.payload.response.JwtResponse;
import com.openclassrooms.starterjwt.security.jwt.JwtUtils;
import com.openclassrooms.starterjwt.services.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("AuthServiceTests")
@DisplayName("Manage Authentication")
@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {
    @Mock
    PasswordEncoder passwordEncoder;
    @Mock
    UserService userService;
    @Mock
    AuthenticationManager authenticationManager;
    @Mock
    JwtUtils jwtUtils;

    @InjectMocks
    AuthService authService;

    @Nested
    @Tag("AuthRegister")
    @DisplayName("Test register")
    class Register {
        @DisplayName("Register should encode the password and call userService.save() with the request and the " +
                "encoded password")
        @Test
        void register_shouldCallSaveWithSignUpRequestAndEncodedPassword() {
            SignupRequest signupRequest = new SignupRequest();
            signupRequest.setEmail("email@test.fr");
            signupRequest.setFirstName("Firstname");
            signupRequest.setLastName("Lastname");
            signupRequest.setPassword("password");

            when(passwordEncoder.encode("password")).thenReturn("encodedPassword");

            authService.register(signupRequest);

            verify(passwordEncoder, times(1)).encode("password");
            verify(userService, times(1)).save(signupRequest, "encodedPassword");
        }
    }

    @Nested
    @Tag("AuthLogin")
    @DisplayName("Test login")
    class Login {

        private static final String EMAIL = "email@test.fr";
        private static final String PASSWORD = "password";

        private LoginRequest loginRequest() {
            LoginRequest request = new LoginRequest();
            request.setEmail(EMAIL);
            request.setPassword(PASSWORD);
            return request;
        }

        private UserDetailsImpl userDetails() {

            return UserDetailsImpl.builder()
                    .id(1L)
                    .username(EMAIL)
                    .firstName("Firstname")
                    .lastName("Lastname")
                    .admin(false)
                    .password("encodedPassword")
                    .build();
        }

        @DisplayName("Login should authenticate the user, store the authentication in the security context and " +
                "return a JwtResponse")
        @Test
        void login_shouldReturnJwtResponse_whenCredentialsAreValid() {
            Authentication authentication = mock(Authentication.class);
            User user = new User().setEmail(EMAIL).setAdmin(true);

            when(authentication.getPrincipal()).thenReturn(userDetails());
            when(authenticationManager.authenticate(any())).thenReturn(authentication);
            when(jwtUtils.generateJwtToken(authentication)).thenReturn("jwt-token");
            when(userService.findByEmail(EMAIL)).thenReturn(user);

            JwtResponse result = authService.login(loginRequest());

            assertThat(result)
                    .extracting(JwtResponse::getToken, JwtResponse::getType, JwtResponse::getId,
                            JwtResponse::getUsername, JwtResponse::getFirstName, JwtResponse::getLastName,
                            JwtResponse::getAdmin)
                    .containsExactly("jwt-token", "Bearer", 1L, EMAIL, "Firstname", "Lastname", true);
            assertThat(SecurityContextHolder.getContext().getAuthentication()).isSameAs(authentication);
        }

        @DisplayName("Login should call authenticationManager.authenticate() with a token built from the email " +
                "and the password of the request")
        @Test
        void login_shouldAuthenticateWithEmailAndPassword() {
            Authentication authentication = mock(Authentication.class);

            when(authentication.getPrincipal()).thenReturn(userDetails());
            when(authenticationManager.authenticate(any())).thenReturn(authentication);
            when(jwtUtils.generateJwtToken(authentication)).thenReturn("jwt-token");
            when(userService.findByEmail(EMAIL)).thenReturn(new User().setEmail(EMAIL));

            authService.login(loginRequest());

            ArgumentCaptor<Authentication> captor = ArgumentCaptor.forClass(Authentication.class);
            verify(authenticationManager, times(1)).authenticate(captor.capture());

            assertThat(captor.getValue())
                    .isInstanceOf(UsernamePasswordAuthenticationToken.class)
                    .extracting(Authentication::getPrincipal, Authentication::getCredentials)
                    .containsExactly(EMAIL, PASSWORD);
        }

        @DisplayName("Login should return a JwtResponse with admin set to false when the user is not an admin")
        @Test
        void login_shouldReturnNonAdminResponse_whenUserIsNotAdmin() {
            Authentication authentication = mock(Authentication.class);

            when(authentication.getPrincipal()).thenReturn(userDetails());
            when(authenticationManager.authenticate(any())).thenReturn(authentication);
            when(jwtUtils.generateJwtToken(authentication)).thenReturn("jwt-token");
            when(userService.findByEmail(EMAIL)).thenReturn(new User().setEmail(EMAIL).setAdmin(false));

            JwtResponse result = authService.login(loginRequest());

            assertThat(result.getAdmin()).isFalse();
        }

        @DisplayName("Login should propagate the BadCredentialsException and not generate any token when the " +
                "credentials are invalid")
        @Test
        void login_shouldThrow_whenCredentialsAreInvalid() {
            when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Bad credentials"));

            assertThrows(BadCredentialsException.class, () -> authService.login(loginRequest()));

            assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
            verify(jwtUtils, never()).generateJwtToken(any());
            verify(userService, never()).findByEmail(any());
        }

        @DisplayName("Login should propagate the UsernameNotFoundException when the authenticated user doesn't " +
                "exist in the database")
        @Test
        void login_shouldThrow_whenUserDoesNotExist() {
            Authentication authentication = mock(Authentication.class);

            when(authentication.getPrincipal()).thenReturn(userDetails());
            when(authenticationManager.authenticate(any())).thenReturn(authentication);
            when(jwtUtils.generateJwtToken(authentication)).thenReturn("jwt-token");
            when(userService.findByEmail(EMAIL)).thenThrow(new UsernameNotFoundException("This user doesn't exist"));

            assertThrows(UsernameNotFoundException.class, () -> authService.login(loginRequest()));
        }
    }

}
