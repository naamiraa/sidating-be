package io.namiraaulia.sidating_app_be.security.jwt;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;


import org.springframework.security.core.userdetails.User;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;

class JwtUtilsTest {

    private JwtUtils jwtUtils;

    @BeforeEach
    void setUp() {
        jwtUtils = new JwtUtils();
        ReflectionTestUtils.setField(jwtUtils, "jwtSecret", "12345678901234567890123456789012"); // 32 chars
        ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", 60000); // 1 menit
    }

    @Test
    void testGenerateAndParseJwtToken_Success() {
        String token = jwtUtils.generateJwtToken("1", "testuser", "user@mail.com", "Test User", "ROLE_USER");

        assertThat(jwtUtils.validateJwtToken(token)).isTrue();
        assertThat(jwtUtils.getUserNameFromJwtToken(token)).isEqualTo("testuser");
        assertThat(jwtUtils.getIdFromJwtToken(token)).isEqualTo("1");
        assertThat(jwtUtils.getEmailFromJwtToken(token)).isEqualTo("user@mail.com");
        assertThat(jwtUtils.getNameFromJwtToken(token)).isEqualTo("Test User");
        assertThat(jwtUtils.getRoleFromJwtToken(token)).isEqualTo("ROLE_USER");
    }

    @Test
    void testValidateJwtToken_InvalidToken() {
        assertThat(jwtUtils.validateJwtToken("invalid.token")).isFalse();
    }

    @Test
    void testValidateJwtToken_ExpiredToken() throws InterruptedException {
        ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", 1);
        String token = jwtUtils.generateJwtToken("1", "expireduser", "expired@mail.com", "Expired", "ROLE_USER");

        Thread.sleep(5); 

        assertThat(jwtUtils.validateJwtToken(token)).isFalse();
    }

    @Test
    void testGetCurrentUsername_WhenNoAuth_ShouldReturnNull() {
        assertThat(jwtUtils.getCurrentUsername()).isNull();
    }


    @Test
    void testValidateJwtToken_MalformedJwtException() {
        String badToken = "aaa.bbb.ccc";
        boolean result = jwtUtils.validateJwtToken(badToken);
        assertThat(result).isFalse();
    }

    @Test
    void testValidateJwtToken_UnsupportedJwtException() {
        String unsupportedToken = "";
        boolean result = jwtUtils.validateJwtToken(unsupportedToken);
        assertThat(result).isFalse();
    }

    @Test
    void testValidateJwtToken_SignatureException() {
        JwtUtils anotherUtils = new JwtUtils();
        ReflectionTestUtils.setField(anotherUtils, "jwtSecret", "DIFFERENT_SECRET_12345678901234567890");
        ReflectionTestUtils.setField(anotherUtils, "jwtExpirationMs", 60000);

        String token = jwtUtils.generateJwtToken("1", "siguser", "sig@mail.com", "Sig", "ROLE_USER");
        boolean result = anotherUtils.validateJwtToken(token);
        assertThat(result).isFalse();
    }

    @Test
    void testGetCurrentUsername_WithAuthenticatedUser() {
        User mockUser = new User("contextUser", "password", Collections.emptyList());
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(mockUser, null, mockUser.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        String currentUsername = jwtUtils.getCurrentUsername();
        assertThat(currentUsername).isEqualTo("contextUser");

        SecurityContextHolder.clearContext();
    }
}
