package com.openclassrooms.starterjwt.security.jwt;

import com.openclassrooms.starterjwt.security.services.UserDetailsImpl;
import com.openclassrooms.starterjwt.security.services.UserDetailsServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthTokenFilterTest {

    private static final String USERNAME = "user@example.com";

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private UserDetailsServiceImpl userDetailsService;

    @Mock
    private FilterChain filterChain;

    private AuthTokenFilter filter;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        filter = new AuthTokenFilter();
        ReflectionTestUtils.setField(filter, "jwtUtils", jwtUtils);
        ReflectionTestUtils.setField(filter, "userDetailsService", userDetailsService);
    }

    @Test
    void doFilterInternal_shouldAuthenticateUser_whenBearerTokenIsValid() throws ServletException, IOException {
        MockHttpServletRequest request = requestWithAuthorization("Bearer valid-token");
        UserDetailsImpl user = UserDetailsImpl.builder().username(USERNAME).build();
        when(jwtUtils.validateJwtToken("valid-token")).thenReturn(true);
        when(jwtUtils.getUserNameFromJwtToken("valid-token")).thenReturn(USERNAME);
        when(userDetailsService.loadUserByUsername(USERNAME)).thenReturn(user);

        filter.doFilterInternal(request, new MockHttpServletResponse(), filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication())
                .isInstanceOf(UsernamePasswordAuthenticationToken.class)
                .extracting("principal")
                .isSameAs(user);
        verify(filterChain).doFilter(org.mockito.ArgumentMatchers.eq(request), any());
    }

    @Test
    void doFilterInternal_shouldContinueWithoutAuthentication_whenAuthorizationHeaderIsMissingOrNotBearer()
            throws ServletException, IOException {
        MockHttpServletRequest missingHeaderRequest = new MockHttpServletRequest();
        MockHttpServletRequest otherSchemeRequest = requestWithAuthorization("Basic token");

        filter.doFilterInternal(missingHeaderRequest, new MockHttpServletResponse(), filterChain);
        filter.doFilterInternal(otherSchemeRequest, new MockHttpServletResponse(), filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain, times(2)).doFilter(any(), any());
    }

    @Test
    void doFilterInternal_shouldNotAuthenticate_whenJwtIsInvalid() throws ServletException, IOException {
        MockHttpServletRequest request = requestWithAuthorization("Bearer invalid-token");
        when(jwtUtils.validateJwtToken("invalid-token")).thenReturn(false);

        filter.doFilterInternal(request, new MockHttpServletResponse(), filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain).doFilter(org.mockito.ArgumentMatchers.eq(request), any());
    }

    @Test
    void doFilterInternal_shouldContinueWithoutAuthentication_whenJwtProcessingThrows()
            throws ServletException, IOException {
        MockHttpServletRequest request = requestWithAuthorization("Bearer token");
        when(jwtUtils.validateJwtToken("token")).thenThrow(new IllegalArgumentException("Invalid token"));

        filter.doFilterInternal(request, new MockHttpServletResponse(), filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain).doFilter(org.mockito.ArgumentMatchers.eq(request), any());
    }

    private MockHttpServletRequest requestWithAuthorization(String authorization) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", authorization);
        return request;
    }
}
