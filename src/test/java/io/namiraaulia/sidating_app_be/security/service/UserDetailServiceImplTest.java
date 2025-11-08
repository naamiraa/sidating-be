package io.namiraaulia.sidating_app_be.security.service;

import io.namiraaulia.sidating_app_be.model.Role;
import io.namiraaulia.sidating_app_be.model.UserProfile;
import io.namiraaulia.sidating_app_be.repository.UserProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

class UserDetailsServiceImplTest {

    @Mock
    private UserProfileRepository userProfileRepository;

    @InjectMocks
    private UserDetailsServiceImpl userDetailsService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testLoadUserByUsername_Success() {
        // given
        Role role = new Role();
        role.setRoleName("ROLE_USER");

        UserProfile mockUser = new UserProfile();
        mockUser.setId(UUID.randomUUID());
        mockUser.setUsername("testuser");
        mockUser.setPassword("password123");
        mockUser.setRole(role);

        when(userProfileRepository.findByUsername("testuser")).thenReturn(mockUser);

        // when
        UserDetails userDetails = userDetailsService.loadUserByUsername("testuser");

        // then
        assertThat(userDetails).isNotNull();
        assertThat(userDetails.getUsername()).isEqualTo("testuser");
        assertThat(userDetails.getPassword()).isEqualTo("password123");
        assertThat(userDetails.getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_USER");
    }

    @Test
    void testLoadUserByUsername_WhenUserNotFound_ShouldThrowNullPointerException() {
        // given
        when(userProfileRepository.findByUsername("unknown")).thenReturn(null);

        // when & then
        assertThrows(NullPointerException.class, () -> {
            userDetailsService.loadUserByUsername("unknown");
        });
    }
}
