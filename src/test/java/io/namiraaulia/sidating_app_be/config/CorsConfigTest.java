package io.namiraaulia.sidating_app_be.config;

import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.CorsRegistration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import static org.mockito.Mockito.*;

class CorsConfigTest {

    @Test
    void testCorsConfigurerBeanNotNull() {
        CorsConfig config = new CorsConfig();
        WebMvcConfigurer webMvcConfigurer = config.corsConfigurer();
        assert webMvcConfigurer != null;
    }

    @Test
    void testAddCorsMappingsCalledProperly() {
        CorsConfig config = new CorsConfig();
        WebMvcConfigurer webMvcConfigurer = config.corsConfigurer();

        // Mock CorsRegistry & CorsRegistration
        CorsRegistry registry = mock(CorsRegistry.class);
        CorsRegistration registration = mock(CorsRegistration.class);

        // Stub method chain
        when(registry.addMapping(anyString())).thenReturn(registration);
        when(registration.allowedOrigins(anyString())).thenReturn(registration);
        when(registration.allowedMethods(any(String[].class))).thenReturn(registration);
        when(registration.allowedHeaders(anyString())).thenReturn(registration);
        when(registration.allowCredentials(anyBoolean())).thenReturn(registration);
        when(registration.exposedHeaders(anyString())).thenReturn(registration);

        // Panggil method addCorsMappings
        webMvcConfigurer.addCorsMappings(registry);

        // Verifikasi method-chain
        verify(registry, times(1)).addMapping("/**");
        verify(registration, times(1)).allowedOrigins("http://localhost:5173");
        verify(registration, times(1)).allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS");
        verify(registration, times(1)).allowedHeaders("*");
        verify(registration, times(1)).allowCredentials(true);
        verify(registration, times(1)).exposedHeaders("Authorization");
    }
}
