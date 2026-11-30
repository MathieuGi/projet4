package com.openclassrooms.starterjwt.security.jwt;

import com.openclassrooms.starterjwt.security.services.UserDetailsImpl;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

class JwtUtilsTest {

    private static final String SECRET = Encoders.BASE64.encode(
            "0123456789abcdef0123456789abcdef".getBytes(StandardCharsets.UTF_8));
    private static final String USERNAME = "user@example.com";
    private final JwtUtils jwtUtils = new JwtUtils();

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(jwtUtils, "jwtSecret", SECRET);
        ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", 60_000);
    }

    @Test
    void generateJwtToken_shouldContainUsernameAndBeValid() {
        UserDetailsImpl user = UserDetailsImpl.builder().username(USERNAME).build();
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(user, null);

        String token = jwtUtils.generateJwtToken(authentication);

        assertThat(jwtUtils.getUserNameFromJwtToken(token)).isEqualTo(USERNAME);
        assertThat(jwtUtils.validateJwtToken(token)).isTrue();
    }

    @Test
    void validateJwtToken_shouldRejectMalformedToken() {
        assertThat(jwtUtils.validateJwtToken("not.a.jwt")).isFalse();
    }

    @Test
    void validateJwtToken_shouldRejectTokenWithInvalidSignature() {
        String otherSecret = Encoders.BASE64.encode(
                "abcdef0123456789abcdef0123456789".getBytes(StandardCharsets.UTF_8));
        String token = Jwts.builder()
                .subject(USERNAME)
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(otherSecret)), Jwts.SIG.HS256)
                .compact();

        assertThat(jwtUtils.validateJwtToken(token)).isFalse();
    }

    @Test
    void validateJwtToken_shouldRejectExpiredToken() {
        Date now = new Date();
        String token = Jwts.builder()
                .subject(USERNAME)
                .issuedAt(new Date(now.getTime() - 120_000))
                .expiration(new Date(now.getTime() - 60_000))
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET)), Jwts.SIG.HS256)
                .compact();

        assertThat(jwtUtils.validateJwtToken(token)).isFalse();
    }

    @Test
    void validateJwtToken_shouldRejectUnsignedToken() {
        String token = Jwts.builder().subject(USERNAME).compact();

        assertThat(jwtUtils.validateJwtToken(token)).isFalse();
    }

    @Test
    void validateJwtToken_shouldRejectEmptyToken() {
        assertThat(jwtUtils.validateJwtToken("")).isFalse();
    }
}
