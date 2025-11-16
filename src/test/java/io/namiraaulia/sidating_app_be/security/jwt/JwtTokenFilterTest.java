package io.namiraaulia.sidating_app_be.security.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.io.IOException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtTokenFilterTest {

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtTokenFilter jwtTokenFilter;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        SecurityContextHolder.clearContext();
    }

    @Test
    void testDoFilterInternal_WithValidToken() throws ServletException, IOException {
        // Arrange
        String fakeToken = "valid.jwt.token";
        UUID fakeUUID = UUID.randomUUID();

        when(request.getHeader("Authorization")).thenReturn("Bearer " + fakeToken);
        when(jwtUtils.validateJwtToken(fakeToken)).thenReturn(true);
        when(jwtUtils.getUserNameFromJwtToken(fakeToken)).thenReturn("namira");
        when(jwtUtils.getRoleFromJwtToken(fakeToken)).thenReturn("ROLE_USER");
        when(jwtUtils.getIdFromJwtToken(fakeToken)).thenReturn(fakeUUID.toString());

        // Act
        jwtTokenFilter.doFilterInternal(request, response, filterChain);

        // Assert
        var auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertTrue(auth instanceof UsernamePasswordAuthenticationToken);
        assertEquals("namira", auth.getPrincipal());
        assertEquals(fakeUUID, auth.getDetails());
        assertEquals("ROLE_USER", auth.getAuthorities().iterator().next().getAuthority());

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void testDoFilterInternal_WithNoAuthorizationHeader() throws ServletException, IOException {
        // Arrange
        when(request.getHeader("Authorization")).thenReturn(null);

        // Act
        jwtTokenFilter.doFilterInternal(request, response, filterChain);

        // Assert
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
        verify(jwtUtils, never()).validateJwtToken(anyString());
    }

    @Test
    void testDoFilterInternal_WithInvalidToken() throws ServletException, IOException {
        // Arrange
        when(request.getHeader("Authorization")).thenReturn("Bearer invalid.token");
        when(jwtUtils.validateJwtToken("invalid.token")).thenReturn(false);

        // Act
        jwtTokenFilter.doFilterInternal(request, response, filterChain);

        // Assert
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void testDoFilterInternal_WithException() throws ServletException, IOException {
        // Arrange
        when(request.getHeader("Authorization")).thenReturn("Bearer test.token");
        when(jwtUtils.validateJwtToken(anyString())).thenThrow(new RuntimeException("Unexpected error"));

        // Act & Assert (should not crash)
        jwtTokenFilter.doFilterInternal(request, response, filterChain);

        // Still continues chain
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void testParseJwt_ReturnsNull_WhenNoBearerPrefix() throws Exception {
        // Arrange
        when(request.getHeader("Authorization")).thenReturn("InvalidHeader");

        // Access private method using reflection (for full coverage)
        var method = JwtTokenFilter.class.getDeclaredMethod("parseJwt", HttpServletRequest.class);
        method.setAccessible(true);
        Object result = method.invoke(jwtTokenFilter, request);

        // Assert
        assertNull(result);
    }

    @Test
    void testParseJwt_ReturnsToken_WhenBearerPresent() throws Exception {
        // Arrange
        when(request.getHeader("Authorization")).thenReturn("Bearer test.jwt.token");

        var method = JwtTokenFilter.class.getDeclaredMethod("parseJwt", HttpServletRequest.class);
        method.setAccessible(true);
        Object result = method.invoke(jwtTokenFilter, request);

        // Assert
        assertEquals("test.jwt.token", result);
    }
}
