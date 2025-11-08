package io.namiraaulia.sidating_app_be.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.DefaultSecurityFilterChain;
import org.springframework.security.web.SecurityFilterChain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class WebSecurityConfigIntegrationTest {

    private final WebSecurityConfig config = new WebSecurityConfig();

    @Test
    void jwtFilterChainBeanCreated() throws Exception {
        // Mock HttpSecurity dan build-nya
        HttpSecurity httpSecurity = mock(HttpSecurity.class, RETURNS_DEEP_STUBS);
        DefaultSecurityFilterChain mockChain = mock(DefaultSecurityFilterChain.class);
        when(httpSecurity.build()).thenReturn(mockChain);

        SecurityFilterChain chain = config.jwtFilterChain(httpSecurity);

        assertThat(chain).isNotNull();
        verify(httpSecurity, atLeastOnce()).build();
    }

    @Test
    void webFilterChainBeanCreated() throws Exception {
        HttpSecurity httpSecurity = mock(HttpSecurity.class, RETURNS_DEEP_STUBS);
        DefaultSecurityFilterChain mockChain = mock(DefaultSecurityFilterChain.class);
        when(httpSecurity.build()).thenReturn(mockChain);

        SecurityFilterChain chain = config.webFilterChain(httpSecurity);

        assertThat(chain).isNotNull();
        verify(httpSecurity, atLeastOnce()).build();
    }

    @Test
    void passwordEncoderBeanCreated() {
        assertThat(config.passwordEncoder()).isNotNull();
    }

    @Test
    void authenticationManagerBeanCreated() throws Exception {
        // Mock AuthenticationConfiguration
        AuthenticationConfiguration authConfig = mock(AuthenticationConfiguration.class);
        AuthenticationManager mockManager = mock(AuthenticationManager.class);
        when(authConfig.getAuthenticationManager()).thenReturn(mockManager);

        AuthenticationManager result = config.authenticationManager(authConfig);

        assertThat(result).isNotNull();
        verify(authConfig, times(1)).getAuthenticationManager();
    }
}
